package io.github.emberbocor.secondchancetrader.lost;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import io.github.emberbocor.secondchancetrader.SecondChanceTrader;
import io.github.emberbocor.secondchancetrader.config.ServerConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ShulkerBoxBlock;

/**
 * Marks the items a player drops on death with the player's UUID and records them when they are lost.
 * Everything here runs on the server thread.
 */
public final class DeathDrops {
    /**
     * The key of the owner's UUID in the saved data of a marked item entity.
     */
    public static final String OWNER_KEY = SecondChanceTrader.MODID + ":owner";

    @Nullable
    private static Player droppingPlayer;
    @Nullable
    private static UUID spillOwner;

    private DeathDrops() {
    }

    /**
     * Called when a player's inventory starts dropping everything, which vanilla only does on death.
     */
    public static void startDropping(Player player) {
        droppingPlayer = player;
    }

    public static void stopDropping() {
        droppingPlayer = null;
    }

    /**
     * Marks an item the player just dropped while the inventory drops everything on death.
     */
    public static void markDrop(Player player, @Nullable ItemEntity item) {
        if (item != null && player == droppingPlayer && player.isDeadOrDying() && !player.level().isClientSide) {
            ((DeathDropOwner) item).secondchancetrader$setOwner(player.getUUID());
        }
    }

    /**
     * Called when a destroyed container item (shulker box, bundle) starts spilling its contents.
     */
    public static void startSpill(ItemEntity container) {
        spillOwner = ((DeathDropOwner) container).secondchancetrader$getOwner();
    }

    public static void stopSpill() {
        spillOwner = null;
    }

    /**
     * @return the owner of the container that is spilling its contents right now, or null
     */
    @Nullable
    public static UUID spillOwner() {
        return spillOwner;
    }

    public static void despawned(ItemEntity item) {
        lost(item, LossCause.DESPAWN, item.getItem());
    }

    public static void destroyed(ItemEntity item, DamageSource source) {
        LossCause cause = LossCause.of(source);
        if (cause != null) {
            ItemStack stack = item.getItem().copy();
            // In 1.20.1 the contents spill before discard, but the original stack still has their NBT.
            if (stack.getItem() instanceof BundleItem) {
                stack.removeTagKey("Items");
            } else if (stack.getItem() instanceof BlockItem block && block.getBlock() instanceof ShulkerBoxBlock) {
                CompoundTag blockData = BlockItem.getBlockEntityData(stack);
                if (blockData != null && blockData.contains("Items", Tag.TAG_LIST)) {
                    blockData.remove("Items");
                    // The block entity id alone would keep the empty box from matching a vanilla empty box.
                    if (blockData.isEmpty() || (blockData.size() == 1
                            && "minecraft:shulker_box".equals(blockData.getString("id")))) {
                        stack.removeTagKey("BlockEntityTag");
                    }
                }
            }
            lost(item, cause, stack);
        }
    }

    public static void fellIntoVoid(ItemEntity item) {
        lost(item, LossCause.VOID, item.getItem());
    }

    private static void lost(ItemEntity item, LossCause cause, ItemStack stack) {
        if (!(item.level() instanceof ServerLevel level)) {
            return;
        }
        DeathDropOwner marked = (DeathDropOwner) item;
        UUID owner = marked.secondchancetrader$getOwner();
        if (owner == null) {
            return;
        }
        marked.secondchancetrader$setOwner(null);
        ServerConfig.Settings settings = ServerConfig.settings();
        if (!stack.isEmpty() && settings.lossCauses().contains(cause)) {
            LostItemData.get(level.getServer()).add(owner, stack, settings.maxStoredPerPlayer());
        }
    }
}
