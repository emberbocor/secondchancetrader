package io.github.emberbocor.secondchancetrader.trade;

import java.util.UUID;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

/**
 * A trade that sells one lost item back to its owner. It exists only while the owner trades with a wandering trader
 * and is never saved with the trader.
 */
public final class LostItemOffer extends MerchantOffer {
    // Uses, experience and price multiplier of a vanilla wandering trader trade, except that it can be used once.
    private static final int MAX_USES = 1;
    private static final int XP = 1;
    private static final float PRICE_MULTIPLIER = 0.05F;

    private final UUID owner;
    private final UUID id;

    LostItemOffer(UUID owner, UUID id, ItemCost cost, ItemStack result) {
        super(cost, result, MAX_USES, XP, PRICE_MULTIPLIER);
        this.owner = owner;
        this.id = id;
    }

    UUID owner() {
        return owner;
    }

    UUID id() {
        return id;
    }
}
