package com.example.runes;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

public class RunesMod implements ModInitializer {
    public static final String MOD_ID = "skynilla_runes";
    private static final String KEY = "skynilla_rune";

    @Override
    public void onInitialize() {
        for (Rune rune : Rune.values()) {
            ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(MOD_ID, rune.id));
            Item.Properties properties = new Item.Properties().setId(key).stacksTo(16).fireResistant()
                    .component(DataComponents.CUSTOM_NAME, line(rune.title, rune.color))
                    .component(DataComponents.LORE, new ItemLore(List.of(
                            line("Combine with gear in an anvil.", ChatFormatting.GRAY),
                            line(rune.rarity + " RUNE", rune.color).copy().withStyle(ChatFormatting.BOLD))));
            rune.item = Registry.register(BuiltInRegistries.ITEM, key, new Item(properties));
        }
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(tab -> {
            for (Rune rune : Rune.values()) tab.accept(rune.item);
        });
        Effects.initialize();
        Sources.initialize();
    }

    private static Component line(String text, ChatFormatting color) {
        return Component.literal(text).withStyle(style -> style.withColor(color).withItalic(false));
    }

    /** The rune on this item, or null. Each item holds one. */
    public static Rune on(ItemStack stack) {
        if (stack.isEmpty()) return null;
        String id = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getStringOr(KEY, "");
        if (id.isEmpty()) return null;
        for (Rune rune : Rune.values()) {
            if (rune.id.equals(id)) return rune;
        }
        return null;
    }

    public static Rune byItem(ItemStack stack) {
        for (Rune rune : Rune.values()) {
            if (stack.is(rune.item)) return rune;
        }
        return null;
    }

    /** The gear with the rune added, keeping its other tooltip lines. */
    public static ItemStack apply(ItemStack gear, Rune rune) {
        ItemStack result = gear.copy();
        Rune old = on(gear);
        CompoundTag tag = result.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putString(KEY, rune.id);
        result.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        List<Component> lines = new ArrayList<>(result.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).lines());
        if (old != null) lines.removeIf(each -> each.getString().startsWith("Rune: "));
        lines.add(line("Rune: " + rune.title.replace(" Rune", ""), rune.color));
        result.set(DataComponents.LORE, new ItemLore(lines));
        return result;
    }
}
