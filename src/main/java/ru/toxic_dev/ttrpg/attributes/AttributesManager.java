package ru.toxic_dev.ttrpg.attributes;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import ru.toxic_dev.network.common.PacketsS2C;
import ru.toxic_dev.utils.accessors.EntityFieldsAccessorUtil;
import ru.toxic_dev.utils.accessors.PlayerFieldsAccessorUtil;

import java.util.UUID;

/**
 * Manager class for handling player FRS attributes and encounter-related operations.
 * Provides methods for managing action points, movement tracking, and encounter participation.
 */
public class AttributesManager {
    /**
     * Places a player in an encounter by setting their encounter UUID.
     *
     * @param player the player to place in the encounter
     * @param encounterUuid the UUID of the encounter
     * @return true if the player was successfully placed, false if already in an encounter
     */
    public static boolean placePlayerInEncounter(Player player, UUID encounterUuid) {
        EncounterData data = PlayerFieldsAccessorUtil.getAttributes(player).getEncounterData();
        if (data.getEncounter() == null) {
            data.setEncounter(encounterUuid);
            return true;
        }
        return false;
    }

    /**
     * Places a living entity in an encounter by setting their encounter UUID.
     *
     * @param entity the living entity to place in the encounter
     * @param encounterUuid the UUID of the encounter
     * @return true if the entity was successfully placed, false if already in an encounter
     */
    public static boolean placePlayerInEncounter(LivingEntity entity, UUID encounterUuid) {
        EncounterData data = EntityFieldsAccessorUtil.getAttributes(entity).getEncounterData();
        if (data.getEncounter() == null) {
            data.setEncounter(encounterUuid);
            return true;
        }
        return false;
    }

    /**
     * Removes a player from an encounter and clears their encounter data.
     * Sends a packet to the client to notify them of the encounter end.
     *
     * @param player the player to remove from the encounter
     * @param encounterUuid the UUID of the encounter
     * @return true if the player was successfully removed, false otherwise
     */
    public static boolean removePlayerFromEncounter(Player player, UUID encounterUuid) {
        EncounterData data = PlayerFieldsAccessorUtil.getAttributes(player).getEncounterData();
        if (data.getEncounter() != null) {
            data.dropEncounterData();
            if (!player.level().isClientSide()) PacketsS2C.sendEncounterEnd((ServerPlayer) player, encounterUuid);
            return true;
        } else if (data.isEncounterInProgress()) {
            data.setEncounterInProgress(false);
            if (!player.level().isClientSide()) PacketsS2C.sendEncounterEnd((ServerPlayer) player, encounterUuid);
            return true;
        }
        return false;
    }

    /**
     * Removes a living entity from an encounter and clears their encounter data.
     * Sends a packet to the client to notify them of the encounter end if the entity is a player.
     *
     * @param entity the living entity to remove from the encounter
     * @param encounterUuid the UUID of the encounter
     * @return true if the entity was successfully removed, false otherwise
     */
    public static boolean removePlayerFromEncounter(LivingEntity entity, UUID encounterUuid) {
        EncounterData data = EntityFieldsAccessorUtil.getAttributes(entity).getEncounterData();
        if (data.getEncounter() != null) {
            data.dropEncounterData();
            if (!entity.level().isClientSide() && entity instanceof ServerPlayer serverPlayer) {
                PacketsS2C.sendEncounterEnd(serverPlayer, encounterUuid);
            }
            return true;
        } else if (data.isEncounterInProgress()) {
            data.setEncounterInProgress(false);
            if (!entity.level().isClientSide() && entity instanceof ServerPlayer serverPlayer) {
                PacketsS2C.sendEncounterEnd(serverPlayer, encounterUuid);
            }
            return true;
        }
        return false;
    }

    /**
     * Starts the encounter for a player, initializing their encounter data.
     * Sets the player's current position as the starting position and resets movement tracking.
     *
     * @param player the player to start the encounter for
     * @param encounterUuid the UUID of the encounter
     * @return true if the encounter was started successfully, false otherwise
     */
    public static boolean startPlayerEncounter(Player player, UUID encounterUuid) {
        AttributesContainer container = PlayerFieldsAccessorUtil.getAttributes(player);
        if (container.getEncounterData().getEncounter() != null && !container.getEncounterData().isEncounterInProgress()) {
            container.getEncounterData().fillEncounterDataOnStart(player.getBlockX(), player.getBlockY(), player.getBlockZ());
            burnMovementPoints(player);
            if (!player.level().isClientSide()) PacketsS2C.sendEncounterStart((ServerPlayer) player, encounterUuid);
            return true;
        }
        return false;
    }

