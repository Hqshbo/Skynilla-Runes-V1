package com.example.runes;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

/** Where each rune comes from. Slayer runes are handled by Skynilla through item tags. */
public final class Sources {
    private static boolean roll(Level level, int oneIn) {
        return level.getRandom().nextInt(oneIn) == 0;
    }

    private static void drop(Level level, BlockPos pos, Rune rune) {
        Block.popResource(level, pos, new ItemStack(rune.item));
    }

    public static void initialize() {
        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            String path = key.identifier().getPath();
            Rune rune = null;
            float chance = 0;
            if (path.equals("chests/igloo_chest")) {
                rune = Rune.GLACIAL;
                chance = 0.10f;
            } else if (path.startsWith("chests/underwater_ruin")) {
                rune = Rune.WAKE;
                chance = 0.15f;
            } else if (path.startsWith("chests/village/")) {
                rune = Rune.HARVEST;
                chance = 0.10f;
            } else if (path.equals("gameplay/sniffer_digging")) {
                rune = Rune.EARTHEN;
                chance = 0.01f;
            }
            if (rune == null) return;
            table.withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                    .when(LootItemRandomChanceCondition.randomChance(chance))
                    .add(LootItem.lootTableItem(rune.item)));
        });

        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (level.isClientSide() || player.isCreative()) return;
            String block = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
            if (block.equals("cherry_leaves") && roll(level, 300)) drop(level, pos, Rune.BLOSSOM);
            boolean ore = block.endsWith("_ore") || block.equals("amethyst_cluster") || block.equals("ancient_debris");
            if (!ore) return;
            for (var entry : player.getMainHandItem().getEnchantments().entrySet()) {
                if (entry.getKey().is(Enchantments.SILK_TOUCH)) return;
            }
            if (roll(level, 1000)) drop(level, pos, Rune.SPARKLE);
        });
    }

    public static void fished(ServerPlayer player, ItemStack rod) {
        int luck = 0;
        for (var entry : rod.getEnchantments().entrySet()) {
            if (entry.getKey().is(Enchantments.LUCK_OF_THE_SEA)) luck = entry.getIntValue();
        }
        if (player.level().getRandom().nextInt(5000) < 1 + luck) {
            player.drop(new ItemStack(Rune.TIDAL_LORD.item), false);
        }
    }

    public static void cooked(AbstractFurnaceBlockEntity furnace) {
        Level level = furnace.getLevel();
        if (level == null || level.isClientSide() || !roll(level, 10000)) return;
        drop(level, furnace.getBlockPos().above(), Rune.BOILING);
    }

    public static void brushed(BrushableBlockEntity block) {
        Level level = block.getLevel();
        if (level == null || level.isClientSide()) return;
        String name = BuiltInRegistries.BLOCK.getKey(block.getBlockState().getBlock()).getPath();
        if (name.equals("suspicious_sand") && roll(level, 50)) drop(level, block.getBlockPos().above(), Rune.DUNE);
    }
}
