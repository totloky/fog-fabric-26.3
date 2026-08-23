package ru.toxic_dev.ttrpg;

import com.mojang.serialization.Codec;

public enum ActionTypes {
    ATTACK,
    HEAL;

    public static final Codec<ActionTypes> CODEC = Codec.STRING.xmap(
            ActionTypes::valueOf,
            Enum::name
    );
}

