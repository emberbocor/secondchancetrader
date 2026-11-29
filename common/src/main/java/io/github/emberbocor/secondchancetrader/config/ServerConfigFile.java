package io.github.emberbocor.secondchancetrader.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Optional;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.toml.TomlFormat;

import io.github.emberbocor.secondchancetrader.SecondChanceTrader;

final class ServerConfigFile {
    static final String FILE_NAME = SecondChanceTrader.MODID + "-server.toml";

    private static final String DEFAULT_TEXT = """
            # Second Chance Trader server config.
            # Created on the first server or world start.
            # Restart the server or reopen the singleplayer world to apply changes.

            # What makes an item a player dropped on death count as lost:
            # "despawn" (left on the ground until it vanished), "lava", "fire", "cactus",
            # "explosion" and "void" (fell out of the world).
            # Remove a cause to stop recording items lost that way; [] records nothing.
            lossCauses = ["despawn", "lava", "fire", "cactus", "explosion", "void"]

            # The most lost items a wandering trader offers to their owner, newest first.
            # A whole number from 1 to 30.
            maxOffersPerTrader = 10

            # The most lost items remembered per player, a whole number from 1 to 100.
            # When a new item is recorded and the list is full, the oldest one is forgotten.
            maxStoredPerPlayer = 50

            # Multiplies every price, a number from 0.1 to 10.0.
            # Prices are rounded and always stay between 1 and 64 emeralds.
            priceMultiplier = 1.0

            # Emeralds each item adds to the price of a lost stack, as "item=value" with a whole number
            # from 0 to 64 per item. Items not listed add 0. Items from other mods work too.
            # Price = (rarity base + enchantment levels + item values) x priceMultiplier, rounded, 1 to 64.
            # Rarity base: common 1, uncommon 4, rare 8, epic 16. Enchantment levels and item values count
            # the stack and everything inside a shulker box or bundle; the value is per item, times the count.
            # Example: a diamond chestplate with Protection IV and Unbreaking III costs 1 + 7 + 8 = 16;
            # a shulker box with 2 stacks of diamonds costs 1 + 128 = 129, so 64.
            itemValues = [
                "minecraft:diamond=1", "minecraft:diamond_block=9",
                "minecraft:ancient_debris=2", "minecraft:netherite_scrap=2",
                "minecraft:netherite_ingot=8", "minecraft:netherite_block=64",
                "minecraft:diamond_sword=2", "minecraft:diamond_pickaxe=3", "minecraft:diamond_axe=3",
                "minecraft:diamond_shovel=1", "minecraft:diamond_hoe=2",
                "minecraft:diamond_helmet=5", "minecraft:diamond_chestplate=8",
                "minecraft:diamond_leggings=7", "minecraft:diamond_boots=4", "minecraft:diamond_horse_armor=8",
                "minecraft:netherite_sword=10", "minecraft:netherite_pickaxe=11", "minecraft:netherite_axe=11",
                "minecraft:netherite_shovel=9", "minecraft:netherite_hoe=10",
                "minecraft:netherite_helmet=13", "minecraft:netherite_chestplate=16",
                "minecraft:netherite_leggings=15", "minecraft:netherite_boots=12"
            ]
            """;

    private ServerConfigFile() {
    }

    static Optional<UnmodifiableConfig> load(Path file) {
        if (!Files.exists(file)) {
            try {
                Files.createDirectories(file.getParent());
                Files.writeString(file, DEFAULT_TEXT, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
                SecondChanceTrader.LOGGER.info("Created {}", file);
            } catch (IOException e) {
                SecondChanceTrader.LOGGER.warn("Could not create {}, using the default settings: {}", file, e.getMessage());
            }
            return parse(file, DEFAULT_TEXT);
        }

        try {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            return parse(file, text.startsWith("﻿") ? text.substring(1) : text);
        } catch (IOException e) {
            SecondChanceTrader.LOGGER.warn("Could not read {}, using the default settings; file left unchanged: {}", file, e.getMessage());
            return Optional.empty();
        }
    }

    private static Optional<UnmodifiableConfig> parse(Path file, String text) {
        try {
            return Optional.of(TomlFormat.instance().createParser().parse(text));
        } catch (RuntimeException e) {
            SecondChanceTrader.LOGGER.warn("Could not parse {}, using the default settings; file left unchanged: {}", file, e.getMessage());
            return Optional.empty();
        }
    }
}
