package io.github.emberbocor.secondchancetrader.mixin;

import java.util.stream.Stream;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.emberbocor.secondchancetrader.lost.DeathDrops;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;

@Mixin(ItemUtils.class)
public abstract class ItemUtilsMixin {
    // Shulker boxes and bundles destroyed as item entities spill their contents as new item entities here.
    @Inject(method = "onContainerDestroyed", at = @At("HEAD"))
    private static void secondchancetrader$startSpill(ItemEntity container, Stream<ItemStack> contents, CallbackInfo ci) {
        DeathDrops.startSpill(container);
    }

    @Inject(method = "onContainerDestroyed", at = @At("RETURN"))
    private static void secondchancetrader$stopSpill(ItemEntity container, Stream<ItemStack> contents, CallbackInfo ci) {
        DeathDrops.stopSpill();
    }
}
