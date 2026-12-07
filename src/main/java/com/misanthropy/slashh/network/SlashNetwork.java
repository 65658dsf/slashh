package com.misanthropy.slashh.network;

import com.misanthropy.slashh.Slashh;
import com.misanthropy.slashh.client.SlashClientHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = Slashh.MODID)
public final class SlashNetwork {
    private SlashNetwork() {}

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("7");
        // A client can join a server without Slashh. A Slashh server sends both effects to its players.
        if (FMLEnvironment.dist.isClient()) registrar = registrar.optional();
        registrar.playToClient(SlashEffectPacket.TYPE, SlashEffectPacket.CODEC,
                (packet, context) -> SlashClientHandler.slash(packet));
        registrar.playToClient(SlashReleasePacket.TYPE, SlashReleasePacket.CODEC,
                (packet, context) -> SlashClientHandler.release(packet.attacker(), packet.target()));
    }

    // LAN hosts share the client's optional payload registration.
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !player.server.isDedicatedServer()
                && !player.connection.getConnection().isMemoryConnection()
                && (!player.connection.hasChannel(SlashEffectPacket.TYPE) || !player.connection.hasChannel(SlashReleasePacket.TYPE))) {
            player.connection.disconnect(Component.literal("This server requires Slashh."));
        }
    }
}
