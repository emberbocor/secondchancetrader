package io.github.emberbocor.secondchancetrader.config;

import java.nio.file.Path;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import com.electronwill.nightconfig.core.UnmodifiableConfig;

import io.github.emberbocor.secondchancetrader.SecondChanceTrader;
import io.github.emberbocor.secondchancetrader.lost.LossCause;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

final class ServerConfigReader {
    private static final Set<String> KEYS = Set.of("lossCauses", "maxOffersPerTrader", "maxStoredPerPlayer", "priceMultiplier", "itemValues");
    private static final Pattern WHOLE_NUMBER = Pattern.compile("-?[0-9]{1,9}");

    private final Path file;

    ServerConfigReader(Path file) {
        this.file = file;
    }

    ServerConfig.Settings read(UnmodifiableConfig config) {
        ServerConfig.Settings defaults = ServerConfig.DEFAULTS;
        if (config == null) {
            return defaults;
        }
        for (UnmodifiableConfig.Entry entry : config.entrySet()) {
            if (!KEYS.contains(entry.getKey())) {
                SecondChanceTrader.LOGGER.warn("{}: unknown option '{}', ignored", file, entry.getKey());
            }
        }
        return new ServerConfig.Settings(lossCauses(config, defaults.lossCauses()),
                wholeNumber(config, "maxOffersPerTrader", ServerConfig.MIN_OFFERS, ServerConfig.MAX_OFFERS, defaults.maxOffersPerTrader()),
                wholeNumber(config, "maxStoredPerPlayer", ServerConfig.MIN_STORED, ServerConfig.MAX_STORED, defaults.maxStoredPerPlayer()),
                priceMultiplier(config, defaults.priceMultiplier()),
                itemValues(config, defaults.itemValues()));
    }

    private Set<LossCause> lossCauses(UnmodifiableConfig config, Set<LossCause> fallback) {
        Object value = config.get("lossCauses");
        if (value == null) {
            return fallback;
        }
        if (!(value instanceof List<?> list)) {
            SecondChanceTrader.LOGGER.warn("{}: lossCauses must be a list such as [\"despawn\", \"lava\"], got '{}'; using all causes", file, value);
            return fallback;
        }
        Set<LossCause> causes = EnumSet.noneOf(LossCause.class);
        for (Object element : list) {
            LossCause cause = element instanceof String string ? LossCause.byId(string) : null;
            if (cause == null) {
                SecondChanceTrader.LOGGER.warn(
                        "{}: lossCauses must only hold \"despawn\", \"lava\", \"fire\", \"cactus\", \"explosion\" or \"void\", got '{}'; using all causes",
                        file, element);
                return fallback;
            }
            causes.add(cause);
        }
        return causes;
    }

    private int wholeNumber(UnmodifiableConfig config, String key, int min, int max, int fallback) {
        Object value = config.get(key);
        if (value == null) {
            return fallback;
        }
        if ((value instanceof Integer || value instanceof Long) && ((Number) value).longValue() >= min && ((Number) value).longValue() <= max) {
            return ((Number) value).intValue();
        }
        SecondChanceTrader.LOGGER.warn("{}: {} must be a whole number from {} to {}, got '{}'; using {}", file, key, min, max, value, fallback);
        return fallback;
    }

    private double priceMultiplier(UnmodifiableConfig config, double fallback) {
        Object value = config.get("priceMultiplier");
        if (value == null) {
            return fallback;
        }
        if (value instanceof Number number && number.doubleValue() >= ServerConfig.MIN_PRICE_MULTIPLIER
                && number.doubleValue() <= ServerConfig.MAX_PRICE_MULTIPLIER) {
            return number.doubleValue();
        }
        SecondChanceTrader.LOGGER.warn("{}: priceMultiplier must be a number from {} to {}, got '{}'; using {}",
                file, ServerConfig.MIN_PRICE_MULTIPLIER, ServerConfig.MAX_PRICE_MULTIPLIER, value, fallback);
        return fallback;
    }

    // Forge deprecates this registry, but it is the shared vanilla item lookup.
    @SuppressWarnings("deprecation")
    private Map<ResourceLocation, Integer> itemValues(UnmodifiableConfig config, Map<ResourceLocation, Integer> fallback) {
        Object value = config.get("itemValues");
        if (value == null) {
            return fallback;
        }
        if (!(value instanceof List<?> list)) {
            SecondChanceTrader.LOGGER.warn("{}: itemValues must be a list such as [\"minecraft:diamond=1\"], got '{}'; using the default list",
                    file, value);
            return fallback;
        }
        Map<ResourceLocation, Integer> values = new LinkedHashMap<>();
        for (Object element : list) {
            ResourceLocation item = null;
            Integer emeralds = null;
            if (element instanceof String string) {
                int separator = string.lastIndexOf('=');
                if (separator > 0) {
                    item = ResourceLocation.tryParse(string.substring(0, separator).trim());
                    emeralds = parseWholeNumber(string.substring(separator + 1).trim());
                }
            }
            if (item == null || emeralds == null) {
                SecondChanceTrader.LOGGER.warn("{}: itemValues entry '{}' is not of the form \"minecraft:diamond=1\", skipped", file, element);
            } else if (!BuiltInRegistries.ITEM.containsKey(item)) {
                SecondChanceTrader.LOGGER.warn("{}: itemValues entry '{}' does not name a known item, skipped", file, element);
            } else if (emeralds < ServerConfig.MIN_ITEM_VALUE || emeralds > ServerConfig.MAX_ITEM_VALUE) {
                SecondChanceTrader.LOGGER.warn("{}: itemValues entry '{}' must use a whole number from {} to {}, skipped",
                        file, element, ServerConfig.MIN_ITEM_VALUE, ServerConfig.MAX_ITEM_VALUE);
            } else {
                if (values.containsKey(item)) {
                    SecondChanceTrader.LOGGER.warn("{}: itemValues lists {} more than once; the last entry '{}' applies", file, item, element);
                }
                values.put(item, emeralds);
            }
        }
        return values;
    }

    private static Integer parseWholeNumber(String text) {
        return WHOLE_NUMBER.matcher(text).matches() ? Integer.valueOf(text) : null;
    }
}
