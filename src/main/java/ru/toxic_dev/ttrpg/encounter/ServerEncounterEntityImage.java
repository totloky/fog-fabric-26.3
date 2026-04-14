package ru.toxic_dev.ttrpg.encounter;

import net.minecraft.world.entity.Entity;

/**
 * Server-side extension of EncounterEntityImage that holds a direct reference to the actual Entity.
 * Used on the server for accessing live entity data and performing operations on encounter participants.
 */
public class ServerEncounterEntityImage extends EncounterEntityImage {
    public Entity entity;

    /**
     * Creates a ServerEncounterEntityImage from a live Entity.
     * Stores both the captured image data and a direct reference to the entity.
     *
     * @param entity the Entity to capture data from and store as a reference
     */
    public ServerEncounterEntityImage(Entity entity) {
        super(entity);
        this.entity = entity;
    }
}