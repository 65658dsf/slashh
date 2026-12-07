package com.misanthropy.slashh.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class SlashParticle extends TextureSheetParticle {
    // Keep custom slash geometry in the same translucent batch as wounds.
    static final ParticleRenderType SLASH_SHEET = ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT::begin;
    private static final int FULL_BRIGHT = 0xF000F0;

    private final SpriteSet sprites;
    private final float baseSize;
    private final float aspect;
    private final float fullAlpha;
    private final int delay;
    private final float grow;

    public SlashParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites, float rollDeg, float size,
                         float aspect, int rgb, float alpha, int delay, int lifetime, float grow) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.baseSize = size;
        this.aspect = aspect;
        this.fullAlpha = alpha;
        this.delay = delay;
        this.grow = grow;
        this.lifetime = lifetime + delay;
        this.gravity = 0.0f;
        this.hasPhysics = false;
        this.xd = this.yd = this.zd = 0.0;
        this.roll = this.oRoll = (float) Math.toRadians(rollDeg);
        this.quadSize = size;
        float diameter = 2.0f * size * (1.0f + grow * 0.5f) * Math.max(1.0f, aspect);
        setSize(diameter, diameter);
        this.alpha = delay > 0 ? 0.0f : alpha;
        if (rgb >= 0) setColor(((rgb >> 16) & 255) / 255.0f, ((rgb >> 8) & 255) / 255.0f, (rgb & 255) / 255.0f);
        setSprite(sprites.get(0, lifetime));
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            remove();
            return;
        }
        int active = this.age - this.delay;
        if (active < 0) return;
        this.alpha = this.fullAlpha;
        setSprite(this.sprites.get(active, this.lifetime - this.delay));
    }

    @Override
    public float getQuadSize(float partialTicks) {
        float t = Mth.clamp((this.age - this.delay + partialTicks) / (float) (this.lifetime - this.delay), 0.0f, 1.0f);
        return this.baseSize * (1.0f - this.grow * 0.5f + this.grow * t);
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        if (this.alpha <= 0.0f) return;
        if (this.aspect == 1.0f) {
            super.render(buffer, camera, partialTick);
            return;
        }

        Quaternionf rotation = new Quaternionf(camera.rotation()).rotateZ(Mth.lerp(partialTick, this.oRoll, this.roll));
        Vec3 cam = camera.getPosition();
        float x = (float) (Mth.lerp(partialTick, this.xo, this.x) - cam.x);
        float y = (float) (Mth.lerp(partialTick, this.yo, this.y) - cam.y);
        float z = (float) (Mth.lerp(partialTick, this.zo, this.z) - cam.z);
        float height = getQuadSize(partialTick);
        float width = height * this.aspect;
        // Keep Minecraft's front-face winding and UVs when widening sweep attacks.
        Vector3f corner = new Vector3f();
        vertex(buffer, corner.set(width, -height, 0).rotate(rotation).add(x, y, z), getU1(), getV1());
        vertex(buffer, corner.set(width, height, 0).rotate(rotation).add(x, y, z), getU1(), getV0());
        vertex(buffer, corner.set(-width, height, 0).rotate(rotation).add(x, y, z), getU0(), getV0());
        vertex(buffer, corner.set(-width, -height, 0).rotate(rotation).add(x, y, z), getU0(), getV1());
    }

    private void vertex(VertexConsumer buffer, Vector3f pos, float u, float v) {
        buffer.addVertex(pos.x, pos.y, pos.z).setUv(u, v).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setLight(FULL_BRIGHT);
    }

    @Override
    protected int getLightColor(float partialTicks) {
        return FULL_BRIGHT;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return SLASH_SHEET;
    }
}
