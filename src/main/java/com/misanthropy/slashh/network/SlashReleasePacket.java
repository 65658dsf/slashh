package com.misanthropy.slashh.network;

import com.misanthropy.slashh.Slashh;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SlashReleasePacket(int attacker, int target) implements CustomPacketPayload {
    public static final Type<SlashReleasePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Slashh.MODID, "slash_release"));
    public static final StreamCodec<FriendlyByteBuf, SlashReleasePacket> CODEC = StreamCodec.ofMember(SlashReleasePacket::encode, SlashReleasePacket::decode);

    private void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(attacker);
        buf.writeVarInt(target);
    }

    private static SlashReleasePacket decode(FriendlyByteBuf buf) {
        return new SlashReleasePacket(buf.readVarInt(), buf.readVarInt());
    }

    @Override
    public Type<SlashReleasePacket> type() {
        return TYPE;
    }
}
