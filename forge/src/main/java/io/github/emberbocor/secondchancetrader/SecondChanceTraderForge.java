package io.github.emberbocor.secondchancetrader;

import io.github.emberbocor.secondchancetrader.config.ServerConfig;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.fml.common.Mod;

@Mod(SecondChanceTrader.MODID)
public class SecondChanceTraderForge {
    public SecondChanceTraderForge() {
        MinecraftForge.EVENT_BUS.addListener((ServerAboutToStartEvent event) -> ServerConfig.load());
    }
}
