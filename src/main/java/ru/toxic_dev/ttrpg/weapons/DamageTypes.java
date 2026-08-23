package ru.toxic_dev.ttrpg.weapons;

import com.mojang.serialization.Codec;

import java.util.List;
import java.util.stream.Collectors;

public enum DamageTypes {
    CRUSHING,
    CUTTING,
    PRICKING;

    /**
     * Codec for serializing/deserializing a list of damage types.
     */
    public static final Codec<List<DamageTypes>> LIST_CODEC = Codec.STRING.listOf().xmap(
            strings -> strings.stream()
                    .map(DamageTypes::valueOf)
                    .collect(Collectors.toList()),
            types -> types.stream()
                    .map(Enum::name)
                    .collect(Collectors.toList())
    );

    public static final Codec<DamageTypes> CODEC = Codec.STRING.xmap(
            DamageTypes::valueOf,
            Enum::name
    );
}