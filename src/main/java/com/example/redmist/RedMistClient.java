package com.example.redmist;

import com.example.redmist.net.EgoSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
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
        });

        HudRenderCallback.EVENT.register(this::renderEgoBar);
    }

    private void renderEgoBar(DrawContext ctx, net.minecraft.client.render.RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) {
            return;
        }

        int x = 12;
        int y = (ctx.getScaledWindowHeight() - 140) / 2;
        int w = 14;
        int h = 140;

        // Тёмная рамка + тёмно-бордовый фон шкалы (как на скриншоте)
        ctx.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF09090B);
        ctx.fill(x, y, x + w, y + h, 0xFF3A0909);

        float ratio = Math.max(0.0f, Math.min(1.0f, clientEgo / 100.0f));
        int fillH = Math.round(h * ratio);
        int fillColor = clientActive ? 0xFFFF2A2A : 0xFFB81414;
        ctx.fill(x, y + (h - fillH), x + w, y + h, fillColor);
    }

    private static void stopEgoMusic(MinecraftClient client) {
        if (activeThemeInstance != null) {
            client.getSoundManager().stop(activeThemeInstance);
            activeThemeInstance = null;
        }
    }
}
