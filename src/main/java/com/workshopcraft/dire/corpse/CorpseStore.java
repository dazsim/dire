package com.workshopcraft.dire.corpse;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.workshopcraft.dire.Dire;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;
//? if >=1.21.5 {
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedDataType;
//?}

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

// player corpse contents live here, not on the entity, so nothing is lost if the entity is
public final class CorpseStore extends SavedData {
    public record Slot(int slot, CompoundTag item) {
        public static final Codec<Slot> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("slot").forGetter(Slot::slot),
                CompoundTag.CODEC.fieldOf("item").forGetter(Slot::item)
        ).apply(i, Slot::new));
    }

    public record Entry(UUID id, UUID owner, String ownerName, String dim, long pos, long created, int dataVersion, List<Slot> items) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                UUIDUtil.CODEC.fieldOf("id").forGetter(Entry::id),
                UUIDUtil.CODEC.fieldOf("owner").forGetter(Entry::owner),
                Codec.STRING.optionalFieldOf("owner_name", "").forGetter(Entry::ownerName),
                Codec.STRING.optionalFieldOf("dim", "minecraft:overworld").forGetter(Entry::dim),
                Codec.LONG.optionalFieldOf("pos", 0L).forGetter(Entry::pos),
                Codec.LONG.optionalFieldOf("created", 0L).forGetter(Entry::created),
                Codec.INT.optionalFieldOf("data_version", 0).forGetter(Entry::dataVersion),
                Slot.CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(Entry::items)
        ).apply(i, Entry::new));
    }

    public static final Codec<CorpseStore> CODEC = Entry.CODEC.listOf().optionalFieldOf("corpses", List.of()).codec()
            .xmap(CorpseStore::new, s -> new ArrayList<>(s.entries.values()));

    private final Map<UUID, Entry> entries = new LinkedHashMap<>();

    public CorpseStore() {
    }

    private CorpseStore(List<Entry> list) {
        for (Entry e : list) entries.put(e.id(), e);
    }

    public void put(Entry e) {
        entries.put(e.id(), e);
        setDirty();
    }

    public @Nullable Entry get(UUID id) {
        return entries.get(id);
    }

    public @Nullable Entry take(UUID id) {
        Entry e = entries.remove(id);
        if (e != null) setDirty();
        return e;
    }

    public List<Entry> all() {
        return new ArrayList<>(entries.values());
    }

    public static int dataVersion() {
        //? if >=26.1 {
        return SharedConstants.getCurrentVersion().dataVersion().version();
        //?} else {
        /*return SharedConstants.getCurrentVersion().getDataVersion().getVersion();
        *///?}
    }

    public static CompoundTag saveItem(ItemStack stack, HolderLookup.Provider registries) {
        //? if >=26.1 {
        Tag t = ItemStack.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), stack).getOrThrow();
        return (CompoundTag) t;
        //?} else if >=1.20.5 {
        /*return (CompoundTag) stack.save(registries);
        *///?} else {
        /*return stack.save(new CompoundTag());
        *///?}
    }

    // items saved by an older game version go through vanilla's item stack fixers first
    public static ItemStack loadItem(CompoundTag tag, int fromVersion, HolderLookup.Provider registries) {
        int now = dataVersion();
        CompoundTag t = tag;
        if (fromVersion > 0 && fromVersion < now) {
            try {
                Tag fixed = DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<Tag>(NbtOps.INSTANCE, tag), fromVersion, now).getValue();
                if (fixed instanceof CompoundTag c) t = c;
            } catch (Exception e) {
                Dire.LOG.warn("Could not upgrade a stored corpse item", e);
            }
        }
        //? if >=26.1 {
        return ItemStack.OPTIONAL_CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), t).resultOrPartial(Dire.LOG::warn).orElse(ItemStack.EMPTY);
        //?} else if >=1.20.5 {
        /*return ItemStack.parseOptional(registries, t);
        *///?} else {
        /*return ItemStack.of(t);
        *///?}
    }

    //? if >=1.21.5 {
    public static final SavedDataType<CorpseStore> TYPE = new SavedDataType<>(Dire.id("corpses"), CorpseStore::new, CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    public static CorpseStore get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }
    //?} else {
    /*private static final String NAME = Dire.MOD_ID + "_corpses";

    private static CorpseStore read(CompoundTag tag) {
        Tag t = tag.get("data");
        if (t == null) return new CorpseStore();
        return CODEC.parse(NbtOps.INSTANCE, t).resultOrPartial(Dire.LOG::error).orElseGet(CorpseStore::new);
    }

    private CompoundTag write(CompoundTag tag) {
        CODEC.encodeStart(NbtOps.INSTANCE, this).resultOrPartial(Dire.LOG::error).ifPresent(t -> tag.put("data", t));
        return tag;
    }
    *///?}

    //? if >=1.20.5 && <1.21.5 {
    /*@Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        return write(tag);
    }

    public static CorpseStore get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(CorpseStore::new, (tag, reg) -> read(tag), null), NAME);
    }
    *///?} else if <1.20.5 {
    /*@Override
    public CompoundTag save(CompoundTag tag) {
        return write(tag);
    }

    public static CorpseStore get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(CorpseStore::read, CorpseStore::new, NAME);
    }
    *///?}
}
