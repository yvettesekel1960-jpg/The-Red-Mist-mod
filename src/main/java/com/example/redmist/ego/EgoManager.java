package com.example.redmist.ego;

import com.example.redmist.net.EgoSyncPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.DustParticleEffect;
import org.joml.Vector3f;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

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

    public static void addEgo(ServerPlayerEntity player, float amount) {
        if (isActive(player)) {
            sync(player);
            return;
        }
        float next = Math.max(0.0f, Math.min(MAX_EGO, getEgo(player) + amount));
        EGO.put(player.getUuid(), next);
        sync(player);
    }

    public static boolean tryToggleRedMist(ServerPlayerEntity player) {
        UUID id = player.getUuid();
        if (isActive(player)) {
            ACTIVE.put(id, false);
            sync(player);
            return true;
        }
        if (getEgo(player) < MAX_EGO) {
            return false;
        }
        ACTIVE.put(id, true);
        player.getServerWorld().playSound(
                null, player.getBlockPos(), SoundEvents.ENTITY_WITHER_SPAWN,
                SoundCategory.PLAYERS, 0.7f, 0.65f
        );
        sync(player);
        return true;
    }

    public static void tick(ServerPlayerEntity player) {
        UUID id = player.getUuid();
        if (!isActive(player)) {
            return;
        }
        float next = getEgo(player) - (100.0f / 1200.0f); // ~60 сек работы
        if (next <= 0.0f) {
            EGO.put(id, 0.0f);
            ACTIVE.put(id, false);
            sync(player);
            return;
        }
        EGO.put(id, next);

        player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 30, 2, true, false));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 30, 1, true, false));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 30, 1, true, false));

        if (player.age % 2 == 0 && player.getWorld() instanceof ServerWorld sw) {
            DustParticleEffect aura = new DustParticleEffect(new Vector3f(1.0f, 0.118f, 0.141f), 1.45f);
            double baseAngle = player.age * 0.28;
            for (int i = 0; i < 6; i++) {
                double angle = baseAngle + (Math.PI * 2.0 * i / 6.0);
                double radius = 0.85;
                double px = player.getX() + Math.cos(angle) * radius;
                double pz = player.getZ() + Math.sin(angle) * radius;
                double py = player.getY() + 0.35 + ((i % 3) * 0.55);
                sw.spawnParticles(aura, px, py, pz, 1, 0.0, 0.04, 0.0, 0.0);
            }
            if (player.age % 4 == 0) {
                sw.spawnParticles(
                        ParticleTypes.CRIMSON_SPORE,
                        player.getX(), player.getY() + 1.0, player.getZ(),
                        10, 0.55, 0.75, 0.55, 0.02
                );
            }
        }

        if (player.age % 5 == 0) {
            sync(player);
        }
    }

    public static void clear(UUID uuid) {
        EGO.remove(uuid);
        ACTIVE.remove(uuid);
    }

    public static void sync(ServerPlayerEntity player) {
        ServerPlayNetworking.send(player, new EgoSyncPayload(getEgo(player), isActive(player)));
    }
}
