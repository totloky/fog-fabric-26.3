package ru.toxic_dev.ttrpg;

public enum Stats {
    PHYSIQUE("physique"),
    FLAIR("flair"),
    AGILITY("agility"),
    CONSTITUTION("constitution"),
    MIND("mind"),
    SPIRIT("spirit"),
    HEALTH("health"),
    MAX_HEALTH("max_hp"),
    MANA("current_mana"),
    MAX_MANA("max_mana"),
    WEIGHT(null),
    MAX_WEIGHT("max_weight"),
    ACTIONS_PRIMARY("actions_primary"),
    ACTIONS_SECONDARY("actions_secondary");

    private final String dataBaseColumn;

    Stats(String dataBaseColumn) {
        this.dataBaseColumn = dataBaseColumn;
    }

    public String getDataBaseColumn() {
        return this.dataBaseColumn;
    }
}
