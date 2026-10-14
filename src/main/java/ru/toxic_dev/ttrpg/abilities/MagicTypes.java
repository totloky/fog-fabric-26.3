package ru.toxic_dev.ttrpg.abilities;

import com.mojang.serialization.Codec;

/**
 * Enum representing different magic types for mana systems.
 * Each type has its own mana pool and can be used for different abilities.
 */
public enum MagicTypes {
    MAGIC_FIRE,
    MAGIC_EARTH,
    MAGIC_WATER,
    MAGIC_AIR,
    MAGIC_DEATH,
    MAGIC_LIFE,
    MAGIC_NATURE,
    MAGIC_ASTRAL,
    MAGIC_CHAOS,
    MAGIC_LIGHT,
    MAGIC_DARKNESS,
    MAGIC_LIGHTNING,
    MAGIC_ICE,
    MAGIC_METAL,
    MAGIC_BLOOD;


    /**
     * Codec for serializing MagicTypes to/from strings.
     */
    public static final Codec<MagicTypes> CODEC = Codec.STRING.xmap(
            MagicTypes::valueOf,
            Enum::name
    );

    MagicTypes() {

    }
}
