package ru.toxic_dev.ttrpg;

import java.util.UUID;

public class FRSAttributesContainer {
    private int physique;
    private int flair;
    private int agility;
    private int constitution;
    private int mind;
    private int spirit;
    private UUID activeEncounter;


    public FRSAttributesContainer() {
        setDefaultValues();
    }

    private void setDefaultValues() {
        this.physique = 0;
        this.flair = 0;
        this.agility = 0;
        this.constitution = 0;
        this.mind = 0;
        this.spirit = 0;
        this.activeEncounter = null;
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

    public UUID getActiveEncounter() {
        return activeEncounter;
    }
    public void setActiveEncounter(UUID activeEncounter) {
        this.activeEncounter = activeEncounter;
    }
}
