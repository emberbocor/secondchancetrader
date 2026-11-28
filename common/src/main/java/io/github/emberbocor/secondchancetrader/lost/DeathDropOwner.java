package io.github.emberbocor.secondchancetrader.lost;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

/**
 * Implemented on item entities: the player whose death dropped the item, or null for any other item.
 */
public interface DeathDropOwner {
    @Nullable
    UUID secondchancetrader$getOwner();

    void secondchancetrader$setOwner(@Nullable UUID owner);
}
