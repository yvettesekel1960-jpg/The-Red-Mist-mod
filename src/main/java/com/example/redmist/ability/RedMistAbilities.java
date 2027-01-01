package com.example.redmist.ability;

import com.example.redmist.ego.EgoManager;
import net.minecraft.entity.LivingEntity;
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

    private static float egoMult(ServerPlayerEntity player) {
        return EgoManager.isActive(player) ? 1.5f : 1.0f;
    }

    public static void onrush(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        Vec3d dir = player.getRotationVec(1.0f).normalize();
        player.setVelocity(dir.x * 2.4, Math.max(0.25, dir.y * 0.8), dir.z * 2.4);
        player.velocityModified = true;

        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP,
                SoundCategory.PLAYERS, 1.2f, 0.7f);
        world.spawnParticles(ParticleTypes.SWEEP_ATTACK, player.getX(), player.getY() + 1.0, player.getZ(),
                10, 1.2, 0.4, 1.2, 0.0);

        Box box = player.getBoundingBox().expand(4.5);
        List<LivingEntity> targets = world.getEntitiesByClass(
                LivingEntity.class, box, e -> e != player && e.isAlive()
        );
        float dmg = 14.0f * egoMult(player);
        for (LivingEntity target : targets) {
            target.damage(world.getDamageSources().playerAttack(player), dmg);
            target.takeKnockback(1.2, player.getX() - target.getX(), player.getZ() - target.getZ());
        }
    }

    public static void verticalSplit(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        Vec3d origin = player.getEyePos().add(player.getRotationVec(1.0f).multiply(4.0));
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
                SoundCategory.PLAYERS, 0.9f, 1.3f);

        for (int i = -4; i <= 4; i++) {
            world.spawnParticles(ParticleTypes.FLAME,
                    origin.x, origin.y + i * 0.45, origin.z,
                    4, 0.1, 0.1, 0.1, 0.01);
        }

        Box beam = new Box(origin.subtract(2.2, 3.0, 2.2), origin.add(2.2, 3.0, 2.2));
        float dmg = 20.0f * egoMult(player);
        for (LivingEntity target : world.getEntitiesByClass(
                LivingEntity.class, beam, e -> e != player && e.isAlive()
        )) {
            target.damage(world.getDamageSources().playerAttack(player), dmg);
        }
    }

    public static void greatSplitHorizontal(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        Vec3d center = player.getPos().add(player.getRotationVec(1.0f).multiply(3.5));
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,
                SoundCategory.PLAYERS, 1.0f, 0.55f);

        for (int i = -8; i <= 8; i++) {
            world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    center.x + i * 0.65, center.y + 1.0, center.z,
                    3, 0.15, 0.15, 0.15, 0.01);
        }

        Box wave = new Box(center.subtract(6.0, 1.5, 6.0), center.add(6.0, 2.5, 6.0));
        float dmg = 28.0f * egoMult(player);
        for (LivingEntity target : world.getEntitiesByClass(
                LivingEntity.class, wave, e -> e != player && e.isAlive()
        )) {
            target.damage(world.getDamageSources().playerAttack(player), dmg);
            target.addVelocity(0, 0.65, 0);
            target.velocityModified = true;
        }
    }
}
