package ru.toxic_dev.ttrpg.attributes;

public enum BoundedStats implements Stats {
    HEALTH("health"),
    MAX_HEALTH("max_hp"),
    WEIGHT(null),
    MAX_WEIGHT("max_weight"),
    ACTIONS("actions");

    private final String name;

    BoundedStats(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }
}
