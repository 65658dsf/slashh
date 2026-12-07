package com.misanthropy.slashh.client;

import com.misanthropy.slashh.Slashh;
import com.misanthropy.slashh.particle.ModParticles;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = Slashh.MODID, dist = Dist.CLIENT)
public final class SlashClientEvents {
    static SpriteSet slash;
    static SpriteSet crit;
    static SpriteSet droplet;
    static SpriteSet wound;

    public SlashClientEvents(IEventBus modBus, ModContainer container) {
        modBus.addListener(SlashClientEvents::registerReloadListeners);
        modBus.addListener(SlashClientEvents::registerParticleProviders);
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new SlashSettingsScreen(parent));
    }

    private static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) SwingSpecs::reload);
    }

    private static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.SLASH.get(), set -> {
            slash = set;
            return (type, level, x, y, z, dx, dy, dz) -> null;
        });
        event.registerSpriteSet(ModParticles.SLASH_CRIT.get(), set -> {
            crit = set;
            return (type, level, x, y, z, dx, dy, dz) -> null;
        });
        event.registerSpriteSet(ModParticles.WOUND.get(), set -> {
            wound = set;
            return (type, level, x, y, z, dx, dy, dz) -> null;
        });
        event.registerSpriteSet(ModParticles.DROPLET.get(), set -> {
            droplet = set;
            return (type, level, x, y, z, dx, dy, dz) -> null;
        });
    }
}
