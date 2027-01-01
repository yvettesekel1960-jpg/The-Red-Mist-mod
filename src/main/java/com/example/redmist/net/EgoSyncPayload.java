package com.example.redmist.net;

import com.example.redmist.RedMistMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record EgoSyncPayload(float ego, boolean active) implements CustomPayload {
    public static final Id<EgoSyncPayload> ID =
            new Id<>(Identifier.of(RedMistMod.MOD_ID, "ego_sync"));

    public static final PacketCodec<RegistryByteBuf, EgoSyncPayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.FLOAT, EgoSyncPayload::ego,
                    PacketCodecs.BOOL, EgoSyncPayload::active,
                    EgoSyncPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
