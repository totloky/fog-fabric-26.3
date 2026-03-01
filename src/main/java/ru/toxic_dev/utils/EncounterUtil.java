package ru.toxic_dev.utils;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class EncounterUtil {
    public static List<Entity> getPlayersAndMobsServer(ServerPlayerEntity player, int radius) {
        Collection<ServerPlayerEntity> nearbyPlayers = PlayerLookup.around(
                (ServerWorld) player.getEntityWorld(),
                player.getEntityPos(),
                radius
        );

        List<MobEntity> nearbyMobs = player.getEntityWorld().getEntitiesByClass(
                MobEntity.class,
                new Box(
                        player.getX() - radius, player.getY() - radius, player.getZ() - radius,
                        player.getX() + radius, player.getY() + radius, player.getZ() + radius
                ),
                mob -> mob.squaredDistanceTo(player) <= radius * radius
        );

        List<Entity> targets = new ArrayList<>();
        targets.addAll(nearbyPlayers);
        targets.addAll(nearbyMobs);
        return targets;
    }
}
