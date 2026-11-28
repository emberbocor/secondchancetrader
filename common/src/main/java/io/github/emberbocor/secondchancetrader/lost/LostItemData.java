package io.github.emberbocor.secondchancetrader.lost;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.mojang.serialization.Dynamic;

import io.github.emberbocor.secondchancetrader.SecondChanceTrader;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The lost items of every player, stored once per world (in the overworld's data folder), oldest first.
 */
public final class LostItemData extends SavedData {
    // Vanilla needs a data fix type for the file. Command storage holds free-form data and has no fixes,
    // so the file is read as written; the item stacks inside are fixed below with the vanilla item stack fixer.
    private static final SavedData.Factory<LostItemData> FACTORY =
            new SavedData.Factory<>(LostItemData::new, LostItemData::load, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
    private static final String PLAYERS_KEY = "players";
    private static final String OWNER_KEY = "owner";
    private static final String ITEMS_KEY = "items";
    private static final String ID_KEY = "id";
    private static final String ITEM_KEY = "item";

    private final Map<UUID, List<LostItem>> players = new HashMap<>();

    public static LostItemData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, SecondChanceTrader.MODID);
    }

    /**
     * Records a lost stack; the oldest records of the owner beyond the limit are forgotten.
     */
    void add(UUID owner, ItemStack stack, int limit) {
        List<LostItem> items = players.computeIfAbsent(owner, key -> new ArrayList<>());
        items.add(new LostItem(UUID.randomUUID(), stack.copy()));
        while (items.size() > limit) {
            items.remove(0);
        }
        setDirty();
    }

    /**
     * @return up to {@code count} lost items of the owner, newest first
     */
    public List<LostItem> newest(UUID owner, int count) {
        List<LostItem> items = players.getOrDefault(owner, List.of());
        List<LostItem> newest = new ArrayList<>();
        for (int i = items.size() - 1; i >= 0 && newest.size() < count; i--) {
            newest.add(items.get(i));
        }
        return newest;
    }

    public boolean contains(UUID owner, UUID id) {
        for (LostItem item : players.getOrDefault(owner, List.of())) {
            if (item.id().equals(id)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return whether the record existed
     */
    public boolean remove(UUID owner, UUID id) {
        List<LostItem> items = players.get(owner);
        if (items == null || !items.removeIf(item -> item.id().equals(id))) {
            return false;
        }
        if (items.isEmpty()) {
            players.remove(owner);
        }
        setDirty();
        return true;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        NbtUtils.addCurrentDataVersion(tag);
        ListTag playerTags = new ListTag();
        for (Map.Entry<UUID, List<LostItem>> player : players.entrySet()) {
            ListTag itemTags = new ListTag();
            for (LostItem item : player.getValue()) {
                CompoundTag itemTag = new CompoundTag();
                itemTag.putUUID(ID_KEY, item.id());
                itemTag.put(ITEM_KEY, item.stack().save(registries));
                itemTags.add(itemTag);
            }
            CompoundTag playerTag = new CompoundTag();
            playerTag.putUUID(OWNER_KEY, player.getKey());
            playerTag.put(ITEMS_KEY, itemTags);
            playerTags.add(playerTag);
        }
        tag.put(PLAYERS_KEY, playerTags);
        return tag;
    }

    private static LostItemData load(CompoundTag tag, HolderLookup.Provider registries) {
        int currentVersion = SharedConstants.getCurrentVersion().getDataVersion().getVersion();
        int version = NbtUtils.getDataVersion(tag, currentVersion);
        LostItemData data = new LostItemData();
        for (Tag playerEntry : tag.getList(PLAYERS_KEY, Tag.TAG_COMPOUND)) {
            CompoundTag playerTag = (CompoundTag) playerEntry;
            if (!playerTag.hasUUID(OWNER_KEY)) {
                continue;
            }
            UUID owner = playerTag.getUUID(OWNER_KEY);
            List<LostItem> items = new ArrayList<>();
            for (Tag itemEntry : playerTag.getList(ITEMS_KEY, Tag.TAG_COMPOUND)) {
                CompoundTag itemTag = (CompoundTag) itemEntry;
                if (!itemTag.hasUUID(ID_KEY) || !itemTag.contains(ITEM_KEY, Tag.TAG_COMPOUND)) {
                    continue;
                }
                Tag stackTag = itemTag.get(ITEM_KEY);
                if (version < currentVersion) {
                    stackTag = DataFixers.getDataFixer()
                            .update(References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, stackTag), version, currentVersion)
                            .getValue();
                }
                Optional<ItemStack> stack = ItemStack.parse(registries, stackTag);
                if (stack.isPresent() && !stack.get().isEmpty()) {
                    items.add(new LostItem(itemTag.getUUID(ID_KEY), stack.get()));
                } else {
                    SecondChanceTrader.LOGGER.warn("Could not read a lost item of player {}, it is skipped: {}", owner, stackTag);
                }
            }
            if (!items.isEmpty()) {
                data.players.put(owner, items);
            }
        }
        return data;
    }
}
