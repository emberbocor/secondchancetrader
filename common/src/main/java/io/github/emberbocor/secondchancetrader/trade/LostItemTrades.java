package io.github.emberbocor.secondchancetrader.trade;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import io.github.emberbocor.secondchancetrader.SecondChanceTrader;
import io.github.emberbocor.secondchancetrader.config.ServerConfig;
import io.github.emberbocor.secondchancetrader.lost.LostItem;
import io.github.emberbocor.secondchancetrader.lost.LostItemData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/**
 * Adds the lost item trades of the trading player to a wandering trader, and makes sure only the owner can buy them,
 * each one once.
 */
public final class LostItemTrades {
    private LostItemTrades() {
    }

    /**
     * Called on the server when a wandering trader gets a new trading player: the trades of the previous player go,
     * the newest lost items of the new player are added after all other trades.
     */
    public static void changeTradingPlayer(MerchantOffers offers, @Nullable Player player) {
        removeOffers(offers);
        if (player instanceof ServerPlayer serverPlayer) {
            ServerConfig.Settings settings = ServerConfig.settings();
            LostItemData data = LostItemData.get(serverPlayer.level().getServer());
            for (LostItem item : data.newest(serverPlayer.getUUID(), settings.maxOffersPerTrader())) {
                ItemCost cost = new ItemCost(Items.EMERALD, Prices.price(item.stack(), settings.priceMultiplier(), settings.itemValues()));
                offers.add(new LostItemOffer(serverPlayer.getUUID(), item.id(), cost, item.stack().copy()));
            }
        }
    }

    public static void removeOffers(@Nullable MerchantOffers offers) {
        if (offers != null) {
            offers.removeIf(offer -> offer instanceof LostItemOffer);
        }
    }

    /**
     * Takes the lost item trades out of the trader's offers before the trader is saved.
     *
     * @return the trades taken out with their positions, for {@link #restoreOffers}, or null if there were none
     */
    @Nullable
    public static List<IndexedOffer> takeOffers(@Nullable MerchantOffers offers) {
        if (offers == null) {
            return null;
        }
        List<IndexedOffer> taken = null;
        for (int i = 0; i < offers.size(); i++) {
            if (offers.get(i) instanceof LostItemOffer offer) {
                if (taken == null) {
                    taken = new ArrayList<>();
                }
                taken.add(new IndexedOffer(i, offer));
            }
        }
        if (taken != null) {
            offers.removeIf(offer -> offer instanceof LostItemOffer);
        }
        return taken;
    }

    /**
     * Puts the trades taken out by {@link #takeOffers} back at their positions after the trader was saved.
     */
    public static void restoreOffers(@Nullable MerchantOffers offers, @Nullable List<IndexedOffer> taken) {
        if (offers == null || taken == null) {
            return;
        }
        for (IndexedOffer entry : taken) {
            offers.add(Math.min(entry.index(), offers.size()), entry.offer());
        }
    }

    /**
     * Whether the player may take the result of the active trade: a lost item trade only by its owner, while the owner
     * is the merchant's trading player and the item is still in the owner's records.
     */
    public static boolean mayTake(@Nullable MerchantOffer activeOffer, Merchant merchant, Player player) {
        if (!(activeOffer instanceof LostItemOffer offer)) {
            return true;
        }
        return player instanceof ServerPlayer serverPlayer
                && serverPlayer.getUUID().equals(offer.owner())
                && merchant.getTradingPlayer() == player
                && LostItemData.get(serverPlayer.level().getServer()).contains(offer.owner(), offer.id());
    }

    /**
     * Called when a lost item trade has been made: the item leaves the owner's records.
     */
    public static void traded(MerchantOffer trade, MinecraftServer server) {
        if (trade instanceof LostItemOffer offer && !LostItemData.get(server).remove(offer.owner(), offer.id())) {
            SecondChanceTrader.LOGGER.warn("Lost item {} of player {} was traded but is no longer recorded", offer.id(), offer.owner());
        }
    }

    public record IndexedOffer(int index, LostItemOffer offer) {
    }
}
