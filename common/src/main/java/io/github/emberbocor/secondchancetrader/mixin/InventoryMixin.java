package io.github.emberbocor.secondchancetrader.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.emberbocor.secondchancetrader.lost.DeathDrops;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

@Mixin(Inventory.class)
public abstract class InventoryMixin {
    @Shadow
    @Final
    public Player player;

    // Vanilla calls dropAll only from Player#dropEquipment on death, after the curse of vanishing items are destroyed.
    @Inject(method = "dropAll", at = @At("HEAD"))
    private void secondchancetrader$startDeathDrops(CallbackInfo ci) {
        DeathDrops.startDropping(player);
    }

    @Inject(method = "dropAll", at = @At("RETURN"))
    private void secondchancetrader$stopDeathDrops(CallbackInfo ci) {
        DeathDrops.stopDropping();
    }
}
