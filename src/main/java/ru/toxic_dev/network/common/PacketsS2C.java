package ru.toxic_dev.network.common;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.command.DefaultPermissions;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import ru.toxic_dev.network.common.payloads.client.*;
import ru.toxic_dev.network.common.payloads.server.*;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;
import ru.toxic_dev.ttrpg.encounter.EncounterServer;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;

import java.util.List;
import java.util.UUID;


public class PacketsS2C {


    public static void sendEncounterStart(List<ServerPlayerEntity> playersList, UUID encounterUUID) {
        EncounterStartPayloadS2C payload = new EncounterStartPayloadS2C(encounterUUID);

        for (ServerPlayerEntity p: playersList) {
            ServerPlayNetworking.send(p, payload);
        }
    }


    public static void sendQueueForward(List<ServerPlayerEntity> playersList, UUID encounterUUID, UUID entityUuid) {
        QueueForwardEncounterEntityS2C payload = new QueueForwardEncounterEntityS2C(encounterUUID, entityUuid);

        for (ServerPlayerEntity p: playersList) {
            ServerPlayNetworking.send(p, payload);
        }
    }


    public static void sendQueueBackward(List<ServerPlayerEntity> playersList, UUID encounterUUID, UUID entityUuid) {
        QueueBackwardEncounterEntityS2C payload = new QueueBackwardEncounterEntityS2C(encounterUUID, entityUuid);

        for (ServerPlayerEntity p: playersList) {
            ServerPlayNetworking.send(p, payload);
        }
    }


    public static void sendEncounterEnd(List<ServerPlayerEntity> playersList, UUID encounterUUID) {
        EncounterEndPayloadS2C payload = new EncounterEndPayloadS2C(encounterUUID);
        for (ServerPlayerEntity p: playersList) {
            ServerPlayNetworking.send(p, payload);
        }
    }


    public static void sendEntityList(List<EncounterEntityImage> images, ServerPlayerEntity response) {
        EncounterEntityListPayloadS2C payload = new EncounterEntityListPayloadS2C(images);
        ServerPlayNetworking.send(response, payload);
    }


    public static void sendEncounterContent(EncounterServer encounterServer, List<ServerPlayerEntity> recipients) {
        List<EncounterEntityImage> images = encounterServer.getEncounterEntitiesImages();
        List<UUID> gmUuids = encounterServer.getGmUuidList();
        EncounterContentPayloadS2C payload = new EncounterContentPayloadS2C(encounterServer.getEncounterUUID(), gmUuids, images, encounterServer.inProgress);

        List<ServerPlayerEntity> recipientsGamemasters = encounterServer.server.getPlayerManager().getPlayerList().stream()
                .filter(player -> player.getPermissions().hasPermission(DefaultPermissions.GAMEMASTERS) &&
                        !recipients.contains(player))
                .toList();

        recipients.addAll(recipientsGamemasters);

        for (Entity entity : recipients) {
            if (entity instanceof ServerPlayerEntity player) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }


    public static void sendEncounterContent(EncounterServer encounterServer, ServerPlayerEntity player) {
        List<EncounterEntityImage> images = encounterServer.getEncounterEntitiesImages();
        List<UUID> gmUuids = encounterServer.getGmUuidList();
        EncounterContentPayloadS2C payload = new EncounterContentPayloadS2C(encounterServer.getEncounterUUID(), gmUuids, images, encounterServer.inProgress);
        ServerPlayNetworking.send(player, payload);
    }


    public static void sendPlayerContainer(FrsAttributesContainer container, ServerPlayerEntity player) {
        PlayerFRSAttributesPayloadS2C payload = new PlayerFRSAttributesPayloadS2C(container);
        ServerPlayNetworking.send(player, payload);
    }


    public static void sendPlayerRole(ServerPlayerEntity player) {
        int permissionLevel;
        if (player.getPermissions().hasPermission(DefaultPermissions.OWNERS)) {
            permissionLevel = 4;
        } else if (player.getPermissions().hasPermission(DefaultPermissions.ADMINS)) {
            permissionLevel = 3;
        } else if (player.getPermissions().hasPermission(DefaultPermissions.GAMEMASTERS)) {
            permissionLevel = 2;
        } else if (player.getPermissions().hasPermission(DefaultPermissions.MODERATORS)) {
            permissionLevel = 1;
        } else {
            permissionLevel = 0;
        }

        System.out.println(permissionLevel);
        PlayerRolePayloadS2C payload = new PlayerRolePayloadS2C(permissionLevel);
        ServerPlayNetworking.send(player, payload);
    }


    public static void registerPayloadsS() {
        PayloadTypeRegistry.playS2C().register(EncounterContentPayloadS2C.ID, EncounterContentPayloadS2C.CODEC);
        PayloadTypeRegistry.playS2C().register(EncounterEndPayloadS2C.ID, EncounterEndPayloadS2C.CODEC);
        PayloadTypeRegistry.playS2C().register(EncounterEntityListPayloadS2C.ID, EncounterEntityListPayloadS2C.CODEC);
        PayloadTypeRegistry.playS2C().register(EncounterStartPayloadS2C.ID, EncounterStartPayloadS2C.CODEC);
        PayloadTypeRegistry.playS2C().register(PlayerFRSAttributesPayloadS2C.ID, PlayerFRSAttributesPayloadS2C.CODEC);
        PayloadTypeRegistry.playS2C().register(QueueForwardEncounterEntityS2C.ID, QueueForwardEncounterEntityS2C.CODEC);
        PayloadTypeRegistry.playS2C().register(QueueBackwardEncounterEntityS2C.ID, QueueBackwardEncounterEntityS2C.CODEC);
        PayloadTypeRegistry.playS2C().register(PlayerRolePayloadS2C.ID, PlayerRolePayloadS2C.CODEC);

        PayloadTypeRegistry.playC2S().register(AddEntitiesToEncounterPayloadC2S.ID, AddEntitiesToEncounterPayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(ChatMessagePayloadC2S.ID, ChatMessagePayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(CreateEncounterPayloadC2S.ID, CreateEncounterPayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(DrawUpEncounterListPayloadC2S.ID, DrawUpEncounterListPayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(DrawUpEntityListPayloadC2S.ID, DrawUpEntityListPayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(EndEncounterPayloadC2S.ID, EndEncounterPayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(NextTurnEncounterPayloadC2S.ID, NextTurnEncounterPayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(RollStatPayloadC2S.ID, RollStatPayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(StartEncounterPayloadC2S.ID, StartEncounterPayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(QueueForwardEncounterEntityPayloadC2S.ID, QueueForwardEncounterEntityPayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(QueueBackwardEncounterEntityPayloadC2S.ID, QueueBackwardEncounterEntityPayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(RemoveEncounterEntitiesPayloadC2S.ID, RemoveEncounterEntitiesPayloadC2S.CODEC);
    }
}
