package ru.toxic_dev.ttrpg.abilities;

import com.mojang.serialization.Codec;

public enum AbilityShape {
    DIRECTED,
    AREA,
    NONE;


    public static final Codec<AbilityShape> CODEC = Codec.STRING.xmap(
            AbilityShape::valueOf,
            Enum::name
    );
}
