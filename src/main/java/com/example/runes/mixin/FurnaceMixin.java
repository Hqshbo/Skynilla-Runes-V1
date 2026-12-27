package com.example.runes.mixin;

import com.example.runes.Sources;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class FurnaceMixin {
    // The furnace records its recipe each time an item finishes cooking
    @Inject(method = "setRecipeUsed", at = @At("HEAD"), require = 0)
    private void skynillarunes$cooked(CallbackInfo ci) {
        Sources.cooked((AbstractFurnaceBlockEntity) (Object) this);
    }
}
