package ru.toxic_dev.ttrpg.attributes;

public enum BoundedStats implements Stats {
    HEALTH("health"),
    MAX_HEALTH("max_hp"),
    MANA("current_mana"),
    MAX_MANA("max_mana"),
    WEIGHT(null),
    MAX_WEIGHT("max_weight"),
    ACTIONS_PRIMARY("actions_primary"),
    ACTIONS_SECONDARY("actions_secondary");

    private final String name;

    BoundedStats(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }
}
