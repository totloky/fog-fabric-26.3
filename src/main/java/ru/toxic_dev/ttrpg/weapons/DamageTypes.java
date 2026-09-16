package ru.toxic_dev.ttrpg.weapons;

import com.mojang.serialization.Codec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;
import java.util.stream.Collectors;

public enum DamageTypes {
    CRUSHING,
    CUTTING,
    PRICKING;

    public static final Codec<DamageTypes> CODEC = Codec.STRING.xmap(
            DamageTypes::valueOf,
            Enum::name
    );

    /**
     * Codec for serializing/deserializing a list of damage types.
     */
    public static final Codec<List<DamageTypes>> LIST_CODEC = CODEC.listOf();


    public static final StreamCodec<FriendlyByteBuf, DamageTypes> STREAM_CODEC =
            StreamCodec.of(
                    (buf, type) -> buf.writeUtf(type.name()),
                    buf -> DamageTypes.valueOf(buf.readUtf())
            );

    public static final StreamCodec<FriendlyByteBuf, List<DamageTypes>> LIST_STREAM_CODEC =
            STREAM_CODEC.apply(ByteBufCodecs.list());
}