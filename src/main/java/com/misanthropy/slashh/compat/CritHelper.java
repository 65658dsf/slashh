package com.misanthropy.slashh.compat;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;

public final class CritHelper {
    private static final @Nullable Method JUMP_CRIT = findJumpCrit();

    private CritHelper() {}

    private static @Nullable Method findJumpCrit() {
        if (!ModList.get().isLoaded("bettercombatadditions")) return null;
        try {
            Class<?> api = Class.forName("com.misanthropy.linggango.bettercombatadditions.crit.JumpCrit", false, CritHelper.class.getClassLoader());
            return api.getMethod("isJumpCrit", Player.class, LivingEntity.class);
        } catch (ClassNotFoundException | NoSuchMethodException ignored) {
            return null;
        }
    }

    public static boolean isCrit(Player player, LivingEntity target) {
        if (JUMP_CRIT == null) return isVanillaCrit(player);
        try {
            return (boolean) JUMP_CRIT.invoke(null, player, target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not read the Better Combat Additions jump critical hit", e);
        }
    }

    public static boolean isVanillaCrit(Player player) {
        return player.fallDistance > 0.0F
                && !player.onGround()
                && !player.onClimbable()
                && !player.isInWater()
                && !player.hasEffect(MobEffects.BLINDNESS)
                && !player.isPassenger();
    }
}
