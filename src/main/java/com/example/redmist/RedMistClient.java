package com.example.redmist;

import com.example.redmist.net.EgoSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public class RedMistClient implements ClientModInitializer {
    public static float clientEgo = 0.0f;
    public static boolean clientActive = false;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(EgoSyncPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    clientEgo = payload.ego();
                    clientActive = payload.active();
                })
        );

        HudRenderCallback.EVENT.register(this::renderEgoBar);
    }

    private void renderEgoBar(DrawContext ctx, RenderTickCounter tickCounter) {
        int x = 14;
        int y = 40;
        int w = 14;
        int h = 140;

        ctx.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xAA09090B);
        ctx.fill(x, y, x + w, y + h, 0xFF2B0707);

        float ratio = Math.max(0.0f, Math.min(1.0f, clientEgo / 100.0f));
        int fillH = Math.round(h * ratio);
        int fillTop = y + (h - fillH);

        int color = clientActive ? 0xFFFF2A2A : 0xFFB91C1C;
        ctx.fill(x, fillTop, x + w, y + h, color);
    }
}
