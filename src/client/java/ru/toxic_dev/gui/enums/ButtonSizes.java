package ru.toxic_dev.gui.enums;

public enum ButtonSizes {
    TINY(32,32, 0, 15),
    SMALL(32, 64, 33, 15),
    MEDIUM(32, 152, 98 ,15),
    LARGE(32, 236, 251 ,15);

    private final int height;
    private final int width;
    private final int u;
    private final int v;


    ButtonSizes(int height, int width, int u, int v) {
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
