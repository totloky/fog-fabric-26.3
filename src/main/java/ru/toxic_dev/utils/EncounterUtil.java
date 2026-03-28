package ru.toxic_dev.utils;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.PlayerFrsAttributesAccessor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class EncounterUtil {
    public static List<Entity> getPlayersAndMobsServer(ServerPlayerEntity player, int radius) {
        Collection<ServerPlayerEntity> nearbyPlayers = PlayerLookup.around(
                (ServerWorld) player.getEntityWorld(),
                player.getEntityPos(),
                radius
        );


        List<Entity> filteredPlayers = nearbyPlayers.stream()
                .filter(p -> {
                    FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(p);
                    return attributesContainer.getEncounter() == null;
                })
                .collect(Collectors.toList());


        List<MobEntity> nearbyMobs = player.getEntityWorld().getEntitiesByClass(
                MobEntity.class,
                new Box(
                        player.getX() - radius, player.getY() - radius, player.getZ() - radius,
                        player.getX() + radius, player.getY() + radius, player.getZ() + radius
                ),
                mob -> mob.squaredDistanceTo(player) <= radius * radius
        );

        List<Entity> targets = new ArrayList<>();
        targets.addAll(filteredPlayers);
        targets.addAll(nearbyMobs);
        return targets;
    }
}
