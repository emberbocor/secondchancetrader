package io.github.emberbocor.secondchancetrader.trade;

import java.util.Map;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * Emerald price of a lost stack: a base price from the stack's rarity, plus the total level of the enchantments on the
 * stack and on everything inside it, plus the item values of the stack and of everything inside it, multiplied by the
 * config multiplier, rounded and kept between 1 and 64.
 */
final class Prices {
    static final int MIN_PRICE = 1;
    static final int MAX_PRICE = 64;

    private Prices() {
    }

    static int price(ItemStack stack, double multiplier, Map<ResourceLocation, Integer> itemValues) {
        long value = basePrice(itemRarity(stack)) + contentValue(stack, itemValues);
        long price = Math.round(value * multiplier);
        return (int) Math.max(MIN_PRICE, Math.min(MAX_PRICE, price));
    }

    private static Rarity itemRarity(ItemStack stack) {
        // Use the master branch's base rarity for these two vanilla items.
        if (stack.is(Items.TRIDENT)) {
            return Rarity.EPIC;
        }
        if (stack.is(Items.PIGLIN_BANNER_PATTERN)) {
            return Rarity.UNCOMMON;
        }
        if (stack.isEnchanted()) {
            stack = stack.copy();
            stack.removeTagKey(ItemStack.TAG_ENCH);
        }
        return stack.getItem().getRarity(stack);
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
     * The enchantment levels and the item value (per item times the count) of the stack, plus the same for every stack
     * inside it: shulker boxes and other block items through their container contents, bundles through their bundle
     * contents.
     */
    private static long contentValue(ItemStack stack, Map<ResourceLocation, Integer> itemValues) {
        // Forge deprecates this registry, but it is the shared vanilla item lookup.
        @SuppressWarnings("deprecation")
        long value = enchantmentLevels(stack)
                + (long) itemValues.getOrDefault(BuiltInRegistries.ITEM.getKey(stack.getItem()), 0) * stack.getCount();
        CompoundTag container = null;
        if (stack.getItem() instanceof BlockItem) {
            container = BlockItem.getBlockEntityData(stack);
        } else if (stack.getItem() instanceof BundleItem) {
            container = stack.getTag();
        }
        if (container != null) {
            for (Tag tag : container.getList("Items", Tag.TAG_COMPOUND)) {
                ItemStack content = ItemStack.of((CompoundTag) tag);
                if (!content.isEmpty()) {
                    value += contentValue(content, itemValues);
                }
            }
        }
        return value;
    }

    /**
     * The levels of the enchantments on the item and of the enchantments stored in an enchanted book.
     */
    private static int enchantmentLevels(ItemStack stack) {
        return levels(stack.getEnchantmentTags()) + levels(EnchantedBookItem.getEnchantments(stack));
    }

    private static int levels(ListTag enchantments) {
        int total = 0;
        for (int level : EnchantmentHelper.deserializeEnchantments(enchantments).values()) {
            total += level;
        }
        return total;
    }
}
