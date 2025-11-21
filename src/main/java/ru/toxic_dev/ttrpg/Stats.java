package ru.toxic_dev.ttrpg;

public enum Stats {
    PHYSIQUE("physique"),
    FLAIR("flair"),
    AGILITY("agility"),
    CONSTITUTION("constitution"),
    MIND("mind"),
    SPIRIT("spirit");

    private final String dataBaseColumn;

    Stats(String dataBaseColumn) {
        this.dataBaseColumn = dataBaseColumn;
    }

    public String getDataBaseColumn() {
        return this.dataBaseColumn;
    }
}
