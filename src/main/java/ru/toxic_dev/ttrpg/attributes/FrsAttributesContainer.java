package ru.toxic_dev.ttrpg.attributes;

import java.util.UUID;

public class FrsAttributesContainer {
    private int physique;
    private int flair;
    private int agility;
    private int constitution;
    private int mind;
    private int spirit;

    private float health;
    private float maxHealth;
    private float mana;
    private float maxMana;
    private float weight;
    private float maxWeight;
    private float primaryActions;
    private float secondaryActions;

    private UUID encounter;
    private boolean isEncounterInProgress;

    public static FrsAttributesContainer.Builder builder() {
        return new FrsAttributesContainer.Builder();
    }

    protected FrsAttributesContainer(int physique, int flair, int agility, int constitution, int mind, int spirit,
                                     float health, float maxHealth, float weight, float maxWeight, float primaryActions, float secondaryActions,
                                     float mana, float maxMana,
                                     boolean isEncounterActive, UUID encounter)
    {
        this.physique = physique;
        this.flair = flair;
        this.agility = agility;
        this.constitution = constitution;
        this.mind = mind;
        this.spirit = spirit;

        this.health = health;
        this.maxHealth = maxHealth;
        this.weight = weight;
        this.maxWeight = maxWeight;
        this.primaryActions = primaryActions;
        this.secondaryActions = secondaryActions;
        this.mana = mana;
        this.maxMana = maxMana;

        this.encounter = encounter;
        this.isEncounterInProgress = isEncounterActive;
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
        this.encounter = null;
    }


    // Геттеры и сеттеры для сохраняемых статов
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

    public float getMana() {
        return mana;
    }
    public void setMana(int mana) {
        this.mana = mana;
    }

    public float getMaxMana() {
        return maxMana;
    }
    public void setMaxMana(int maxMana) {
        this.maxMana = maxMana;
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

    public float getPrimaryActions() {
        return primaryActions;
    }
    public void setPrimaryActions(int primaryActions) {
        this.primaryActions = primaryActions;
    }

    public float getSecondaryActions() {
        return secondaryActions;
    }
    public void setSecondaryActions(int secondaryActions) {
        this.secondaryActions = secondaryActions;
    }

    public UUID getEncounter() {
        return encounter;
    }
    public void setEncounter(UUID encounter) {
        this.encounter = encounter;
    }

    public boolean isEncounterInProgress() {
        return this.isEncounterInProgress;
    }
    public void setEncounterInProgress(boolean encounterInProgress) {
        this.isEncounterInProgress = encounterInProgress;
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

    public float getBoundedStatValue(BoundedStats stat) {
        return switch (stat) {
            case HEALTH -> this.health;
            case MAX_HEALTH -> this.maxHealth;
            case MANA -> this.mana;
            case MAX_MANA -> this.maxMana;
            case WEIGHT -> this.weight;
            case MAX_WEIGHT -> this.maxWeight;
            case ACTIONS_PRIMARY -> this.primaryActions;
            case ACTIONS_SECONDARY -> this.secondaryActions;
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
        private float mana;
        private float maxMana;
        private float weight;
        private float maxWeight;

        private float primaryActions;
        private float secondaryActions;
        private UUID encounter;
        private boolean isEncounterActive;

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

        public FrsAttributesContainer.Builder mana(float mana, float maxMana) {
            this.mana = mana;
            this.maxMana = maxMana;
            return this;
        }

        public FrsAttributesContainer.Builder weight(float weight, float maxWeight) {
            this.weight = weight;
            this.maxWeight = maxWeight;
            return this;
        }

        public FrsAttributesContainer.Builder actions(float primaryActions, float secondaryActions) {
            this.primaryActions = primaryActions;
            this.secondaryActions = secondaryActions;
            return this;
        }

        public FrsAttributesContainer.Builder encounter(boolean isEncounterActive, UUID encounter) {
            this.encounter = encounter;
            return this;
        }

        public FrsAttributesContainer build() {
            return new FrsAttributesContainer(
                    this.physique, this.flair, this.agility, this.constitution, this.mind, this.spirit,
                    this.health, this.maxHealth, this.weight, this.maxWeight, this.primaryActions, this.secondaryActions,
                    this.mana, this.maxMana,
                    this.isEncounterActive, this.encounter);
        }
    }
}
