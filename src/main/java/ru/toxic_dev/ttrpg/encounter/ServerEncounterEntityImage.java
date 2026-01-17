package ru.toxic_dev.ttrpg.encounter;

import net.minecraft.entity.Entity;

public class ServerEncounterEntityImage extends EncounterEntityImage{
    public Entity entity;

    public ServerEncounterEntityImage(Entity entity) {
        super(entity);
        this.entity = entity;
    }
}
