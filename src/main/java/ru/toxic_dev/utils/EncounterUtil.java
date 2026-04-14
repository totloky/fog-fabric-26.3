package ru.toxic_dev.utils;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.PlayerFrsAttributesAccessor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class for handling encounter-related operations such as finding nearby
 * players and mobs within a specified radius.
 */
public class EncounterUtil {

    /**
     * Retrieves a list of nearby players and mobs around a given server player within the specified radius.
     * Filters out players who have an active encounter (encounter is not null).
     *
     * @param player the center player around which to search for entities
     * @param radius the radius in blocks to search for nearby players and mobs
     * @return a list of Entity objects containing nearby players (without active encounters) and mobs
     */
    public static List<Entity> getPlayersAndMobsServer(ServerPlayer player, int radius) {
        Collection<ServerPlayer> nearbyPlayers = PlayerLookup.around(
                (ServerLevel) player.level(),
                player.position(),
                radius
        );

        List<Entity> filteredPlayers = nearbyPlayers.stream()
                .filter(p -> {
                    FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(p);
                    return attributesContainer.getEncounter() == null;
                })
                .collect(Collectors.toList());

        List<PathfinderMob> nearbyMobs = player.level().getEntitiesOfClass(
                PathfinderMob.class,
                new AABB(
                        player.getX() - radius, player.getY() - radius, player.getZ() - radius,
                        player.getX() + radius, player.getY() + radius, player.getZ() + radius
                ),
                mob -> mob.distanceToSqr(player) <= radius * radius
        );

        List<Entity> targets = new ArrayList<>();
        targets.addAll(filteredPlayers);
        targets.addAll(nearbyMobs);
        return targets;
    }
}