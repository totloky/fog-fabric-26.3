package ru.toxic_dev.ttrpg.encounter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public interface Encounter<T> {
    ArrayList<Object> encounterEntities = new ArrayList<>();

    void startEncounter();
    void nextTurn();
    List<T> getEncounterEntitiesImages();
    UUID getEncounterUUID();

    default void queueForward(T entity) {
        int entityIndex = encounterEntities.indexOf(entity);
        swapElements(entityIndex, entityIndex+1);
    }


    default void queueBackward(T entity) {
        int entityIndex = encounterEntities.indexOf(entity);
        swapElements(entityIndex, entityIndex-1);
    }

    default void swapElements(int index1, int index2) {
        if (index1 < 0 || index2 < 0 || index1 >= encounterEntities.size() || index2 >= encounterEntities.size()) {
            throw new IndexOutOfBoundsException();
        }

        Object temp = encounterEntities.get(index1);
        encounterEntities.set(index1, encounterEntities.get(index2));
        encounterEntities.set(index2, temp);
    }
}
