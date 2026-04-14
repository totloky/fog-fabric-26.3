package ru.toxic_dev.ttrpg.attributes;

import net.minecraft.world.entity.player.Player;

/**
 * Accessor utility for retrieving and setting FrsAttributesContainer on Player entities.
 * Uses interface-based mixin access through FrsAttributesAccessor.
 */
public class PlayerFrsAttributesAccessor {

    /**
     * Retrieves the FrsAttributesContainer from the specified player.
     *
     * @param player the Player to get attributes from
     * @return the FrsAttributesContainer associated with the player
     */
    public static FrsAttributesContainer getAttributes(Player player) {
        return ((FrsAttributesAccessor) player).frs$getAttributes();
    }

    /**
     * Sets the FrsAttributesContainer on the specified player.
     *
     * @param player the Player to set attributes on
     * @param attributes the FrsAttributesContainer to associate with the player
     */
    public static void setAttributes(Player player, FrsAttributesContainer attributes) {
        ((FrsAttributesAccessor) player).frs$setAttributes(attributes);
    }
}