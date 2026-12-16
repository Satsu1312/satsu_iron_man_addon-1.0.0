package net.satsu.ironman.block.legacy;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.slf4j.Logger;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// The charger and the microscope used to keep their items in KubeJS server data, keyed by
// "x,y,z,dimension". This copies those items over once per world, and each block entity picks
// its item up the first time it ticks, so nothing stored before the update is lost.
public class LegacyHolderData extends SavedData {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String NAME = "satsu_iron_man_addon_legacy_holders";
    private static final String[] LEGACY_STORAGES = {"reactorStorage", "kirbonStorage"};

    private final Map<String, ItemStack> pending = new HashMap<>();
    private boolean imported;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        LegacyHolderData data = get(event.getServer());
        if (data.imported) {
            return;
        }
        data.importFrom(event.getServer());
        data.imported = true;
        data.setDirty();
    }

    public static Optional<ItemStack> claim(ServerLevel level, BlockPos pos) {
        LegacyHolderData data = get(level.getServer());
        if (data.pending.isEmpty()) {
            return Optional.empty();
        }
        ItemStack stack = data.pending.remove(key(level.dimension().location(), pos));
        if (stack == null) {
            return Optional.empty();
        }
        data.setDirty();
        return Optional.of(stack);
    }

    private void importFrom(MinecraftServer server) {
        File file = server.getWorldPath(LevelResource.ROOT).resolve("kubejs_persistent_data.nbt").toFile();
        if (!file.isFile()) {
            return;
        }

        CompoundTag root;
        try {
            root = NbtIo.readCompressed(file);
        } catch (IOException compressedFailure) {
            try {
                root = NbtIo.read(file);
            } catch (IOException e) {
                LOGGER.warn("Could not read old KubeJS data from {}", file, e);
                return;
            }
        }
        if (root == null) {
            return;
        }

        for (String storage : LEGACY_STORAGES) {
            CompoundTag entries = root.getCompound(storage);
            for (String posKey : entries.getAllKeys()) {
                parseKey(posKey).ifPresent(key -> parseStack(entries.getCompound(posKey))
                        .ifPresent(stack -> this.pending.put(key, stack)));
            }
        }
        LOGGER.info("Imported {} stored items from old KubeJS data", this.pending.size());
    }

    private static Optional<String> parseKey(String posKey) {
        String[] parts = posKey.split(",", 4);
        if (parts.length != 4) {
            return Optional.empty();
        }
        try {
            BlockPos pos = new BlockPos(Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim()), Integer.parseInt(parts[2].trim()));
            ResourceLocation dimension = ResourceLocation.tryParse(parts[3].trim());
            return dimension == null ? Optional.empty() : Optional.of(key(dimension, pos));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static Optional<ItemStack> parseStack(CompoundTag entry) {
        ResourceLocation id = ResourceLocation.tryParse(entry.getString("id"));
        if (id == null || !BuiltInRegistries.ITEM.containsKey(id)) {
            return Optional.empty();
        }
        int count = entry.get("count") instanceof NumericTag number ? Math.max(1, number.getAsInt()) : 1;
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(id), count);
        if (stack.is(Items.AIR)) {
            return Optional.empty();
        }
        if (entry.contains("nbt", Tag.TAG_COMPOUND)) {
            stack.setTag(entry.getCompound("nbt").copy());
        }
        return Optional.of(stack);
    }

    private static String key(ResourceLocation dimension, BlockPos pos) {
        return dimension + "|" + pos.asLong();
    }

    private static LegacyHolderData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(LegacyHolderData::load, LegacyHolderData::new, NAME);
    }

    private static LegacyHolderData load(CompoundTag tag) {
        LegacyHolderData data = new LegacyHolderData();
        data.imported = tag.getBoolean("imported");
        CompoundTag pending = tag.getCompound("pending");
        for (String key : pending.getAllKeys()) {
            ItemStack stack = ItemStack.of(pending.getCompound(key));
            if (!stack.isEmpty()) {
                data.pending.put(key, stack);
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("imported", this.imported);
        CompoundTag pending = new CompoundTag();
        this.pending.forEach((key, stack) -> pending.put(key, stack.save(new CompoundTag())));
        tag.put("pending", pending);
        return tag;
    }
}
