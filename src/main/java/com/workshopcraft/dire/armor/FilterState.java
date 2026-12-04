package com.workshopcraft.dire.armor;

//? if >=1.20.5 {
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
//?}

// The filter inside a mask: which kind and how many seconds of gas it has already taken.
public record FilterState(String kind, int used) {
    //? if >=1.20.5 {
    public static final Codec<FilterState> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("kind").forGetter(FilterState::kind),
            Codec.INT.optionalFieldOf("used", 0).forGetter(FilterState::used)
    ).apply(i, FilterState::new));
    public static final StreamCodec<ByteBuf, FilterState> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, FilterState::kind,
            ByteBufCodecs.VAR_INT, FilterState::used,
            FilterState::new);
    //?}

    public FilterKind filterKind() {
        return FilterKind.byId(kind);
    }

    public int remaining() {
        FilterKind k = filterKind();
        return k == null ? 0 : Math.max(0, k.life() - used);
    }

    public boolean spent() {
        return remaining() <= 0;
    }
}
