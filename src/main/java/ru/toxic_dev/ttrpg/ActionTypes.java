package ru.toxic_dev.ttrpg;

import com.mojang.serialization.Codec;

/**
 * Enum representing the type of action an ability or weapon performs.
 */
public enum ActionTypes {
    ATTACK,
    DEFENCE,
    HEAL;

    /**
     * Codec for serializing ActionTypes to/from strings.
     */
    public static final Codec<ActionTypes> CODEC = Codec.STRING.xmap(
            ActionTypes::valueOf,
            Enum::name
    );
}

