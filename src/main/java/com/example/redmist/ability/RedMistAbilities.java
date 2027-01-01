package com.example.redmist.ability;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public final class RedMistAbilities {
    private RedMistAbilities() {}

    public static void onrush(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        Vec3d dir = player.getRotationVector().normalize();
        player.setVelocity(dir.x * 2.4, Math.max(0.25, dir.y * 1.1), dir.z * 2.4);
        player.velocityModified = true;

        Box box = player.getBoundingBox().expand(3.5);
        List<LivingEntity> targets = world.getEntitiesByClass(
                LivingEntity.class, box, e -> e != player && e.isAlive()
        );
        for (LivingEntity target : targets) {
            target.damage(player.getDamageSources().playerAttack(player), 14.0f);
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 2));
        }
        world.spawnParticles(ParticleTypes.CRIMSON_SPORE, player.getX(), player.getY() + 1.0, player.getZ(), 35, 0.8, 0.8, 0.8, 0.15);
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.2f, 0.7f);
    }

    public static void verticalSplit(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        Vec3d start = player.getEyePos();
        Vec3d dir = player.getRotationVector().normalize();

        for (int i = 1; i <= 7; i++) {
            Vec3d p = start.add(dir.multiply(i));
            world.spawnParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y, p.z, 2, 0.1, 0.5, 0.1, 0.0);
        }

        Box area = new Box(start.add(dir.multiply(1.5)), start.add(dir.multiply(7.5))).expand(1.6);
        for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, area, e -> e != player && e.isAlive())) {
            target.damage(player.getDamageSources().playerAttack(player), 20.0f);
            target.takeKnockback(1.2, -dir.x, -dir.z);
        }
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_WITHER_BREAK_BLOCK, SoundCategory.PLAYERS, 0.9f, 1.2f);
    }

    public static void greatSplitHorizontal(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        Box area = player.getBoundingBox().expand(6.0, 2.5, 6.0);
        for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, area, e -> e != player && e.isAlive())) {
            target.damage(player.getDamageSources().playerAttack(player), 26.0f);
            Vec3d push = target.getPos().subtract(player.getPos()).normalize();
            target.addVelocity(push.x * 1.4, 0.45, push.z * 1.4);
            target.velocityModified = true;
        }
        world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, player.getX(), player.getY() + 1.0, player.getZ(), 80, 3.0, 0.4, 3.0, 0.02);
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 1.0f, 0.6f);
    }
}
