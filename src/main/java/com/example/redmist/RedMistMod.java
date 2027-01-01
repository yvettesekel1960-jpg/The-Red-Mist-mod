package com.example.redmist;

import com.example.redmist.ability.RedMistAbilities;
import com.example.redmist.ego.EgoManager;
import com.example.redmist.item.ModItems;
import com.example.redmist.net.EgoSyncPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class RedMistMod implements ModInitializer {
    public static final String MOD_ID = "redmist";

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(EgoSyncPayload.ID, EgoSyncPayload.CODEC);
        ModItems.init();

        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, damageTaken, blocked) -> {
            if (source.getAttacker() instanceof ServerPlayerEntity player) {
                EgoManager.addEgo(player, Math.min(12.0f, damageTaken * 1.2f));
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                EgoManager.tick(player);
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                EgoManager.clear(handler.player.getUuid()));

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("redmist")
                        .then(CommandManager.literal("give").executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            p.giveItemStack(new ItemStack(ModItems.MIMICRY));
                            p.giveItemStack(new ItemStack(ModItems.MIMICRY_SCYTHE));
                            return 1;
                        }))
                        .then(CommandManager.literal("ego").executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            EgoManager.addEgo(p, 100.0f);
                            p.sendMessage(Text.literal("E.G.O. заполнен"), false);
                            return 1;
                        }))
                        .then(CommandManager.literal("toggle").executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            boolean ok = EgoManager.tryToggleRedMist(p);
                            p.sendMessage(Text.literal(ok ? "Red Mist активирован" : "Недостаточно E.G.O. / выключено"), false);
                            return 1;
                        }))
                        .then(CommandManager.literal("onrush").executes(ctx -> {
                            RedMistAbilities.onrush(ctx.getSource().getPlayerOrThrow());
                            return 1;
                        }))
                        .then(CommandManager.literal("vsplit").executes(ctx -> {
                            RedMistAbilities.verticalSplit(ctx.getSource().getPlayerOrThrow());
                            return 1;
                        }))
                        .then(CommandManager.literal("gsplit").executes(ctx -> {
                            RedMistAbilities.greatSplitHorizontal(ctx.getSource().getPlayerOrThrow());
                            return 1;
                        }))
                )
        );
    }
}
