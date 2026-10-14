package ru.toxic_dev.entity_helper;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import ru.toxic_dev.ttrpg.abilities.Ability;
import ru.toxic_dev.ttrpg.attributes.AttributesContainer;
import ru.toxic_dev.utils.accessors.PlayerFieldsAccessorUtil;

import java.util.ArrayList;

/**
 * Client-side utility for handling entity control and riding logic with cache support.
 * Provides methods to determine the effective entity for stat rolls and checks
 * when a GM (creative mode player) is riding another entity, using cached data.
 */
public class ClientControlUtil {

    /**
     * Returns the attributes container for the effective entity.
     * If the player is riding an entity and is in creative mode (GM),
     * returns the cached attributes of the ridden entity. Otherwise returns the player's attributes.
     *
     * @param player the player to check
     * @return the attributes container (cached ridden entity attributes if GM is riding, otherwise player's attributes)
     */
    public static AttributesContainer getEffectiveAttributes(Player player) {
        if (player.isCreative() && player.isPassenger()) {
            Entity vehicle = player.getVehicle();
            if (vehicle != null && vehicle.getUUID().equals(EntityAttributesCache.getEntityUuid())) {
                return EntityAttributesCache.getAttributesContainer();
            }
        }
        return PlayerFieldsAccessorUtil.getAttributes(player);
    }

    /**
     * Returns the abilities list for the effective entity.
     * If the player is riding an entity and is in creative mode (GM),
     * returns the cached abilities of the ridden entity. Otherwise returns the player's abilities.
     *
     * @param player the player to check
     * @return the abilities list (cached ridden entity abilities if GM is riding, otherwise player's abilities)
     */
    public static ArrayList<Ability> getEffectiveAbilities(Player player) {
        if (player.isCreative() && player.isPassenger()) {
            Entity vehicle = player.getVehicle();
            if (vehicle != null && vehicle.getUUID().equals(EntityAttributesCache.getEntityUuid())) {
                return new ArrayList<>(EntityAttributesCache.getAbilities());
            }
        }
        return PlayerFieldsAccessorUtil.getAbilities(player);
    }
}
