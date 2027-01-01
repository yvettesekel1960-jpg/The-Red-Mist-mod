package com.example.redmist.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public final class MimicryIdlePose {
    private static final Identifier MIMICRY_ID = Identifier.of("redmist", "mimicry");

    private MimicryIdlePose() {}

    public static boolean isHoldingMimicry(AbstractClientPlayerEntity player) {
        ItemStack main = player.getMainHandStack();
        if (main.isEmpty()) {
            return false;
        }
        Identifier id = Registries.ITEM.getId(main.getItem());
        return MIMICRY_ID.equals(id);
    }

    public static boolean shouldApplyIdle(AbstractClientPlayerEntity player) {
        if (!isHoldingMimicry(player)) {
            return false;
        }
        if (!player.isOnGround() || player.isSleeping() || player.hasVehicle() || player.isUsingItem()) {
            return false;
        }
        if (player.handSwingTicks > 0) {
            return false;
        }
        double vx = player.getVelocity().x;
        double vz = player.getVelocity().z;
        return (vx * vx + vz * vz) < 1.0e-4;
    }

    public static void apply(
            AbstractClientPlayerEntity player,
            ModelPart head,
            ModelPart body,
            ModelPart rightArm,
            ModelPart leftArm,
            ModelPart rightLeg,
            ModelPart leftLeg
    ) {
        if (!shouldApplyIdle(player)) {
            return;
        }
        float t = (player.age % 75) / 75.0f;
        float breath = (float) Math.sin(t * Math.PI * 2.0f);

        // Лёгкая боевая стойка Кали с удержанием Mimicry в правой руке
        head.pitch += -0.05f + breath * 0.02f;
        body.pitch += -0.03f + breath * 0.015f;
        body.yaw += 0.08f;

        rightArm.pitch = -0.85f + breath * 0.04f;
        rightArm.yaw = -0.35f;
        rightArm.roll = -0.15f;

        leftArm.pitch = -0.22f - breath * 0.03f;
        leftArm.yaw = 0.25f;
        leftArm.roll = 0.12f;

        rightLeg.yaw = -0.22f;
        leftLeg.yaw = 0.32f;
    }
}
