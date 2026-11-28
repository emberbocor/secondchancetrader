package io.github.emberbocor.secondchancetrader.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import io.github.emberbocor.secondchancetrader.trade.LostItemTrades;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.inventory.MerchantResultSlot;
import net.minecraft.world.inventory.Slot;

@Mixin(Slot.class)
public abstract class SlotMixin {
    @Shadow
    @Final
    public Container container;

    // Every way of taking the result of a trade checks mayPickup on the server: click, shift-click, number keys,
    // dropping it and collecting with a double click.
    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
    private void secondchancetrader$onlyOwnerTakesLostItem(Player player, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof MerchantResultSlot slot && container instanceof MerchantContainer trade
                && !LostItemTrades.mayTake(trade.getActiveOffer(), ((MerchantResultSlotAccessor) slot).secondchancetrader$getMerchant(), player)) {
            cir.setReturnValue(false);
        }
    }
}
