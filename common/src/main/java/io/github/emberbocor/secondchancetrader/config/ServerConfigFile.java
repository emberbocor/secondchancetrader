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
            # A whole number from 1 to 10.
            maxOffersPerTrader = 3

            # The most lost items remembered per player, a whole number from 1 to 100.
            # When a new item is recorded and the list is full, the oldest one is forgotten.
            maxStoredPerPlayer = 27

            # Multiplies every price, a number from 0.1 to 10.0.
            # Prices are rounded and always stay between 1 and 64 emeralds.
            priceMultiplier = 1.0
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