    /**
     * Starts the encounter for a living entity, initializing their encounter data.
     * Sets the entity's current position as the starting position and resets movement tracking.
     *
     * @param entity the living entity to start the encounter for
     * @param encounterUuid the UUID of the encounter
     * @return true if the encounter was started successfully, false otherwise
     */
    public static boolean startPlayerEncounter(LivingEntity entity, UUID encounterUuid) {
        AttributesContainer container = EntityFieldsAccessorUtil.getAttributes(entity);
        if (container.getEncounterData().getEncounter() != null && !container.getEncounterData().isEncounterInProgress()) {
            container.getEncounterData().fillEncounterDataOnStart(entity.getBlockX(), entity.getBlockY(), entity.getBlockZ());
            burnMovementPoints(entity);
            if (!entity.level().isClientSide() && entity instanceof ServerPlayer serverPlayer) {
                PacketsS2C.sendEncounterStart(serverPlayer, encounterUuid);
            }
            return true;
        }
        return false;
    }

    /**
     * Restores action points for a player to the specified value.
     * Sends a packet to the client to synchronize the updated stat.
     *
     * @param player the player to restore action points for
     * @param points the number of action points to restore
     */
    public static void restoreActionPoints(Player player, float points) {
        AttributesContainer container = PlayerFieldsAccessorUtil.getAttributes(player);
        container.getEncounterData().setActions(points);
        if (!player.level().isClientSide()) PacketsS2C.sendActions((ServerPlayer) player, points);
    }

    /**
     * Restores action points for a living entity to the specified value.
     * Sends a packet to the client to synchronize the updated stat if the entity is a player.
     *
     * @param entity the living entity to restore action points for
     * @param points the number of action points to restore
     */
    public static void restoreActionPoints(LivingEntity entity, float points) {
        AttributesContainer container = EntityFieldsAccessorUtil.getAttributes(entity);
        container.getEncounterData().setActions(points);
        if (!entity.level().isClientSide() && entity instanceof ServerPlayer serverPlayer) {
            PacketsS2C.sendActions(serverPlayer, points);
        }
    }

    /**
     * Restores action points for a player to the default value of 4.
     *
     * @param player the player to restore action points for
     */
    public static void restoreActionPoints(Player player) {
        restoreActionPoints(player, 4);
    }

    /**
     * Restores action points for a living entity to the default value of 4.
     *
     * @param entity the living entity to restore action points for
     */
    public static void restoreActionPoints(LivingEntity entity) {
        restoreActionPoints(entity, 4);
    }

    /**
     * Restores a single action point for a player.
     *
     * @param player the player to restore an action point for
     */
    public static void restoreActionPoint(Player player) {
        restoreActionPoints(player, 1);
    }

    /**
     * Restores a single action point for a living entity.
     *
     * @param entity the living entity to restore an action point for
     */
    public static void restoreActionPoint(LivingEntity entity) {
        restoreActionPoints(entity, 1);
    }

    /**
     * Called when a player's turn ends in an encounter.
     *
     * @param player the player whose turn is ending
     */
    public static void onEncounterTurnEnd(Player player) {
        //burnMovementPoints(player);
    }

    /**
     * Called when a living entity's turn ends in an encounter.
     *
     * @param entity the living entity whose turn is ending
     */
    public static void onEncounterTurnEnd(LivingEntity entity) {
        //burnMovementPoints(entity);
    }

    /**
     * Called when a player's turn starts in an encounter.
     * Burns any remaining movement points and restores action points to the default value.
     *
     * @param player the player whose turn is starting
     */
    public static void onEncounterTurnStart(Player player) {
        burnMovementPoints(player);
        restoreActionPoints(player);
        AttributesContainer container = PlayerFieldsAccessorUtil.getAttributes(player);
        if (!player.level().isClientSide()) PacketsS2C.sendBoundedStat(container, (ServerPlayer) player, BoundedStats.ACTIONS);
    }

    /**
     * Called when a living entity's turn starts in an encounter.
     * Burns any remaining movement points and restores action points to the default value.
     *
     * @param entity the living entity whose turn is starting
     */
    public static void onEncounterTurnStart(LivingEntity entity) {
        burnMovementPoints(entity);
        restoreActionPoints(entity);
        AttributesContainer container = EntityFieldsAccessorUtil.getAttributes(entity);
        if (!entity.level().isClientSide() && entity instanceof ServerPlayer serverPlayer) {
            PacketsS2C.sendBoundedStat(container, serverPlayer, BoundedStats.ACTIONS);
        }
    }

