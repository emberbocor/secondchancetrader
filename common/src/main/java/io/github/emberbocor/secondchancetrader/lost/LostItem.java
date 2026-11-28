package io.github.emberbocor.secondchancetrader.lost;

import java.util.UUID;

import net.minecraft.world.item.ItemStack;

/**
 * One lost stack of a player, exactly as it was when it was lost. The id tells records apart.
 */
public record LostItem(UUID id, ItemStack stack) {
}
