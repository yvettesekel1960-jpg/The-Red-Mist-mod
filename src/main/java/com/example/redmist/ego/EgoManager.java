package com.example.redmist.ego;

import com.example.redmist.net.EgoSyncPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class EgoManager {
    public static final float MAX_EGO = 100.0f;

    private static final Map<UUID, Float> EGO = new ConcurrentHashMap<>();
    private static final Map<UUID, Boolean> ACTIVE = new ConcurrentHashMap<>();

    private EgoManager() {}

    public static float getEgo(ServerPlayerEntity player) {
        return EGO.getOrDefault(player.getUuid(), 0.0f);
    }

    public static boolean isActive(ServerPlayerEntity player) {
        return ACTIVE.getOrDefault(player.getUuid(), false);
    }

    public static void addEgo(ServerPlayerEntity player, float delta) {
        if (isActive(player)) return;
        float next = Math.max(0.0f, Math.min(MAX_EGO, getEgo(player) + delta));
        EGO.put(player.getUuid(), next);
        sync(player);
    }

    public static boolean tryToggleRedMist(ServerPlayerEntity player) {
        boolean current = isActive(player);
        if (!current) {
            if (getEgo(player) < MAX_EGO) return false;
            ACTIVE.put(player.getUuid(), true);
            sync(player);
            return true;
        } else {
            ACTIVE.put(player.getUuid(), false);
            EGO.put(player.getUuid(), 0.0f);
            sync(player);
            return false;
        }
    }

    public static void tick(ServerPlayerEntity player) {
        if (!isActive(player)) return;
        float next = getEgo(player) - 0.15f;
        if (next <= 0.0f) {
            ACTIVE.put(player.getUuid(), false);
            EGO.put(player.getUuid(), 0.0f);
        } else {
            EGO.put(player.getUuid(), next);
        }
        sync(player);
    }

    public static void sync(ServerPlayerEntity player) {
        ServerPlayNetworking.send(player, new EgoSyncPayload(getEgo(player), isActive(player)));
    }

    public static void clear(UUID uuid) {
        EGO.remove(uuid);
        ACTIVE.remove(uuid);
    }
}
