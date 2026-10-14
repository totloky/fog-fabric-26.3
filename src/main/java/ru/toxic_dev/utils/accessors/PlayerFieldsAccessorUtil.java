package ru.toxic_dev.utils.accessors;

import net.minecraft.world.entity.player.Player;
import ru.toxic_dev.ttrpg.abilities.Ability;
import ru.toxic_dev.ttrpg.attributes.AttributesContainer;

import java.util.ArrayList;

/**
 * Accessor utility for retrieving and setting FrsAttributesContainer on Player entities.
 * Uses interface-based mixin access through FrsAttributesAccessor.
 */
public class PlayerFieldsAccessorUtil {

    /**
     * Retrieves the FrsAttributesContainer from the specified player.
     *
     * @param player the Player to get attributes from
     * @return the FrsAttributesContainer associated with the player
     */
    public static AttributesContainer getAttributes(Player player) {
        return ((AttributesAccessor) player).frs$getAttributes();
    }

    /**
     * Sets the FrsAttributesContainer on the specified player.
     *
     * @param player the Player to set attributes on
     * @param attributes the FrsAttributesContainer to associate with the player
     */
    public static void setAttributes(Player player, AttributesContainer attributes) {
        ((AttributesAccessor) player).frs$setAttributes(attributes);
    }

    public static ArrayList<Ability> getAbilities(Player player) {
        return ((AttributesAccessor) player).frs$getAbilities();
    }

    public static void setAbilities(Player player, ArrayList<Ability> abilities) {
        ((AttributesAccessor) player).frs$setAbilities(abilities);
    }
}