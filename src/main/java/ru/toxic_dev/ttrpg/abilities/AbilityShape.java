package ru.toxic_dev.ttrpg.abilities;

import com.mojang.serialization.Codec;

/**
 * Enum representing the target shape of an ability.
 * Determines how the ability selects its targets (directed, area, or none).
 */
public enum AbilityShape {
    DIRECTED,
    AREA,
    NONE;


    /**
     * Codec for serializing AbilityShape to/from strings.
     */
    public static final Codec<AbilityShape> CODEC = Codec.STRING.xmap(
            AbilityShape::valueOf,
            Enum::name
    );
}
