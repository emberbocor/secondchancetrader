package io.github.emberbocor.secondchancetrader.trade;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * Emerald price of a lost stack: a base price from the item's rarity plus the total level of its enchantments,
 * multiplied by the config multiplier, rounded and kept between 1 and 64.
 */
final class Prices {
    static final int MIN_PRICE = 1;
    static final int MAX_PRICE = 64;

    private Prices() {
    }

    static int price(ItemStack stack, double multiplier) {
        int value = basePrice(stack.getOrDefault(DataComponents.RARITY, Rarity.COMMON)) + enchantmentLevels(stack);
        long price = Math.round(value * multiplier);
        return (int) Math.max(MIN_PRICE, Math.min(MAX_PRICE, price));
    }

    /**
     * The rarity the item has by itself; vanilla only raises the shown rarity for enchantments, which are counted apart.
     * Rarities added by other mods count as common.
     */
    private static int basePrice(Rarity rarity) {
        if (rarity == Rarity.EPIC) {
            return 16;
        }
        if (rarity == Rarity.RARE) {
            return 8;
        }
        if (rarity == Rarity.UNCOMMON) {
            return 4;
        }
        return 1;
    }

    /**
     * The levels of the enchantments on the item and of the enchantments stored in an enchanted book.
     */
    private static int enchantmentLevels(ItemStack stack) {
        return levels(stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY))
                + levels(stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY));
    }

    private static int levels(ItemEnchantments enchantments) {
        int levels = 0;
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
            levels += entry.getIntValue();
        }
        return levels;
    }
}
