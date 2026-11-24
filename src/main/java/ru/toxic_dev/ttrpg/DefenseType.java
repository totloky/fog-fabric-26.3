package ru.toxic_dev.ttrpg;

import com.mojang.serialization.Codec;

/**
 * Enum representing the type of defense roll required against an attack.
 * Determines what the target must roll to defend against an attack.
 */
public enum DefenseType {

    /**
     * Ability check roll
     */
    ABILITY_CHECK,

    /**
     * Standard defense roll
     */
    DEFENCE,

    /**
     * Without defense roll
     */
    NONE,

    /**
     * Saving throw roll
     */
    SAVING_THROW;



    /**
     * Codec for serializing DefenseType to/from strings.
     */
    public static final Codec<DefenseType> CODEC = Codec.STRING.xmap(
            DefenseType::valueOf,
            Enum::name
    );
}
