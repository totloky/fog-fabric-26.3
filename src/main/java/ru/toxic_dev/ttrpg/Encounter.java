package ru.toxic_dev.ttrpg;

import net.minecraft.entity.Entity;

import java.util.List;
import java.util.UUID;

public interface Encounter {
    void queueForward(Entity entity);
    void queueBackward(Entity entity);
    void startEncounter();
    void nextTurn();
    List<Entity> getEntities();
    UUID getEncounterUUID();
}
