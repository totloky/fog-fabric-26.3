package ru.toxic_dev.utils.accessors;

import net.minecraft.world.entity.LivingEntity;
import ru.toxic_dev.ttrpg.abilities.Ability;
import ru.toxic_dev.ttrpg.attributes.AttributesContainer;

import java.util.ArrayList;

/**
 * Accessor utility for retrieving and setting FrsAttributesContainer on Player entities.
 * Uses interface-based mixin access through FrsAttributesAccessor.
 */
public class EntityFieldsAccessorUtil {

    /**
     * Retrieves the FrsAttributesContainer from the specified player.
     *
     * @param entity the Entity to get attributes from
     * @return the FrsAttributesContainer associated with the player
     */
    public static AttributesContainer getAttributes(LivingEntity entity) {
        return ((AttributesAccessor) entity).frs$getAttributes();
    }

    /**
     * Retrieves the FrsAttributesContainer from the specified player.
     *
     * @param entity the Entity to get attributes from
     * @return the FrsAttributesContainer associated with the player
     */
    public static ArrayList<Ability> getAbilities(LivingEntity entity) {
        return ((AttributesAccessor) entity).frs$getAbilities();
    }

    /**
     * Entry point for assigning stats to a living entity.
     * This allows setting the FrsAttributesContainer for any living entity.
     *
     * @param entity the living entity to assign stats to
     * @param attributes the attributes container to assign
     */
    public static void assignStatsToEntity(LivingEntity entity, AttributesContainer attributes) {
        if (entity instanceof AttributesAccessor accessor) {
            accessor.frs$setAttributes(attributes);
        }
    }

    /**
     * Entry point for assigning abilities to a living entity.
     * This allows setting the ability list for any living entity.
     *
     * @param entity the living entity to assign abilities to
     * @param abilities the list of abilities to assign
     */
    public static void assignAbilitiesToEntity(LivingEntity entity, ArrayList<Ability> abilities) {
        if (entity instanceof AttributesAccessor accessor) {
            accessor.frs$setAbilities(abilities);
        }
    }
}