package io.github.emberbocor.secondchancetrader.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.inventory.MerchantResultSlot;
import net.minecraft.world.item.trading.Merchant;

@Mixin(MerchantResultSlot.class)
public interface MerchantResultSlotAccessor {
    @Accessor("merchant")
    Merchant secondchancetrader$getMerchant();
}
