package ru.toxic_dev.ttrpg.weapons;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

public enum WeaponsTraits {
    FREE_HAND,
    FINESSE,
    THROWN,
    MOMENTUM,
    BASTARD,
    REACH,
    BRUTAL,
    PARRYING,
    HEAVY,
    TWO_HANDED,
    TENSION,
    CONCEALABLE,
    RECOIL,
    RELOAD;

    public static final StreamCodec<FriendlyByteBuf, WeaponsTraits> STREAM_CODEC =
            StreamCodec.of(
                    (buf, trait) -> buf.writeUtf(trait.name()),
                    buf -> WeaponsTraits.valueOf(buf.readUtf())
            );

    public static final StreamCodec<FriendlyByteBuf, List<WeaponsTraits>> LIST_STREAM_CODEC =
            STREAM_CODEC.apply(ByteBufCodecs.list());
}


