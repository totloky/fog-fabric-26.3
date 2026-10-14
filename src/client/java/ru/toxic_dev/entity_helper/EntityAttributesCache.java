package ru.toxic_dev.entity_helper;

import ru.toxic_dev.ttrpg.abilities.Ability;
import ru.toxic_dev.ttrpg.attributes.AttributesContainer;

import java.util.List;
import java.util.UUID;

public class EntityAttributesCache {
    private static AttributesContainer attributesContainer;
    private static List<Ability> abilities;
    private static UUID entityUuid;

    public EntityAttributesCache(AttributesContainer attributesContainer, List<Ability> abilities, UUID entityUuid) {
        EntityAttributesCache.attributesContainer = attributesContainer;
        EntityAttributesCache.abilities = abilities;
        EntityAttributesCache.entityUuid = entityUuid;
    }

    public static AttributesContainer getAttributesContainer() {
        return attributesContainer;
    }

    public static List<Ability> getAbilities() {
        return abilities;
    }

    public static UUID getEntityUuid() {
        return entityUuid;
    }
}
