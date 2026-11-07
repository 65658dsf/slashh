package com.misanthropy.slashh.particle;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class WoundParticle extends TextureSheetParticle {
    private static final int SEGMENTS = 24;
    private static final int LIGHT = 0xF000F0;
    private static final float PEAK = 0.88f;
    private static final double BEND = 0.07;
    private static final double CARVE = 1.4;
    private static final double HOLD = 6.0;
    private static final double FADE = 4.0;
    private static final double HOLD_AT = 1.5;
    private static final int MAX_HELD = 12000;
    private static final float[][] LAYERS = {{2.3f, 0.38f, 0.0f}, {1.0f, 0.95f, 0.0f}, {0.42f, 1.0f, 0.9f}};
    private static final ParticleRenderType WOUND_SHEET = new ParticleRenderType() {
        @Override
        public void begin(BufferBuilder builder, TextureManager textures) {
            ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT.begin(builder, textures);
        }

        @Override
        public void end(Tesselator tesselator) {
            ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT.end(tesselator);
        }
    };

    private final @Nullable Entity anchor;
    private final Vec3 offset;
    private final Vec3 dir;
    private final Vec3 bulge;
    private final double length;
    private final double width;
    private final int delay;
    private final float strength;
    private final boolean jitter;
    private final float[][] tint;
    private boolean held;
    private int heldTicks;
    private final double[] sx = new double[SEGMENTS + 1];
    private final double[] sy = new double[SEGMENTS + 1];
    private final double[] sz = new double[SEGMENTS + 1];
    private final double[] ax = new double[SEGMENTS + 1];
    private final double[] ay = new double[SEGMENTS + 1];
    private final double[] az = new double[SEGMENTS + 1];
    private final double[] taper = new double[SEGMENTS + 1];

    public WoundParticle(ClientLevel level, SpriteSet sprites, @Nullable Entity anchor, Vec3 center, Vec3 dir, Vec3 bulge, double length,
                         boolean crit, boolean jitter, int delay, int rgb, float alpha) {
        super(level, center.x, center.y, center.z);
        this.anchor = anchor;
        this.offset = anchor == null ? center : center.subtract(anchor.position());
        this.dir = dir.normalize();
        Vec3 side = bulge.subtract(this.dir.scale(bulge.dot(this.dir)));
        this.bulge = side.lengthSqr() < 1.0e-8 ? Vec3.ZERO : side.normalize();
        this.length = length;
        this.width = length * (crit ? 0.035 : 0.0275);
        this.delay = delay;
        this.strength = alpha;
        this.jitter = jitter;
        float r = (rgb >> 16 & 255) / 255.0f;
        float g = (rgb >> 8 & 255) / 255.0f;
        float b = (rgb & 255) / 255.0f;
        this.tint = new float[LAYERS.length][];
        for (int l = 0; l < LAYERS.length; l++) {
            float m = LAYERS[l][2];
            this.tint[l] = new float[]{Mth.lerp(m, r, 1.0f), Mth.lerp(m, g, 1.0f), Mth.lerp(m, b, 1.0f)};
        }
        this.lifetime = delay + (int) Math.ceil(HOLD + FADE) + 1;
        this.gravity = 0.0f;
        this.hasPhysics = false;
        pickSprite(sprites);
    }

    public void hold() {
        this.held = true;
    }

    public void release() {
        this.held = false;
    }

    @Override
    public void tick() {
        if (this.anchor != null && this.anchor.isRemoved()) {
            remove();
            return;
        }
        if (this.held && ++this.heldTicks <= MAX_HELD && this.age >= this.delay + 2) return;
        if (this.age++ >= this.lifetime) remove();
    }

    @Override
    public void render(VertexConsumer vc, Camera camera, float partialTicks) {
        double t = this.age + partialTicks - this.delay;
        if (t < 0.0) return;
        if (this.held) t = Math.min(t, HOLD_AT);
        double head = ease(t / CARVE);
        double fade = t < HOLD ? 1.0 : 1.0 - (t - HOLD) / FADE;
        double flicker = t > 4.0 ? 0.85 + 0.15 * Math.sin(t * 9.0) : 1.0;
        float alpha = (float) (Mth.clamp(fade, 0.0, 1.0) * flicker) * this.strength;
        if (head < 0.004 || alpha <= 0.0f) return;
        Vec3 base = this.anchor == null ? this.offset : this.anchor.getPosition(partialTicks).add(this.offset);
        Vec3 cam = camera.getPosition();
        double cx = base.x - cam.x;
        double cy = base.y - cam.y;
        double cz = base.z - cam.z;
        double w = this.width * Mth.lerp(Mth.clamp(t - 1.5, 0.0, 1.0), 1.0, 0.55);
        double[] sx = this.sx, sy = this.sy, sz = this.sz, ax = this.ax, ay = this.ay, az = this.az;
        for (int i = 0; i <= SEGMENTS; i++) {
            double d = (double) i / SEGMENTS * head - 0.5;
            double ds = d * this.length;
            double bs = BEND * (1.0 - 4.0 * d * d) * this.length;
            sx[i] = cx + this.dir.x * ds + this.bulge.x * bs;
            sy[i] = cy + this.dir.y * ds + this.bulge.y * bs;
            sz[i] = cz + this.dir.z * ds + this.bulge.z * bs;
        }
        for (int i = 0; i <= SEGMENTS; i++) {
            int n = Math.min(SEGMENTS, i + 1);
            int p = Math.max(0, i - 1);
            double tx = sx[n] - sx[p], ty = sy[n] - sy[p], tz = sz[n] - sz[p];
            double x = ty * sz[i] - tz * sy[i];
            double y = tz * sx[i] - tx * sz[i];
            double z = tx * sy[i] - ty * sx[i];
            if (x * x + y * y + z * z < 1.0e-12) {
                ax[i] = this.bulge.x;
                ay[i] = this.bulge.y;
                az[i] = this.bulge.z;
            } else {
                double len = Math.sqrt(x * x + y * y + z * z);
                if (len < 1.0E-4) {
                    ax[i] = 0.0;
                    ay[i] = 0.0;
                    az[i] = 0.0;
                } else {
                    ax[i] = x / len;
                    ay[i] = y / len;
                    az[i] = z / len;
                }
            }
        }
        double[] taper = this.taper;
        for (int i = 0; i <= SEGMENTS; i++) {
            taper[i] = Math.pow(Math.sin(Math.PI * ((double) i / SEGMENTS)), 0.7);
        }
        for (int l = 0; l < LAYERS.length; l++) {
            double pull = 1.0 - 0.0015 * (l + 1);
            float la = alpha * LAYERS[l][1];
            float[] rgb = this.tint[l];
            double layerWidth = w * LAYERS[l][0];
            for (int i = 0; i < SEGMENTS; i++) {
                double s0 = (double) i / SEGMENTS;
                double s1 = (double) (i + 1) / SEGMENTS;
                double k0 = shake(i, t, w), k1 = shake(i + 1, t, w);
                double p0x = (sx[i] + ax[i] * k0) * pull, p0y = (sy[i] + ay[i] * k0) * pull, p0z = (sz[i] + az[i] * k0) * pull;
                double p1x = (sx[i + 1] + ax[i + 1] * k1) * pull, p1y = (sy[i + 1] + ay[i + 1] * k1) * pull, p1z = (sz[i + 1] + az[i + 1] * k1) * pull;
                double w0 = layerWidth * taper[i], w1 = layerWidth * taper[i + 1];
                double o0x = ax[i] * w0, o0y = ay[i] * w0, o0z = az[i] * w0;
                double o1x = ax[i + 1] * w1, o1y = ay[i + 1] * w1, o1z = az[i + 1] * w1;
                float ua = Mth.lerp((float) s0, getU0(), getU1());
                float ub = Mth.lerp((float) s1, getU0(), getU1());
                quad(vc, p0x - o0x, p0y - o0y, p0z - o0z, p0x, p0y, p0z, p1x, p1y, p1z, p1x - o1x, p1y - o1y, p1z - o1z, ua, ub, 0.0f, PEAK, rgb, la);
                quad(vc, p0x, p0y, p0z, p0x + o0x, p0y + o0y, p0z + o0z, p1x + o1x, p1y + o1y, p1z + o1z, p1x, p1y, p1z, ua, ub, PEAK, 0.0f, rgb, la);
            }
        }
    }

    private double shake(int i, double t, double w) {
        return this.jitter ? Math.sin(i * 12.9 + t * 7.1) * 0.6 * w : 0.0;
    }

    private void quad(VertexConsumer vc, double a0x, double a0y, double a0z, double b0x, double b0y, double b0z,
                      double b1x, double b1y, double b1z, double a1x, double a1y, double a1z,
                      float ua, float ub, float va, float vb, float[] rgb, float alpha) {
        float v0 = Mth.lerp(va, getV0(), getV1());
        float v1 = Mth.lerp(vb, getV0(), getV1());
        vertex(vc, a0x, a0y, a0z, ua, v0, rgb, alpha);
        vertex(vc, b0x, b0y, b0z, ua, v1, rgb, alpha);
        vertex(vc, b1x, b1y, b1z, ub, v1, rgb, alpha);
        vertex(vc, a1x, a1y, a1z, ub, v0, rgb, alpha);
        vertex(vc, a1x, a1y, a1z, ub, v0, rgb, alpha);
        vertex(vc, b1x, b1y, b1z, ub, v1, rgb, alpha);
        vertex(vc, b0x, b0y, b0z, ua, v1, rgb, alpha);
        vertex(vc, a0x, a0y, a0z, ua, v0, rgb, alpha);
    }

    private static void vertex(VertexConsumer vc, double x, double y, double z, float u, float v, float[] rgb, float a) {
        vc.vertex(x, y, z).uv(u, v).color(rgb[0], rgb[1], rgb[2], a).uv2(LIGHT).endVertex();
    }

    private static double ease(double x) {
        double k = 1.0 - Mth.clamp(x, 0.0, 1.0);
        return 1.0 - k * k * k;
    }

    @Override
    public boolean shouldCull() {
        return false;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return WOUND_SHEET;
    }
}
