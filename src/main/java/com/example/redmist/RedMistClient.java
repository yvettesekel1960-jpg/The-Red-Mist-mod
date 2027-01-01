package com.example.redmist;

import com.example.redmist.net.EgoSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.DustParticleEffect;
import org.joml.Vector3f;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class RedMistClient implements ClientModInitializer {
    public static float clientEgo = 0.0f;
    public static boolean clientActive = false;

    private static KeyBinding toggleEgoKey;
    private static final SoundEvent EGO_THEME_EVENT =
            SoundEvent.of(Identifier.of(RedMistMod.MOD_ID, "ego_theme"));
    private static SoundInstance activeThemeInstance = null;

    @Override
    public void onInitializeClient() {
        toggleEgoKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.redmist.toggle_ego",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "key.categories.redmist"
        ));

        ClientPlayNetworking.registerGlobalReceiver(EgoSyncPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    boolean wasActive = clientActive;
                    clientEgo = payload.ego();
                    clientActive = payload.active();
                    if (clientActive && !wasActive) {
                        stopEgoMusic(context.client());
                        activeThemeInstance = new PositionedSoundInstance(
                                EGO_THEME_EVENT.getId(), SoundCategory.RECORDS,
                                0.85f, 1.0f, SoundInstance.createRandom(),
                                false, 0, SoundInstance.AttenuationType.NONE,
                                0.0, 0.0, 0.0, true
                        );
                        context.client().getSoundManager().play(activeThemeInstance);
                    } else if (!clientActive && wasActive) {
                        stopEgoMusic(context.client());
                    }
                })
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleEgoKey.wasPressed()) {
                if (client.player != null && client.getNetworkHandler() != null) {
                    client.getNetworkHandler().sendChatCommand("redmist toggle");
                }
            }
            if (clientActive && client.player != null && client.world != null && client.player.age % 2 == 0) {
                DustParticleEffect aura = new DustParticleEffect(new Vector3f(1.0f, 0.118f, 0.141f), 1.35f);
                double angle = client.player.age * 0.35;
                double x = client.player.getX() + Math.cos(angle) * 0.75;
                double z = client.player.getZ() + Math.sin(angle) * 0.75;
                double y = client.player.getY() + 0.9 + Math.sin(client.player.age * 0.2) * 0.45;
                client.world.addParticle(aura, x, y, z, 0.0, 0.03, 0.0);
                if (client.player.age % 6 == 0) {
                    client.world.addParticle(ParticleTypes.CRIMSON_SPORE, x, y + 0.2, z, 0.0, 0.02, 0.0);
                }
            }
        });

        HudRenderCallback.EVENT.register(this::renderEgoBar);
        WorldRenderEvents.AFTER_ENTITIES.register(this::renderEgoAura);
    }

    private void renderEgoBar(DrawContext ctx, net.minecraft.client.render.RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) {
            return;
        }

        int sw = ctx.getScaledWindowWidth();
        int sh = ctx.getScaledWindowHeight();

        // Лёгкая красная аура по краям экрана во время E.G.O.
        if (clientActive) {
            float pulse = 0.5f + 0.5f * (float) Math.sin(client.player.age * 0.18f);
            int edgeAlpha = (int) (26 + pulse * 24);
            int edgeColor = (edgeAlpha << 24) | 0xD91E2A;
            int border = 14;
            ctx.fill(0, 0, sw, border, edgeColor);
            ctx.fill(0, sh - border, sw, sh, edgeColor);
            ctx.fill(0, border, border, sh - border, edgeColor);
            ctx.fill(sw - border, border, sw, sh - border, edgeColor);
        }

        // Ширина как у слота (16px), высота компактная вертикальная (58px)
        int w = 16;
        int h = 58;
        int x = sw / 2 + 96;
        int y = sh - h - 22;

        // Рамка в духе слота инвентаря
        ctx.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xFF1A1A1D);
        ctx.fill(x - 1, y - 1, x + w + 1, y + h + 1, clientActive ? 0xFF9E1B24 : 0xFF555555);
        ctx.fill(x, y, x + w, y + h, 0xFF2B0B0E);

        // Внутренняя тень слота
        ctx.fill(x, y, x + 1, y + h, 0xFF140507);
        ctx.fill(x, y, x + w, y + 1, 0xFF140507);

        float ratio = Math.max(0.0f, Math.min(1.0f, clientEgo / 100.0f));
        int fillH = Math.round(h * ratio);
        if (fillH > 0) {
            int fillY = y + (h - fillH);
            int top = clientActive ? 0xFFFF3838 : 0xFFD61C27;
            int bot = clientActive ? 0xFF8C0D16 : 0xFF6B0B12;
            ctx.fillGradient(x + 1, fillY, x + w - 1, y + h - 1, top, bot);
            ctx.fill(x + 1, fillY, x + w - 1, Math.min(y + h - 1, fillY + 2), 0xFFFF9494);
        }

        // Тонкие деления 25 / 50 / 75%
        for (int i = 1; i <= 3; i++) {
            int ty = y + h - (h * i / 4);
            ctx.fill(x + 2, ty, x + w - 2, ty + 1, 0x33FFFFFF);
        }
    }

    private void renderEgoAura(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!clientActive || client.world == null || client.player == null) {
            return;
        }

        Vec3d camPos = context.camera().getPos();
        MatrixStack matrices = context.matrixStack();
        if (matrices == null) {
            return;
        }

        float tickDelta = context.tickCounter().getTickDelta(true);

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        for (PlayerEntity player : client.world.getPlayers()) {
            boolean isSelf = player == client.player;
            if (!isSelf && player.squaredDistanceTo(camPos) > 64 * 64) {
                continue;
            }
            if (isSelf && client.options.getPerspective().isFirstPerson()) {
                continue;
            }

            double px = player.prevX + (player.getX() - player.prevX) * tickDelta;
            double py = player.prevY + (player.getY() - player.prevY) * tickDelta;
            double pz = player.prevZ + (player.getZ() - player.prevZ) * tickDelta;

            matrices.push();
            matrices.translate(px - camPos.x, py - camPos.y, pz - camPos.z);

            float time = (player.age + tickDelta) * 0.16f;
            Matrix4f mat = matrices.peek().getPositionMatrix();

            // 1. Внутренние языки ауры — плотные, поднимаются от ног до уровня головы/выше
            drawRisingFlameRing(mat, 14, 0.56f, 0.34f, 2.35f, time, 0xCCFF1430, 0x00520410);
            // 2. Внешние рваные струи как у Хакари — шире у основания, уходят вверх и закручиваются
            drawRisingFlameRing(mat, 18, 0.92f, 0.62f, 2.95f, time * 1.25f + 1.7f, 0x78E60E2A, 0x002B0208);
            // 3. Тёмно-багровые разрывы в нижней трети для контраста силуэта
            drawRisingFlameRing(mat, 10, 0.66f, 0.50f, 1.35f, -time * 0.7f, 0x441B0207, 0x001B0207);

            matrices.pop();
        }

        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static void drawRisingFlameRing(
            Matrix4f mat,
            int blades,
            float baseRadius,
            float topRadius,
            float height,
            float phase,
            int bottomArgb,
            int topArgb
    ) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        for (int i = 0; i < blades; i++) {
            float cycle = ((phase * 0.35f) + (i * 0.37f)) % 1.0f;
            if (cycle < 0.0f) {
                cycle += 1.0f;
            }

            double angle = (Math.PI * 2.0 * i) / blades + phase * 0.22;
            float halfWidth = 0.14f + 0.09f * (float) Math.sin(phase + i * 1.9f);

            float y0 = cycle * 0.35f;
            float y1 = y0 + height * (0.65f + 0.35f * (float) Math.sin(i * 2.3f + phase));

            float r0 = baseRadius * (0.88f + 0.18f * (float) Math.cos(phase * 1.4f + i));
            float r1 = topRadius * (0.75f + 0.45f * (float) Math.sin(phase * 1.9f + i * 1.3f));

            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);
            float tx = -sin * halfWidth;
            float tz = cos * halfWidth;

            float x0 = cos * r0;
            float z0 = sin * r0;
            float x1 = cos * r1;
            float z1 = sin * r1;

            // Плавное затухание к концу цикла подъёма
            float lifeFade = (float) Math.sin(cycle * Math.PI);
            int botCol = scaleAlpha(bottomArgb, 0.55f + 0.45f * lifeFade);

            buffer.vertex(mat, x0 - tx, y0, z0 - tz).color(botCol);
            buffer.vertex(mat, x0 + tx, y0, z0 + tz).color(botCol);
            buffer.vertex(mat, x1 + tx * 0.35f, y1, z1 + tz * 0.35f).color(topArgb);
            buffer.vertex(mat, x1 - tx * 0.35f, y1, z1 - tz * 0.35f).color(topArgb);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    private static int scaleAlpha(int argb, float factor) {
        int a = (argb >>> 24) & 0xFF;
        int na = Math.max(0, Math.min(255, Math.round(a * factor)));
        return (na << 24) | (argb & 0x00FFFFFF);
    }

    private static void stopEgoMusic(MinecraftClient client) {
        if (activeThemeInstance != null) {
            client.getSoundManager().stop(activeThemeInstance);
            activeThemeInstance = null;
        }
    }
}
