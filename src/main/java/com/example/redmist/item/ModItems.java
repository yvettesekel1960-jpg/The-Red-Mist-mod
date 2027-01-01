package com.example.redmist.item;

import com.example.redmist.RedMistMod;
import com.example.redmist.ability.RedMistAbilities;
import com.example.redmist.ego.EgoManager;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public final class ModItems {
    public static final Item MIMICRY = register("mimicry",
            new MimicrySwordItem(new Item.Settings().attributeModifiers(
                    SwordItem.createAttributeModifiers(ToolMaterials.NETHERITE, 7, -2.4f)
            ), false));

    public static final Item MIMICRY_SCYTHE = register("mimi_scythe",
            new MimicrySwordItem(new Item.Settings().attributeModifiers(
                    SwordItem.createAttributeModifiers(ToolMaterials.NETHERITE, 9, -2.8f)
            ), true));

    private ModItems() {}

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(RedMistMod.MOD_ID, name), item);
    }

    public static void init() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.add(MIMICRY);
            entries.add(MIMICRY_SCYTHE);
        });
    }

    private static final class MimicrySwordItem extends SwordItem {
        private final boolean scythe;

        private MimicrySwordItem(Settings settings, boolean scythe) {
            super(ToolMaterials.NETHERITE, settings);
            this.scythe = scythe;
        }

        @Override
        public TypedActionResult<net.minecraft.item.ItemStack> use(World world, PlayerEntity user, Hand hand) {
            net.minecraft.item.ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient && user instanceof ServerPlayerEntity sp) {
                if (user.isSneaking()) {
                    RedMistAbilities.greatSplitHorizontal(sp);
                } else if (scythe) {
                    RedMistAbilities.verticalSplit(sp);
                } else {
                    RedMistAbilities.onrush(sp);
                }
                if (EgoManager.isActive(sp)) {
                    EgoManager.addEgo(sp, 0.0f);
                }
                user.getItemCooldownManager().set(this, 25);
            }
            return TypedActionResult.success(stack, world.isClient());
        }
    }
}
