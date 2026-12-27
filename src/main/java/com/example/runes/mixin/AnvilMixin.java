package com.example.runes.mixin;

import com.example.runes.Rune;
import com.example.runes.RunesMod;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class AnvilMixin {
    @Shadow @Final private DataSlot cost;

    @Inject(method = "createResult", at = @At("RETURN"))
    private void skynillarunes$apply(CallbackInfo ci) {
        AnvilMenu menu = (AnvilMenu) (Object) this;
        ItemStack gear = menu.getSlot(0).getItem();
        ItemStack added = menu.getSlot(1).getItem();
        Rune rune = RunesMod.byItem(added);
        // One rune is used per anvil use, so a stack must be split first
        if (rune == null || added.getCount() != 1 || !gear.is(rune.gear) || RunesMod.on(gear) == rune) return;
        menu.getSlot(2).set(RunesMod.apply(gear, rune));
        cost.set(10);
        menu.broadcastChanges();
    }
}
