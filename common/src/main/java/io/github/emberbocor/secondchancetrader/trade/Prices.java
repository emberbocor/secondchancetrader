package io.github.emberbocor.secondchancetrader.trade;

import java.util.Map;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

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

    static int price(ItemStack stack, double multiplier, Map<Identifier, Integer> itemValues) {
        long value = basePrice(baseRarity(stack)) + contentValue(stack, itemValues);
        long price = Math.round(value * multiplier);
        return (int) Math.max(MIN_PRICE, Math.min(MAX_PRICE, price));
    }

    // Preserve the 1.21.1 price for vanilla items whose default rarity changed.
    private static Rarity baseRarity(ItemStack stack) {
        Rarity rarity = stack.getOrDefault(DataComponents.RARITY, Rarity.COMMON);
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) || stack.hasNonDefault(DataComponents.RARITY)) {
            return rarity;
        }
        return switch (id.getPath()) {
            case "angler_pottery_sherd", "archer_pottery_sherd", "arms_up_pottery_sherd",
                    "blade_pottery_sherd", "bolt_armor_trim_smithing_template", "brewer_pottery_sherd",
                    "burn_pottery_sherd", "chainmail_boots", "chainmail_chestplate",
                    "chainmail_helmet", "chainmail_leggings", "coast_armor_trim_smithing_template",
                    "danger_pottery_sherd", "disc_fragment_5", "dune_armor_trim_smithing_template",
                    "echo_shard", "explorer_pottery_sherd", "eye_armor_trim_smithing_template",
                    "flow_armor_trim_smithing_template", "flow_pottery_sherd", "friend_pottery_sherd",
                    "goat_horn", "guster_pottery_sherd", "heartbreak_pottery_sherd",
                    "heart_pottery_sherd", "host_armor_trim_smithing_template", "howl_pottery_sherd",
                    "miner_pottery_sherd", "mourner_pottery_sherd", "nautilus_shell",
                    "netherite_upgrade_smithing_template", "ominous_bottle", "plenty_pottery_sherd",
                    "prize_pottery_sherd", "raiser_armor_trim_smithing_template", "recovery_compass",
                    "rib_armor_trim_smithing_template", "scrape_pottery_sherd", "sentry_armor_trim_smithing_template",
                    "shaper_armor_trim_smithing_template", "sheaf_pottery_sherd", "shelter_pottery_sherd",
                    "silence_armor_trim_smithing_template", "skull_pottery_sherd", "sniffer_egg",
                    "snort_pottery_sherd", "snout_armor_trim_smithing_template", "spire_armor_trim_smithing_template",
                    "tide_armor_trim_smithing_template", "vex_armor_trim_smithing_template", "ward_armor_trim_smithing_template",
                    "wayfinder_armor_trim_smithing_template", "wild_armor_trim_smithing_template" -> Rarity.COMMON;
            case "dragon_head", "elytra", "enchanted_book",
                    "nether_star", "skull_banner_pattern", "wither_skeleton_skull" -> Rarity.UNCOMMON;
            case "conduit", "end_crystal", "golden_apple",
                    "music_disc_11", "music_disc_13", "music_disc_5",
                    "music_disc_blocks", "music_disc_cat", "music_disc_chirp",
                    "music_disc_creator_music_box", "music_disc_far", "music_disc_mall",
                    "music_disc_mellohi", "music_disc_precipice", "music_disc_relic",
                    "music_disc_stal", "music_disc_strad", "music_disc_wait",
                    "music_disc_ward" -> Rarity.RARE;
            case "enchanted_golden_apple", "mojang_banner_pattern", "trident" -> Rarity.EPIC;
            default -> rarity;
        };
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
    private static long contentValue(ItemInstance stack, Map<Identifier, Integer> itemValues) {
        long value = enchantmentLevels(stack)
                + (long) itemValues.getOrDefault(BuiltInRegistries.ITEM.getKey(stack.typeHolder().value()), 0) * stack.count();
        for (ItemInstance content : stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems()) {
            value += contentValue(content, itemValues);
        }
        for (ItemInstance content : stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY).items()) {
            value += contentValue(content, itemValues);
        }
        return value;
    }

    /**
     * The levels of the enchantments on the item and of the enchantments stored in an enchanted book.
     */
    private static int enchantmentLevels(ItemInstance stack) {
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
