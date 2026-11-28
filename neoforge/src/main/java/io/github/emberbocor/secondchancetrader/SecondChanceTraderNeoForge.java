package io.github.emberbocor.secondchancetrader;

import io.github.emberbocor.secondchancetrader.config.ServerConfig;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

@Mod(SecondChanceTrader.MODID)
public class SecondChanceTraderNeoForge {
    public SecondChanceTraderNeoForge() {
        NeoForge.EVENT_BUS.addListener((ServerAboutToStartEvent event) -> ServerConfig.load());
    }
}
