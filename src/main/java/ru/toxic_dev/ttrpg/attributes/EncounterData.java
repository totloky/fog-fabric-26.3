package ru.toxic_dev.ttrpg.attributes;

import java.util.UUID;

public class EncounterData {
    private int movementPoints;
    private int lastX;
    private int lastY;
    private int lastZ;

    private float actions;
    private UUID encounter;
    private boolean isEncounterInProgress;

    public EncounterData() {
        this.encounter = null;
        this.isEncounterInProgress = false;
        lastX = 0;
        lastY = 0;
        lastZ = 0;
        actions = 4.0f;
        movementPoints = 0;
    }

    public EncounterData(int movementPoints, int lastX, int lastY, int lastZ, float actions, UUID encounter, boolean isEncounterInProgress) {
        this.movementPoints = movementPoints;
        this.lastX = lastX;
        this.lastY = lastY;
        this.lastZ = lastZ;
        this.actions = actions;
        this.encounter = encounter;
        this.isEncounterInProgress = isEncounterInProgress;
    }

    public void fillEncounterDataOnStart(int lastX, int lastY, int lastZ, float actions) {
        this.isEncounterInProgress = true;
        this.setLastCoordinates(lastX, lastY, lastZ);
        this.setActions(actions);
    }

    public void fillEncounterDataOnStart(int lastX, int lastY, int lastZ) {
        this.isEncounterInProgress = true;
        this.setLastCoordinates(lastX, lastY, lastZ);
        this.setActions(4);
    }

    public void dropEncounterData() {
        this.encounter = null;
        this.isEncounterInProgress = false;
    }

    public void setLastCoordinates(int lastX, int lastY, int lastZ) {
        this.lastX = lastX;
        this.lastY = lastY;
        this.lastZ = lastZ;
    }

    public int getLastX() {
        return lastX;
    }

    public int getLastY() {
        return lastY;
    }

    public int getLastZ() {
        return lastZ;
    }

    public int getMovementPoints() {
        return movementPoints;
    }

    public void setMovementPoints(int movementPoints) {
        this.movementPoints = movementPoints;
    }

    public void addMovementPoints(int points) {
        this.movementPoints += points;
    }

    public void consumeMovementPoint() {
        this.movementPoints--;
    }

    public void setEncounter(UUID encounter) {
        this.encounter = encounter;
    }

    public UUID getEncounter() {
        return encounter;
    }

    public void setEncounterInProgress(boolean encounterInProgress) {
        isEncounterInProgress = encounterInProgress;
    }

    public boolean isEncounterInProgress() {
        return isEncounterInProgress;
    }

    public float getActions() {
        return actions;
    }

    public void setActions(float actions) {
        this.actions = actions;
    }
}
