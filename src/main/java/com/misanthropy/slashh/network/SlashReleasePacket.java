package com.misanthropy.slashh.network;

import com.misanthropy.slashh.client.SlashClientHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record SlashReleasePacket(int attacker, int target) {
    public static void encode(SlashReleasePacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.attacker);
        buf.writeVarInt(msg.target);
    }

    public static SlashReleasePacket decode(FriendlyByteBuf buf) {
        return new SlashReleasePacket(buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(SlashReleasePacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SlashClientHandler.release(msg.attacker(), msg.target())));
        context.setPacketHandled(true);
    }
}
