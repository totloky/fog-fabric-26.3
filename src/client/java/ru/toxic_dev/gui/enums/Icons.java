package ru.toxic_dev.gui.enums;

import com.mojang.serialization.Codec;

public enum Icons {
    BACK_ARROW(10, 18, 126, 111),
    CHECK(21, 24, 90, 148),
    CROSS(24, 24, 66, 145),
    FORWARD_ARROW(10, 18, 0, 145),
    JUNK(24,22, 138, 145),
    MAGIC_ASTRAL(14, 14, 427, 125),
    MAGIC_AIR(14, 14, 427, 111),
    MAGIC_BLOOD(14, 14, 427, 153),
    MAGIC_CHAOS(14, 14, 441, 125),
    MAGIC_DARKNESS(14, 14, 399, 139),
    MAGIC_DEATH(14, 14, 385, 125),
    MAGIC_EARTH(14, 14, 399, 111),
    MAGIC_FIRE(14, 14, 385, 111),
    MAGIC_ICE(14, 14, 399, 153),
    MAGIC_LIFE(14, 14, 399, 125),
    MAGIC_LIGHT(14, 14, 385, 139),
    MAGIC_LIGHTNING(14, 14, 385, 153),
    MAGIC_METAL(14, 14, 413, 153),
    MAGIC_NATURE(14, 14, 413, 125),
    MAGIC_WATER(14, 14, 413, 111),
    PLUS(24,24, 114, 145),
    REFRESH(24, 18, 0 ,145),
    ROLL(24, 24, 18 ,145),
    SORT(16, 16, 0, 193),
    START(24, 13, 2 ,169),
    STOP(24, 24, 42, 145);


    private final int height;
    private final int width;
    private final int u;
    private final int v;


    Icons(int height, int width, int u, int v) {
        this.height = height;
        this.width = width;
        this.u = u;
        this.v = v;
    }

    public int getHeight() {
        return this.height;
    }

    public int getWidth() {
        return this.width;
    }

    public int getU() {
        return u;
    }

    public int getV() {
        return v;
    }

    public static final Codec<Icons> CODEC = Codec.STRING.xmap(
            Icons::valueOf,
            Enum::name
    );
}
