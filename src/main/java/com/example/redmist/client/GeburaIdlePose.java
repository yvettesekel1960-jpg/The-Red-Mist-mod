package com.example.redmist.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public final class GeburaIdlePose {
    public static final float LENGTH_SECONDS = 3.75f;
    private static final Identifier MIMICRY_ID = Identifier.of("redmist", "mimicry");

    private record Keyframe(float time, float x, float y, float z) {}

    private static final Keyframe[] HEAD_ROT = {
        new Keyframe(0.0f, 0.00000f, 0.00000f, 0.00000f),
        new Keyframe(0.75f, -0.05236f, 0.00000f, 0.00000f),
        new Keyframe(1.75f, 0.00000f, 0.00000f, 0.00000f),
        new Keyframe(2.75f, -0.05236f, 0.00000f, 0.00000f),
        new Keyframe(3.75f, 0.00000f, 0.00000f, 0.00000f)
    };
    private static final Keyframe[] BODY_ROT = {
        new Keyframe(0.0f, 0.00000f, 0.00000f, 0.00000f),
        new Keyframe(0.75f, -0.01745f, 0.00000f, 0.00000f),
        new Keyframe(1.75f, 0.00000f, 0.00000f, 0.00000f),
        new Keyframe(2.75f, -0.01745f, 0.00000f, 0.00000f),
        new Keyframe(3.75f, 0.00000f, 0.00000f, 0.00000f)
    };
    private static final Keyframe[] BODY_POS = {
        new Keyframe(0.0f, 0.00000f, 0.00000f, 0.00000f),
        new Keyframe(0.75f, 0.00000f, -0.00625f, 0.00000f),
        new Keyframe(1.75f, 0.00000f, 0.00000f, 0.00000f),
        new Keyframe(2.75f, 0.00000f, -0.00625f, 0.00000f),
        new Keyframe(3.75f, 0.00000f, 0.00000f, 0.00000f)
    };
    private static final Keyframe[] LEFTARM_ROT = {
        new Keyframe(0.0f, 0.08105f, 0.47185f, 0.24240f),
        new Keyframe(0.75f, 0.02869f, 0.47185f, 0.24240f),
        new Keyframe(1.75f, 0.08105f, 0.47185f, 0.24240f),
        new Keyframe(2.75f, 0.02869f, 0.47185f, 0.24240f),
        new Keyframe(3.75f, 0.08105f, 0.47185f, 0.24240f)
    };
    private static final Keyframe[] LEFTARM_POS = {
        new Keyframe(0.0f, -0.02500f, -0.03750f, 0.00000f),
        new Keyframe(1.75f, -0.02500f, -0.03750f, 0.00000f),
        new Keyframe(3.75f, -0.02500f, -0.03750f, 0.00000f)
    };
    private static final Keyframe[] RIGHTARM_ROT = {
        new Keyframe(0.0f, -3.12263f, -1.26568f, 0.11270f),
        new Keyframe(0.75f, 3.10514f, -1.26553f, 0.17079f),
        new Keyframe(1.75f, -3.12263f, -1.26568f, 0.11270f),
        new Keyframe(2.75f, 3.10514f, -1.26553f, 0.17079f),
        new Keyframe(3.75f, -3.12263f, -1.26568f, 0.11270f)
    };
    private static final Keyframe[] RIGHTARM_POS = {
        new Keyframe(0.0f, 0.12500f, -0.25000f, 0.00000f),
        new Keyframe(1.75f, 0.12500f, -0.25000f, 0.00000f),
        new Keyframe(3.75f, 0.12500f, -0.25000f, 0.00000f)
    };
    private static final Keyframe[] LEFTLEG_ROT = {
        new Keyframe(0.0f, 0.00000f, 0.43633f, 0.00000f),
        new Keyframe(0.75f, 0.00000f, 0.39270f, 0.00000f),
        new Keyframe(1.75f, 0.00000f, 0.43633f, 0.00000f),
        new Keyframe(2.75f, 0.00000f, 0.39270f, 0.00000f),
        new Keyframe(3.75f, 0.00000f, 0.43633f, 0.00000f)
    };
    private static final Keyframe[] RIGHTLEG_ROT = {
        new Keyframe(0.0f, 0.00000f, -0.26180f, 0.00000f),
        new Keyframe(0.75f, 0.00000f, -0.21817f, 0.00000f),
        new Keyframe(1.75f, 0.00000f, -0.26180f, 0.00000f),
        new Keyframe(2.75f, 0.00000f, -0.21817f, 0.00000f),
        new Keyframe(3.75f, 0.00000f, -0.26180f, 0.00000f)
    };
    private static final Keyframe[] HANDLE_ROT = {
        new Keyframe(0.0f, 0.08727f, 0.00000f, 0.00000f),
        new Keyframe(0.75f, 0.13090f, 0.00000f, 0.00000f),
        new Keyframe(1.75f, 0.08727f, 0.00000f, 0.00000f),
        new Keyframe(2.75f, 0.13090f, 0.00000f, 0.00000f),
        new Keyframe(3.75f, 0.08727f, 0.00000f, 0.00000f)
    };

    private GeburaIdlePose() {}

    public static boolean isHoldingMimicry(AbstractClientPlayerEntity player) {
        ItemStack stack = player.getMainHandStack();
        return !stack.isEmpty() && MIMICRY_ID.equals(Registries.ITEM.getId(stack.getItem()));
    }

    public static boolean shouldApply(AbstractClientPlayerEntity player) {
        if (!isHoldingMimicry(player)) return false;
        if (!player.isOnGround() || player.isSleeping() || player.hasVehicle() || player.isUsingItem()) return false;
        if (player.handSwingTicks > 0) return false;
        double vx = player.getVelocity().x;
        double vz = player.getVelocity().z;
        return (vx * vx + vz * vz) < 1.0e-4;
    }

    private static float[] sample(Keyframe[] keys, float t) {
        if (keys == null || keys.length == 0) return new float[]{0f, 0f, 0f};
        if (keys.length == 1) return new float[]{keys[0].x, keys[0].y, keys[0].z};
        for (int i = 0; i < keys.length - 1; i++) {
            Keyframe a = keys[i];
            Keyframe b = keys[i + 1];
            if (t <= b.time) {
                float span = Math.max(b.time - a.time, 1.0e-5f);
                float k = Math.max(0f, Math.min(1f, (t - a.time) / span));
                return new float[]{
                    a.x + (b.x - a.x) * k,
                    a.y + (b.y - a.y) * k,
                    a.z + (b.z - a.z) * k
                };
            }
        }
        Keyframe last = keys[keys.length - 1];
        return new float[]{last.x, last.y, last.z};
    }

    public static void apply(
            AbstractClientPlayerEntity player,
            float tickDelta,
            ModelPart head,
            ModelPart body,
            ModelPart rightArm,
            ModelPart leftArm,
            ModelPart rightLeg,
            ModelPart leftLeg
    ) {
        if (!shouldApply(player)) return;
        float t = ((player.age + tickDelta) * 0.05f) % LENGTH_SECONDS;

        float[] headRot = sample(HEAD_ROT, t);
        head.pitch += headRot[0];
        head.yaw += headRot[1];
        head.roll += headRot[2];

        float[] bodyRot = sample(BODY_ROT, t);
        body.pitch += bodyRot[0];
        body.yaw += bodyRot[1];
        body.roll += bodyRot[2];

        float[] rArmRot = sample(RIGHTARM_ROT, t);
        rightArm.pitch = rArmRot[0];
        rightArm.yaw = rArmRot[1];
        rightArm.roll = rArmRot[2];

        float[] lArmRot = sample(LEFTARM_ROT, t);
        leftArm.pitch = lArmRot[0];
        leftArm.yaw = lArmRot[1];
        leftArm.roll = lArmRot[2];

        float[] rLegRot = sample(RIGHTLEG_ROT, t);
        rightLeg.pitch = rLegRot[0];
        rightLeg.yaw = rLegRot[1];
        rightLeg.roll = rLegRot[2];

        float[] lLegRot = sample(LEFTLEG_ROT, t);
        leftLeg.pitch = lLegRot[0];
        leftLeg.yaw = lLegRot[1];
        leftLeg.roll = lLegRot[2];
    }
}
