package io.github.emberbocor.secondchancetrader;

import io.github.emberbocor.secondchancetrader.config.ServerConfig;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.fml.common.Mod;

@Mod(SecondChanceTrader.MODID)
public class SecondChanceTraderForge {
    public SecondChanceTraderForge() {
        ServerAboutToStartEvent.BUS.addListener(event -> ServerConfig.load());
    }
}
