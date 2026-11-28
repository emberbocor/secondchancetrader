package io.github.emberbocor.secondchancetrader.config;

import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Set;

import io.github.emberbocor.secondchancetrader.lost.LossCause;
import io.github.emberbocor.secondchancetrader.platform.Services;

public final class ServerConfig {
    static final int MIN_OFFERS = 1;
    static final int MAX_OFFERS = 10;
    static final int MIN_STORED = 1;
    static final int MAX_STORED = 100;
    static final double MIN_PRICE_MULTIPLIER = 0.1;
    static final double MAX_PRICE_MULTIPLIER = 10.0;
    static final Settings DEFAULTS = new Settings(EnumSet.allOf(LossCause.class), 3, 27, 1.0);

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

    public record Settings(Set<LossCause> lossCauses, int maxOffersPerTrader, int maxStoredPerPlayer, double priceMultiplier) {
        public Settings {
            lossCauses = Set.copyOf(lossCauses);
        }
    }
}