    /**
     * Consumes the specified number of action points from a player.
     * Only succeeds if the player has enough action points available.
     * Sends a packet to the client to synchronize the updated stat.
     *
     * @param player the player to consume action points from
     * @param count the number of action points to consume
     * @return true if the action points were successfully consumed, false if insufficient points
     */
    private static boolean consumeActionPoint(Player player, float count) {
        AttributesContainer container = PlayerFieldsAccessorUtil.getAttributes(player);
        float actionPoints = container.getEncounterData().getActions();
        if (actionPoints >= count) {
            container.getEncounterData().setActions(actionPoints - count);
            if (!player.level().isClientSide()) PacketsS2C.sendActions((ServerPlayer) player, actionPoints - count);
            return true;
        }
        return false;
    }

    /**
     * Consumes the specified number of action points from a living entity.
     * Only succeeds if the entity has enough action points available.
     * Sends a packet to the client to synchronize the updated stat if the entity is a player or under player control.
     *
     * @param entity the living entity to consume action points from
     * @param count the number of action points to consume
     * @return true if the action points were successfully consumed, false if insufficient points
     */
    public static boolean consumeActionPoint(LivingEntity entity, float count) {
        if (entity instanceof Player player) {
            return consumeActionPoint(player, count);
        }
        AttributesContainer container = EntityFieldsAccessorUtil.getAttributes(entity);
        float actionPoints = container.getEncounterData().getActions();
        if (actionPoints >= count) {
            container.getEncounterData().setActions(actionPoints - count);
            return true;
        }
        return false;
        //TODO SYNC WITH EFFECTIVE PLAYER
    }

    /*public static boolean consumeMana(Player player, float count) {
        FrsAttributesContainer container = PlayerFrsFieldsAccessor.getAttributes(player);
        float mana = container.getMana();
        if (mana >= count) {
            container.setSecondaryActions(mana - count);
            if (!player.level().isClientSide()) PacketsS2C.sendBoundedStat(container, (ServerPlayer) player, BoundedStats.ACTIONS_SECONDARY);
            return true;
        }
        return false;
    }*/

    /**
     * Updates a strict stat (physique, flair, agility, constitution, mind, spirit) for a player.
     * Sends a packet to the client to synchronize the updated stat.
     *
     * @param player the player to update the stat for
     * @param stat the strict stat to update
     * @param value the new value for the stat
     */
    public static void updateStrictStat(Player player, StrictStats stat, int value) {
        AttributesContainer container = PlayerFieldsAccessorUtil.getAttributes(player);
        container.setStrictStatValue(stat, value);
        if (!player.level().isClientSide()) PacketsS2C.sendStrictStat(container, (ServerPlayer) player, stat);
    }

    /**
     * Updates a strict stat (physique, flair, agility, constitution, mind, spirit) for a living entity.
     * Sends a packet to the client to synchronize the updated stat if the entity is a player.
     *
     * @param entity the living entity to update the stat for
     * @param stat the strict stat to update
     * @param value the new value for the stat
     */
    public static void updateStrictStat(LivingEntity entity, StrictStats stat, int value) {
        AttributesContainer container = EntityFieldsAccessorUtil.getAttributes(entity);
        container.setStrictStatValue(stat, value);
        if (!entity.level().isClientSide() && entity instanceof ServerPlayer serverPlayer) {
            PacketsS2C.sendStrictStat(container, serverPlayer, stat);
        }
    }

    /**
     * Updates a bounded stat (health, max health, weight, max weight, actions) for a player.
     * Sends a packet to the client to synchronize the updated stat.
     *
     * @param player the player to update the stat for
     * @param stat the bounded stat to update
     * @param value the new value for the stat
     */
    public static void updateBoundedStat(Player player, BoundedStats stat, float value) {
        AttributesContainer container = PlayerFieldsAccessorUtil.getAttributes(player);
        container.setBoundedStatValue(stat, value);
        if (!player.level().isClientSide()) PacketsS2C.sendBoundedStat(container, (ServerPlayer) player, stat);
    }

    /**
     * Updates a bounded stat (health, max health, weight, max weight, actions) for a living entity.
     * Sends a packet to the client to synchronize the updated stat if the entity is a player.
     *
     * @param entity the living entity to update the stat for
     * @param stat the bounded stat to update
     * @param value the new value for the stat
     */
    public static void updateBoundedStat(LivingEntity entity, BoundedStats stat, float value) {
        AttributesContainer container = EntityFieldsAccessorUtil.getAttributes(entity);
        container.setBoundedStatValue(stat, value);
        if (!entity.level().isClientSide() && entity instanceof ServerPlayer serverPlayer) {
            PacketsS2C.sendBoundedStat(container, serverPlayer, stat);
        }
    }

