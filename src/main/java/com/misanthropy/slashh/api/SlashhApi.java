package com.misanthropy.slashh.api;

import com.misanthropy.slashh.event.CombatEventHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class SlashhApi {
    private SlashhApi() {}

    public static void tint(LivingEntity target, int rgb, boolean spray) {
        if (target.level().isClientSide()) return;
        CombatEventHandler.tint(target, rgb, spray);
    }

    public static void hold(Player attacker, LivingEntity target, float amount) {
        CombatEventHandler.hold(attacker, target, amount);
    }

    public static void release(Player attacker) {
        CombatEventHandler.release(attacker);
    }

    public static void release(Player attacker, LivingEntity target) {
        CombatEventHandler.release(attacker, target.getId());
    }
}
