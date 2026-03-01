package ru.toxic_dev.network.common;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import ru.toxic_dev.network.common.payloads.client.*;
import ru.toxic_dev.network.common.payloads.server.*;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;
import ru.toxic_dev.ttrpg.encounter.EncounterServer;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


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

        List<Integer> gmIdList = encounterServer.getGmList().stream()
                .map(Entity::getId)
                .collect(Collectors.toList());

        EncounterContentPayloadS2C payload = new EncounterContentPayloadS2C(encounterServer.getEncounterUUID(), gmIdList, images);

        for (Entity entity : recipients) {
            if (entity instanceof ServerPlayerEntity player) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }


    public static void sendPlayerContainer(FrsAttributesContainer container, ServerPlayerEntity player) {
        PlayerFRSAttributesPayloadS2C payload = new PlayerFRSAttributesPayloadS2C(container);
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
