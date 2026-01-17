package ru.toxic_dev.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import ru.toxic_dev.network.common.payloads.client.*;
import ru.toxic_dev.network.common.payloads.server.*;
import ru.toxic_dev.ttrpg.Stats;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;

import java.util.*;
import java.util.stream.Collectors;

import static ru.toxic_dev.FRSClient.CLIENT_CHAT_MANAGER;


public class PacketsC2S {
    public static void sendChatMessageC2S(PlayerEntity player, String content) {
        ChatMessagePayloadC2S payload = new ChatMessagePayloadC2S(
                player.getDisplayName().getString(), content,
                CLIENT_CHAT_MANAGER.getChannelIndex(), CLIENT_CHAT_MANAGER.getVolumeIndex());

        ClientPlayNetworking.send(payload);
    }


    public static void rollStatC2S(Stats stat) {
        RollStatPayloadC2S payload = new RollStatPayloadC2S(stat);
        ClientPlayNetworking.send(payload);
    }


    public static void drawUpEncounterListC2S(UUID encounterUUID, int radius) {
        DrawUpEncounterListPayloadC2S payload = new DrawUpEncounterListPayloadC2S(encounterUUID, radius);
        ClientPlayNetworking.send(payload);
    }

    public static void drawUpEntityListC2S(UUID encounterUUID, int radius) {
        DrawUpEntityListPayloadC2S payload = new DrawUpEntityListPayloadC2S(encounterUUID, radius);
        ClientPlayNetworking.send(payload);
    }


    public static void addPlayersToEncounter(UUID encounterUUID, List<EncounterEntityImage> images) {
        List<UUID> entityUuidList = images.stream()
                .map(EncounterEntityImage::getEntityUuid)
                .toList();

        AddEntitiesToEncounterPayloadC2S payload = new AddEntitiesToEncounterPayloadC2S(encounterUUID, entityUuidList);
        ClientPlayNetworking.send(payload);
    }


    public static void queueForwardEntity(UUID encounterUUID, int entityId) {
        QueueForwardEncounterEntityPayloadC2S payload = new QueueForwardEncounterEntityPayloadC2S(encounterUUID, entityId);
        ClientPlayNetworking.send(payload);
    }


    public static void queueBackwardEntity(UUID encounterUUID, int entityId) {
        QueueBackwardEncounterEntityPayloadC2S payload = new QueueBackwardEncounterEntityPayloadC2S(encounterUUID, entityId);
        ClientPlayNetworking.send(payload);
    }


    public static void removePlayersFromEncounter(UUID encounterUUID, List<EncounterEntityImage> images) {
        List<UUID> entityUuidList = images.stream()
                .map(EncounterEntityImage::getEntityUuid)
                .toList();

        RemoveEncounterEntitiesPayloadC2S payload = new RemoveEncounterEntitiesPayloadC2S(encounterUUID, entityUuidList);
        ClientPlayNetworking.send(payload);
    }


    public static void createEncounterC2S() {
        CreateEncounterPayloadC2S payload = new CreateEncounterPayloadC2S();
        ClientPlayNetworking.send(payload);
    }


    public static void startEncounterC2S(UUID encounterUUID) {
        StartEncounterPayloadC2S payload = new StartEncounterPayloadC2S(encounterUUID);
        ClientPlayNetworking.send(payload);
    }


    public static void nextTurnEncounterC2S(UUID encounterUUID) {
        NextTurnEncounterPayloadC2S payload = new NextTurnEncounterPayloadC2S(encounterUUID);
        ClientPlayNetworking.send(payload);
    }


    public static void endEncounterC2S(UUID encounterUUID) {
        EndEncounterPayloadC2S payload = new EndEncounterPayloadC2S(encounterUUID);
        ClientPlayNetworking.send(payload);
    }

    public static void registerPayloadsC() {
        PayloadTypeRegistry.playS2C().register(EncounterContentPayloadS2C.ID, EncounterContentPayloadS2C.CODEC);
        PayloadTypeRegistry.playS2C().register(EncounterEndPayloadS2C.ID, EncounterEndPayloadS2C.CODEC);
        PayloadTypeRegistry.playS2C().register(EncounterEntityListPayloadS2C.ID, EncounterEntityListPayloadS2C.CODEC);
        PayloadTypeRegistry.playS2C().register(EncounterStartPayloadS2C.ID, EncounterStartPayloadS2C.CODEC);
        PayloadTypeRegistry.playS2C().register(PlayerFRSAttributesPayloadS2C.ID, PlayerFRSAttributesPayloadS2C.CODEC);
        PayloadTypeRegistry.playS2C().register(QueueForwardEncounterEntityS2C.ID, QueueForwardEncounterEntityS2C.CODEC);
        PayloadTypeRegistry.playS2C().register(QueueBackwardEncounterEntityS2C.ID, QueueBackwardEncounterEntityS2C.CODEC);
    }
}
