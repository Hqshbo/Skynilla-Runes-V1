package com.example.runes.mixin;

import com.example.runes.Sources;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BrushableBlockEntity.class)
public abstract class BrushableMixin {
    @Inject(method = "dropContent", at = @At("HEAD"), require = 0)
    private void skynillarunes$brushed(CallbackInfo ci) {
        Sources.brushed((BrushableBlockEntity) (Object) this);
    }
}
