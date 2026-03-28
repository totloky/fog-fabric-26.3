package ru.toxic_dev.ttrpg.attributes;

import ru.toxic_dev.ttrpg.Stats;

import java.util.UUID;

public class FrsAttributesContainer {
    private int physique;
    private int flair;
    private int agility;
    private int constitution;
    private int mind;
    private int spirit;

    private int health;
    private int maxHealth;
    private int mana;
    private int maxMana;
    private int weight;
    private int maxWeight;
    private int primaryActions;
    private int secondaryActions;

    private UUID encounter;
    private boolean isEncounterInProgress;

    public static FrsAttributesContainer.Builder builder() {
        return new FrsAttributesContainer.Builder();
    }

    protected FrsAttributesContainer(int physique, int flair, int agility, int constitution, int mind, int spirit,
                                     int health, int maxHealth, int weight, int maxWeight, int primaryActions, int secondaryActions,
                                     int mana, int maxMana,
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

    public int getHealth() {
        return health;
    }
    public void setHealth(int health) {
        this.health = health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }
    public void setMaxHealth(int maxHealth) {
        this.maxHealth = maxHealth;
    }

    public int getMana() {
        return mana;
    }
    public void setMana(int mana) {
        this.mana = mana;
    }

    public int getMaxMana() {
        return maxMana;
    }
    public void setMaxMana(int maxMana) {
        this.maxMana = maxMana;
    }

    public int getWeight() {
        return weight;
    }
    public void setWeight(int weight) {
        this.weight = weight;
    }

    public int getMaxWeight() {
        return maxWeight;
    }
    public void setMaxWeight(int maxWeight) {
        this.maxWeight = maxWeight;
    }

    public int getPrimaryActions() {
        return primaryActions;
    }
    public void setPrimaryActions(int primaryActions) {
        this.primaryActions = primaryActions;
    }

    public int getSecondaryActions() {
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

    public int getStatValue(Stats stat) {
        return switch (stat) {
            case PHYSIQUE -> this.physique;
            case FLAIR -> this.flair;
            case AGILITY -> this.agility;
            case CONSTITUTION -> this.constitution;
            case MIND -> this.mind;
            case SPIRIT -> this.spirit;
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
        private int health;
        private int maxHealth;
        private int mana;
        private int maxMana;
        private int weight;
        private int maxWeight;
        private int primaryActions;
        private int secondaryActions;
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

        public FrsAttributesContainer.Builder health(int health, int maxHealth) {
            this.health = health;
            this.maxHealth = maxHealth;
            return this;
        }

        public FrsAttributesContainer.Builder mana(int mana, int maxMana) {
            this.mana = mana;
            this.maxMana = maxMana;
            return this;
        }

        public FrsAttributesContainer.Builder weight(int weight, int maxWeight) {
            this.weight = weight;
            this.maxWeight = maxWeight;
            return this;
        }

        public FrsAttributesContainer.Builder actions(int primaryActions, int secondaryActions) {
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
