package io.github.emberbocor.secondchancetrader.lost;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;

import io.github.emberbocor.secondchancetrader.SecondChanceTrader;
import net.minecraft.SharedConstants;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.SavedDataStorage;

/**
 * The lost items of every player, stored once per world (in the overworld's data folder), oldest first.
 */
public final class LostItemData extends SavedData {
    // Vanilla needs a data fix type for the file. Command storage holds free-form data and has no fixes,
    // so the file is read as written; the item stacks inside are fixed below with the vanilla item stack fixer.
    private static final SavedDataType<LostItemData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(SecondChanceTrader.MODID, SecondChanceTrader.MODID),
            LostItemData::new, new LostItemDataCodec(), DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
    private static final String PLAYERS_KEY = "players";
    private static final String OWNER_KEY = "owner";
    private static final String ITEMS_KEY = "items";
    private static final String ID_KEY = "id";
    private static final String ITEM_KEY = "item";

    private final Map<UUID, List<LostItem>> players = new HashMap<>();

    public static LostItemData get(MinecraftServer server) {
        SavedDataStorage storage = server.overworld().getDataStorage();
        LostItemData data = storage.get(TYPE);
        if (data == null) {
            data = readLegacy(server);
            storage.set(TYPE, data);
        }
        return data;
    }

    // Vanilla moves known saved data to the new layout and leaves the mod's file in the world's old data folder.
    private static LostItemData readLegacy(MinecraftServer server) {
        Path file = server.getWorldPath(LevelResource.DATA).resolve(SecondChanceTrader.MODID + ".dat");
        if (Files.exists(file)) {
            try {
                CompoundTag root = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
                CompoundTag tag = root.getCompound("data").orElseThrow();
                return load(tag, server.registryAccess().createSerializationContext(NbtOps.INSTANCE));
            } catch (IOException | RuntimeException e) {
                SecondChanceTrader.LOGGER.error("Could not read lost items in {}", file, e);
            }
        }
        return new LostItemData();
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

    private CompoundTag save(DynamicOps<Tag> ops) {
        CompoundTag tag = NbtUtils.addCurrentDataVersion(new CompoundTag());
        ListTag playerTags = new ListTag();
        for (Map.Entry<UUID, List<LostItem>> player : players.entrySet()) {
            ListTag itemTags = new ListTag();
            for (LostItem item : player.getValue()) {
                CompoundTag itemTag = new CompoundTag();
                itemTag.store(ID_KEY, UUIDUtil.CODEC, item.id());
                itemTag.store(ITEM_KEY, ItemStack.CODEC, ops, item.stack());
                itemTags.add(itemTag);
            }
            CompoundTag playerTag = new CompoundTag();
            playerTag.store(OWNER_KEY, UUIDUtil.CODEC, player.getKey());
            playerTag.put(ITEMS_KEY, itemTags);
            playerTags.add(playerTag);
        }
        tag.put(PLAYERS_KEY, playerTags);
        return tag;
    }

    private static LostItemData load(CompoundTag tag, DynamicOps<Tag> ops) {
        int currentVersion = SharedConstants.getCurrentVersion().dataVersion().version();
        int version = NbtUtils.getDataVersion(tag, currentVersion);
        LostItemData data = new LostItemData();
        for (Tag playerEntry : tag.getListOrEmpty(PLAYERS_KEY)) {
            if (!(playerEntry instanceof CompoundTag playerTag)) {
                continue;
            }
            UUID owner = playerTag.read(OWNER_KEY, UUIDUtil.CODEC).orElse(null);
            if (owner == null) {
                continue;
            }
            List<LostItem> items = new ArrayList<>();
            for (Tag itemEntry : playerTag.getListOrEmpty(ITEMS_KEY)) {
                if (!(itemEntry instanceof CompoundTag itemTag)) {
                    continue;
                }
                UUID id = itemTag.read(ID_KEY, UUIDUtil.CODEC).orElse(null);
                if (id == null || !(itemTag.get(ITEM_KEY) instanceof CompoundTag storedStack)) {
                    continue;
                }
                Tag stackTag = storedStack;
                if (version < currentVersion) {
                    stackTag = DataFixers.getDataFixer()
                            .update(References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, stackTag), version, currentVersion)
                            .getValue();
                }
                Optional<ItemStack> stack = ItemStack.CODEC.parse(ops, stackTag).result();
                if (stack.isPresent() && !stack.get().isEmpty()) {
                    items.add(new LostItem(id, stack.get()));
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

    // Read the legacy NBT shape before decoding individual stacks so a bad entry cannot invalidate the file.
    private static final class LostItemDataCodec implements Codec<LostItemData> {
        @Override
        public <T> DataResult<Pair<LostItemData, T>> decode(DynamicOps<T> ops, T input) {
            return CompoundTag.CODEC.decode(ops, input)
                    .map(pair -> pair.mapFirst(tag -> load(tag, nbtOps(ops))));
        }

        @Override
        public <T> DataResult<T> encode(LostItemData data, DynamicOps<T> ops, T prefix) {
            return CompoundTag.CODEC.encode(data.save(nbtOps(ops)), ops, prefix);
        }

        private static DynamicOps<Tag> nbtOps(DynamicOps<?> ops) {
            return ops instanceof RegistryOps<?> registryOps ? registryOps.withParent(NbtOps.INSTANCE) : NbtOps.INSTANCE;
        }
    }
}
