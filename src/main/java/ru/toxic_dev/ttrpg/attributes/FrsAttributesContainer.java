package ru.toxic_dev.ttrpg.attributes;

import ru.toxic_dev.ttrpg.abilities.ManaPoolContainer;

public class FrsAttributesContainer {
    private int physique;
    private int flair;
    private int agility;
    private int constitution;
    private int mind;
    private int spirit;

    private float health;
    private float maxHealth;
    private ManaPoolContainer mana;
    private float weight;
    private float maxWeight;
    private int blocksSpeed;
    private EncounterData encounterData;

    public static FrsAttributesContainer.Builder builder() {
        return new FrsAttributesContainer.Builder();
    }

    public FrsAttributesContainer(Builder builder) {
        this.physique = builder.physique;
        this.flair = builder.flair;
        this.agility = builder.agility;
        this.constitution = builder.constitution;
        this.mind = builder.mind;
        this.spirit = builder.spirit;

        this.health = builder.health;
        this.maxHealth = builder.maxHealth;
        this.weight = builder.weight;
        this.maxWeight = builder.maxWeight;
        this.mana = builder.mana;

        this.blocksSpeed = builder.blocksSpeed;

        this.encounterData = builder.encounterData;
    }

    public FrsAttributesContainer() {
        setDefaultValues();
    }

    private void setDefaultValues() {
        this.physique = 0;
        this.flair = 0;
        this.agility = 0;
        this.constitution = 0;
        this.mind = 0;
        this.spirit = 0;
        this.encounterData = null;
    }

    public int getPhysique() {
        return physique;
    }
    public void setPhysique(int value) {
        this.physique = value;
    }

    public int getFlair() {
        return flair;
    }
    public void setFlair(int value) { this.flair = value; }

    public int getAgility() {
        return agility;
    }
    public void setAgility(int value) {
        this.agility = value;
    }

    public int getConstitution() {
        return constitution;
    }
    public void setConstitution(int value) {
        this.constitution = value;
    }

    public int getMind() {
        return mind;
    }
    public void setMind(int value) {
        this.mind = value;
    }

    public int getSpirit() {
        return spirit;
    }
    public void setSpirit(int value) {
        this.spirit = value;
    }

    public float getHealth() {
        return health;
    }
    public void setHealth(int health) {
        this.health = health;
    }

    public float getMaxHealth() {
        return maxHealth;
    }
    public void setMaxHealth(int maxHealth) {
        this.maxHealth = maxHealth;
    }

    public ManaPoolContainer getMana() {
        return mana;
    }

    public void setMana(ManaPoolContainer mana) {
        this.mana = mana;
    }

    public float getWeight() {
        return weight;
    }
    public void setWeight(int weight) {
        this.weight = weight;
    }

    public float getMaxWeight() {
        return maxWeight;
    }
    public void setMaxWeight(int maxWeight) {
        this.maxWeight = maxWeight;
    }

    public ManaPoolContainer getManaContainer() {
        return mana;
    }
    public void setManaContainer(ManaPoolContainer mana) {
        this.mana = mana;
    }

    public int getBlocksSpeed() {
        return blocksSpeed;
    }
    public void setBlocksSpeed(int blocksSpeed) {
        this.blocksSpeed = blocksSpeed;
    }

    public EncounterData getEncounterData() {
        return encounterData;
    }
    public void setEncounterData(EncounterData encounterData) {
        this.encounterData = encounterData;
    }

    public void setStrictStatValue(StrictStats stat, int value) {
        switch (stat) {
            case PHYSIQUE -> this.physique = value;
            case FLAIR -> this.flair = value;
            case AGILITY -> this.agility = value;
            case CONSTITUTION -> this.constitution = value;
            case MIND -> this.mind = value;
            case SPIRIT -> this.spirit = value;
        }
    }

    public int getStrictStatValue(StrictStats stat) {
        return switch (stat) {
            case PHYSIQUE -> this.physique;
            case FLAIR -> this.flair;
            case AGILITY -> this.agility;
            case CONSTITUTION -> this.constitution;
            case MIND -> this.mind;
            case SPIRIT -> this.spirit;
        };
    }

    public void setBoundedStatValue(BoundedStats stat, float value) {
        switch (stat) {
            case HEALTH -> this.health = value;
            case MAX_HEALTH -> this.maxHealth = value;
            case WEIGHT -> this.weight = value;
            case MAX_WEIGHT -> this.maxWeight = value;
            case ACTIONS -> this.encounterData.setActions(value);
        }
    }

    public float getBoundedStatValue(BoundedStats stat) {
        return switch (stat) {
            case HEALTH -> this.health;
            case MAX_HEALTH -> this.maxHealth;
            case WEIGHT -> this.weight;
            case MAX_WEIGHT -> this.maxWeight;
            case ACTIONS -> this.encounterData.getActions();
        };
    }

    public static class Builder {
        private int physique;
        private int flair;
        private int agility;
        private int constitution;
        private int mind;
        private int spirit;
        private float health;

        private float maxHealth;
        private ManaPoolContainer mana;
        private float weight;
        private float maxWeight;

        private EncounterData encounterData;
        private int blocksSpeed;

        public Builder() {

        }

        public FrsAttributesContainer.Builder stats(int physique, int flair, int agility, int constitution, int mind, int spirit) {
            this.physique = physique;
            this.flair = flair;
            this.agility = agility;
            this.constitution = constitution;
            this.mind = mind;
            this.spirit = spirit;
            return this;
        }

        public FrsAttributesContainer.Builder health(float health, float maxHealth) {
            this.health = health;
            this.maxHealth = maxHealth;
            return this;
        }

        public FrsAttributesContainer.Builder weight(float weight, float maxWeight) {
            this.weight = weight;
            this.maxWeight = maxWeight;
            return this;
        }

        public FrsAttributesContainer.Builder mana(ManaPoolContainer mana) {
            this.mana = mana;
            return this;
        }

        public FrsAttributesContainer.Builder movement(int blocksPerActionPoint) {
            this.blocksSpeed = blocksPerActionPoint;
            return this;
        }

        public FrsAttributesContainer.Builder encounterData(EncounterData encounterData) {
            this.encounterData = encounterData;
            return this;
        }

        public FrsAttributesContainer build() {
            return new FrsAttributesContainer(this);
        }
    }
}
