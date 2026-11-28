package io.github.emberbocor.secondchancetrader.config;

import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import com.electronwill.nightconfig.core.UnmodifiableConfig;

import io.github.emberbocor.secondchancetrader.SecondChanceTrader;
import io.github.emberbocor.secondchancetrader.lost.LossCause;

final class ServerConfigReader {
    private static final Set<String> KEYS = Set.of("lossCauses", "maxOffersPerTrader", "maxStoredPerPlayer", "priceMultiplier");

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
                priceMultiplier(config, defaults.priceMultiplier()));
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
}
