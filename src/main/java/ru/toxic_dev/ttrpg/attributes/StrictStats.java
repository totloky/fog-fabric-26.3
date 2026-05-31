package ru.toxic_dev.ttrpg.attributes;

public enum StrictStats implements Stats {
    PHYSIQUE("physique"),
    FLAIR("flair"),
    AGILITY("agility"),
    CONSTITUTION("constitution"),
    MIND("mind"),
    SPIRIT("spirit");

    private final String name;

    StrictStats(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }
}
