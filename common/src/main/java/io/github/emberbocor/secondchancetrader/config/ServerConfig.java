package io.github.emberbocor.secondchancetrader.config;

import java.nio.file.Path;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import io.github.emberbocor.secondchancetrader.lost.LossCause;
import io.github.emberbocor.secondchancetrader.platform.Services;
import net.minecraft.resources.ResourceLocation;

public final class ServerConfig {
    static final int MIN_OFFERS = 1;
    static final int MAX_OFFERS = 30;
    static final int MIN_STORED = 1;
    static final int MAX_STORED = 100;
    static final double MIN_PRICE_MULTIPLIER = 0.1;
    static final double MAX_PRICE_MULTIPLIER = 10.0;
    static final int MIN_ITEM_VALUE = 0;
    static final int MAX_ITEM_VALUE = 64;
    static final Settings DEFAULTS = new Settings(EnumSet.allOf(LossCause.class), 10, 50, 1.0, defaultItemValues());

    private static volatile Settings settings = DEFAULTS;

    private ServerConfig() {
    }

    public static void load() {
        settings = DEFAULTS;
        Path file = Services.PLATFORM.getConfigDirectory().resolve(ServerConfigFile.FILE_NAME);
        settings = new ServerConfigReader(file).read(ServerConfigFile.load(file).orElse(null));
    }

    public static Settings settings() {
        return settings;
    }

    /**
     * Emeralds per item: diamonds and netherite, and diamond and netherite gear by the diamonds in its recipe
     * (netherite gear adds 8 for the ingot). Same as the itemValues written to a new config file.
     */
    private static Map<ResourceLocation, Integer> defaultItemValues() {
        Map<ResourceLocation, Integer> values = new LinkedHashMap<>();
        Object[] entries = {
                "diamond", 1, "diamond_block", 9,
                "ancient_debris", 2, "netherite_scrap", 2, "netherite_ingot", 8, "netherite_block", 64,
                "diamond_sword", 2, "diamond_pickaxe", 3, "diamond_axe", 3, "diamond_shovel", 1, "diamond_hoe", 2,
                "diamond_helmet", 5, "diamond_chestplate", 8, "diamond_leggings", 7, "diamond_boots", 4, "diamond_horse_armor", 8,
                "netherite_sword", 10, "netherite_pickaxe", 11, "netherite_axe", 11, "netherite_shovel", 9, "netherite_hoe", 10,
                "netherite_helmet", 13, "netherite_chestplate", 16, "netherite_leggings", 15, "netherite_boots", 12};
        for (int i = 0; i < entries.length; i += 2) {
            values.put(ResourceLocation.withDefaultNamespace((String) entries[i]), (Integer) entries[i + 1]);
        }
        return values;
    }

    public record Settings(Set<LossCause> lossCauses, int maxOffersPerTrader, int maxStoredPerPlayer, double priceMultiplier,
            Map<ResourceLocation, Integer> itemValues) {
        public Settings {
            lossCauses = Set.copyOf(lossCauses);
            itemValues = Map.copyOf(itemValues);
        }
    }
}
