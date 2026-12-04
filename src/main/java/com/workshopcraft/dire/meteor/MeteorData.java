package com.workshopcraft.dire.meteor;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.workshopcraft.dire.Dire;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
//? if >=1.21.5 {
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedDataType;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
*///?}
//? if >=1.20.5 && <1.21.5 {
/*import net.minecraft.core.HolderLookup;
*///?}

import java.util.ArrayList;
import java.util.List;

// planned showers and pending strikes, kept with the overworld
public final class MeteorData extends SavedData {
    public record Strike(long due, boolean command, int size, String dim, String target, long pos) {
        public static final Codec<Strike> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.LONG.fieldOf("due").forGetter(Strike::due),
                Codec.BOOL.optionalFieldOf("command", false).forGetter(Strike::command),
                Codec.INT.fieldOf("size").forGetter(Strike::size),
                Codec.STRING.optionalFieldOf("dim", "minecraft:overworld").forGetter(Strike::dim),
                Codec.STRING.optionalFieldOf("target", "").forGetter(Strike::target),
                Codec.LONG.optionalFieldOf("pos", Long.MIN_VALUE).forGetter(Strike::pos)
        ).apply(i, Strike::new));
    }

    public static final Codec<MeteorData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.LONG.optionalFieldOf("next_shower_day", -1L).forGetter(d -> d.nextShowerDay),
            Codec.INT.optionalFieldOf("shower_size", -1).forGetter(d -> d.showerSize),
            Codec.LONG.optionalFieldOf("shower_day", -1L).forGetter(d -> d.showerDay),
            Strike.CODEC.listOf().optionalFieldOf("strikes", List.of()).forGetter(d -> d.strikes)
    ).apply(i, MeteorData::new));

    public long nextShowerDay = -1;
    public int showerSize = -1;
    public long showerDay = -1;
    public final List<Strike> strikes = new ArrayList<>();

    public MeteorData() {
    }

    private MeteorData(long next, int size, long day, List<Strike> strikes) {
        this.nextShowerDay = next;
        this.showerSize = size;
        this.showerDay = day;
        this.strikes.addAll(strikes);
    }

    public void changed() {
        setDirty();
    }

    //? if >=1.21.5 {
    public static final SavedDataType<MeteorData> TYPE = new SavedDataType<>(Dire.id("meteors"), MeteorData::new, CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    public static MeteorData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(TYPE);
    }
    //?} else {
    /*private static final String NAME = Dire.MOD_ID + "_meteors";

    private static MeteorData load(CompoundTag tag) {
        Tag t = tag.get("data");
        if (t == null) return new MeteorData();
        return CODEC.parse(NbtOps.INSTANCE, t).result().orElseGet(MeteorData::new);
    }

    private CompoundTag write(CompoundTag tag) {
        CODEC.encodeStart(NbtOps.INSTANCE, this).result().ifPresent(t -> tag.put("data", t));
        return tag;
    }
    *///?}

    //? if >=1.20.5 && <1.21.5 {
    /*@Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        return write(tag);
    }

    public static MeteorData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(new SavedData.Factory<>(MeteorData::new, (tag, reg) -> load(tag), null), NAME);
    }
    *///?} else if <1.20.5 {
    /*@Override
    public CompoundTag save(CompoundTag tag) {
        return write(tag);
    }

    public static MeteorData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(MeteorData::load, MeteorData::new, NAME);
    }
    *///?}
}
