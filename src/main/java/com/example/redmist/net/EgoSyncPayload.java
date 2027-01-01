package com.example.redmist.net;

import com.example.redmist.RedMistMod;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record EgoSyncPayload(float ego, boolean active) implements CustomPayload {
    public static final Id<EgoSyncPayload> ID =
            new Id<>(Identifier.of(RedMistMod.MOD_ID, "ego_sync"));

    public static final PacketCodec<PacketByteBuf, EgoSyncPayload> CODEC =
            PacketCodec.of(
                    (value, buf) -> {
                        buf.writeFloat(value.ego);
                        buf.writeBoolean(value.active);
                    },
                    buf -> new EgoSyncPayload(buf.readFloat(), buf.readBoolean())
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
