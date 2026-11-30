package io.github.emberbocor.secondchancetrader.mixin;

import java.util.List;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.emberbocor.secondchancetrader.trade.LostItemTrades;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.storage.ValueOutput;

@Mixin(AbstractVillager.class)
public abstract class AbstractVillagerMixin {
    @Shadow
    @Nullable
    private Player tradingPlayer;

    @Shadow
    @Nullable
    protected MerchantOffers offers;

    @Unique
    @Nullable
    private List<LostItemTrades.IndexedOffer> secondchancetrader$hiddenOffers;

    // A wandering trader trades with one player at a time: vanilla only lets a player start when nobody trades, and
    // every way a trade ends (closing the screen, leaving, dying, the trader dying or changing dimension) sets null.
    @Inject(method = "setTradingPlayer", at = @At("HEAD"))
    private void secondchancetrader$changeTradingPlayer(@Nullable Player player, CallbackInfo ci) {
        if ((Object) this instanceof WanderingTrader trader && !trader.level().isClientSide() && player != tradingPlayer) {
            if (player == null) {
                LostItemTrades.removeOffers(offers);
            } else {
                LostItemTrades.changeTradingPlayer(trader.getOffers(), player);
            }
        }
    }

    @Inject(method = "notifyTrade", at = @At("HEAD"))
    private void secondchancetrader$traded(MerchantOffer offer, CallbackInfo ci) {
        if (((AbstractVillager) (Object) this).level() instanceof ServerLevel level) {
            LostItemTrades.traded(offer, level.getServer());
        }
    }

    // The lost item trades are never saved with the trader, even when it is saved while a player trades with it.
    @Inject(method = "addAdditionalSaveData", at = @At("HEAD"))
    private void secondchancetrader$hideLostItemOffers(ValueOutput output, CallbackInfo ci) {
        secondchancetrader$hiddenOffers = LostItemTrades.takeOffers(offers);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("RETURN"))
    private void secondchancetrader$restoreLostItemOffers(ValueOutput output, CallbackInfo ci) {
        LostItemTrades.restoreOffers(offers, secondchancetrader$hiddenOffers);
        secondchancetrader$hiddenOffers = null;
    }
}
