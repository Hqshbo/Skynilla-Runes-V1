package com.example.runes.mixin;

import com.example.runes.Effects;
import com.example.runes.Sources;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FishingHook.class)
public abstract class FishingHookMixin {
    // A result of 1 means something was caught
    @Inject(method = "retrieve", at = @At("RETURN"))
    private void skynillarunes$caught(ItemStack rod, CallbackInfoReturnable<Integer> cir) {
        FishingHook hook = (FishingHook) (Object) this;
        if (cir.getReturnValue() != 1 || !(hook.getPlayerOwner() instanceof ServerPlayer player)) return;
        Sources.fished(player, rod);
        Effects.fished(hook, rod);
    }
}