    /**
     * Resets the movement points for a player.
     * Called when a player performs a non-movement action or at turn boundaries.
     *
     * @param player the player to reset movement points for
     */
    public static void burnMovementPoints(Player player) {
        EncounterData data = PlayerFieldsAccessorUtil.getAttributes(player).getEncounterData();
        data.setMovementPoints(0);
        if (!player.level().isClientSide()) PacketsS2C.sendMovementPoints((ServerPlayer) player, 0);
    }

    /**
     * Resets the movement points for a living entity.
     * Called when an entity performs a non-movement action or at turn boundaries.
     *
     * @param entity the living entity to reset movement points for
     */
    public static void burnMovementPoints(LivingEntity entity) {
        EncounterData data = EntityFieldsAccessorUtil.getAttributes(entity).getEncounterData();
        data.setMovementPoints(0);
        if (!entity.level().isClientSide() && entity instanceof ServerPlayer serverPlayer) {
            PacketsS2C.sendMovementPoints(serverPlayer, 0);
        }
    }

    /**
     * Updates movement points for a player and synchronizes with client.
     *
     * @param player the player to update movement points for
     * @param points the new movement points value
     */
    public static void updateMovementPoints(Player player, int points) {
        EncounterData data = PlayerFieldsAccessorUtil.getAttributes(player).getEncounterData();
        data.setMovementPoints(points);
        if (!player.level().isClientSide()) PacketsS2C.sendMovementPoints((ServerPlayer) player, points);
    }

    /**
     * Updates movement points for a living entity and synchronizes with client if the entity is a player.
     *
     * @param entity the living entity to update movement points for
     * @param points the new movement points value
     */
    public static void updateMovementPoints(LivingEntity entity, int points) {
        EncounterData data = EntityFieldsAccessorUtil.getAttributes(entity).getEncounterData();
        data.setMovementPoints(points);
        if (!entity.level().isClientSide() && entity instanceof ServerPlayer serverPlayer) {
            PacketsS2C.sendMovementPoints(serverPlayer, points);
        }
    }

    /**
     * Deals damage to a player, reducing their health.
     * Health is clamped between 0 and max health.
     *
     * @param player the player to deal damage to
     * @param damage the amount of damage to deal
     * @return the actual damage dealt (maybe less if health was already low)
     */
    public static float doDamage(Player player, float damage) {
        float currentHealth = player.getHealth();
        float maxHealth = player.getMaxHealth();
        
        float newHealth = Math.max(0, currentHealth - damage);
        float actualDamage = currentHealth - newHealth;
        
        player.setHealth(newHealth);
        
        return actualDamage;
    }

    /**
     * Deals damage to a living entity, reducing their health.
     * Health is clamped between 0 and max health.
     *
     * @param entity the living entity to deal damage to
     * @param damage the amount of damage to deal
     * @return the actual damage dealt (maybe less if health was already low)
     */
    public static float doDamage(LivingEntity entity, float damage) {
        float currentHealth = entity.getHealth();
        float maxHealth = entity.getMaxHealth();
        
        float newHealth = Math.max(0, currentHealth - damage);
        float actualDamage = currentHealth - newHealth;
        
        entity.setHealth(newHealth);
        
        return actualDamage;
    }

    /**
     * Heals a player, restoring their health.
     * Health is clamped between 0 and max health.
     *
     * @param player the player to heal
     * @param amount the amount of health to restore
     * @return the actual amount healed (maybe less if health was already at max)
     */
    public static float heal(Player player, float amount) {
        float currentHealth = player.getHealth();
        float maxHealth = player.getMaxHealth();
        
        float newHealth = Math.min(maxHealth, currentHealth + amount);
        float actualHealed = newHealth - currentHealth;
        
        player.setHealth(newHealth);
        
        return actualHealed;
    }

    /**
     * Heals a living entity, restoring their health.
     * Health is clamped between 0 and max health.
     *
     * @param entity the living entity to heal
     * @param amount the amount of health to restore
     * @return the actual amount healed (maybe less if health was already at max)
     */
    public static float heal(LivingEntity entity, float amount) {
        float currentHealth = entity.getHealth();
        float maxHealth = entity.getMaxHealth();
        
        float newHealth = Math.min(maxHealth, currentHealth + amount);
        float actualHealed = newHealth - currentHealth;
        
        entity.setHealth(newHealth);
        
        return actualHealed;
    }
}
