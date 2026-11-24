package ru.toxic_dev.utils;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Server-side utility for handling entity control and riding logic.
 * Provides methods to determine the effective entity for chat messages and actions
 * when a GM (creative mode player) is riding another entity.
 */
public class ServerControlUtil {

    /**
     * Returns the effective display name for chat messages.
     * If the player is riding an entity and is in creative mode (GM),
     * returns the ridden entity's display name. Otherwise returns the player's display name.
     *
     * @param player the player to check
     * @return the display name (ridden entity name if GM is riding, otherwise player's name)
     */
    public static Component getEffectiveDisplayName(ServerPlayer player) {
        if (player.isCreative() && player.isPassenger()) {
            Entity vehicle = player.getVehicle();
            if (vehicle instanceof LivingEntity) {
                return vehicle.getDisplayName();
            }
        }
        return player.getDisplayName();
    }

    /**
     * Returns the effective entity for actions.
     * If the player is riding an entity and is in creative mode (GM),
     * returns the ridden entity. Otherwise returns the player.
     *
     * @param player the player to check
     * @return the effective entity (ridden entity if GM is riding, otherwise player)
     */
    public static Entity getEffectiveEntity(ServerPlayer player) {
        if (player.isCreative() && player.isPassenger()) {
            Entity vehicle = player.getVehicle();
            if (vehicle != null) {
                return vehicle;
            }
        }
        return player;
    }

    /**
     * Returns the effective player for an entity.
     * Inverse of {@link #getEffectiveEntity(ServerPlayer)}: if the entity has
     * a player passenger (e.g. a GM riding it), returns that player.
     * If the entity itself is a player, returns it. Otherwise returns null.
     *
     * @param entity the entity to check
     * @return the player riding the entity, the entity itself if it is a player, or null
     */
    public static ServerPlayer getEffectivePlayer(Entity entity) {
        if (entity instanceof ServerPlayer player) {
            return player;
        }
        for (Entity passenger : entity.getPassengers()) {
            if (passenger instanceof ServerPlayer player) {
                return player;
            }
        }
        return null;
    }
}
