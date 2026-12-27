package com.example.runes;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public enum Rune {
    GLACIAL("glacial", "Glacial Rune", "LEGENDARY", ChatFormatting.GOLD, "chestplates"),
    WAKE("wake", "Wake Rune", "EPIC", ChatFormatting.DARK_PURPLE, "boots"),
    BLOSSOM("blossom", "Blossom Rune", "EPIC", ChatFormatting.DARK_PURPLE, "armor"),
    HARVEST("harvest", "Harvest Rune", "RARE", ChatFormatting.BLUE, "harvest_tools"),
    TIDAL_LORD("tidal_lord", "Tidal Lord Rune", "MYTHIC", ChatFormatting.LIGHT_PURPLE, "rods"),
    EARTHEN("earthen", "Earthen Rune", "LEGENDARY", ChatFormatting.GOLD, "maces"),
    DUNE("dune", "Dune Rune", "LEGENDARY", ChatFormatting.GOLD, "swords"),
    BOILING("boiling", "Boiling Rune", "DIVINE", ChatFormatting.AQUA, "helmets"),
    SPARKLE("sparkle", "Sparkle Rune", "EPIC", ChatFormatting.DARK_PURPLE, "armor"),
    HORRIFIC("horrific", "Horrific Rune", "LEGENDARY", ChatFormatting.GOLD, "swords"),
    VENOMPIERCE("venompierce", "Venompierce Rune", "LEGENDARY", ChatFormatting.GOLD, "spears"),
    WINDSHOT("windshot", "Windshot Rune", "LEGENDARY", ChatFormatting.GOLD, "bows"),
    VOIDHUNTER("voidhunter", "Voidhunter Rune", "LEGENDARY", ChatFormatting.GOLD, "elytras"),
    KINDLEBREAK("kindlebreak", "Kindlebreak Rune", "LEGENDARY", ChatFormatting.GOLD, "pickaxes");

    public final String id;
    public final String title;
    public final String rarity;
    public final ChatFormatting color;
    public final TagKey<Item> gear;
    public Item item;

    Rune(String id, String title, String rarity, ChatFormatting color, String gear) {
        this.id = id;
        this.title = title;
        this.rarity = rarity;
        this.color = color;
        this.gear = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RunesMod.MOD_ID, gear));
    }
}
