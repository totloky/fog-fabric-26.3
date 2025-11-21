package ru.toxic_dev.gui.enums;

public enum ButtonIcons {
    BACK_ARROW(10, 18, 126, 111),
    CHECK(21, 24, 90, 148),
    CROSS(24, 24, 66, 145),
    JUNK(24,22, 138, 145),
    PLUS(24,24, 114, 145),
    REFRESH(24, 18, 0 ,145),
    ROLL(24, 24, 18 ,145),
    START(24, 13, 2 ,169),
    STOP(24, 24, 42, 145);


    private final int height;
    private final int width;
    private final int u;
    private final int v;


    ButtonIcons(int height, int width, int u, int v) {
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
}
