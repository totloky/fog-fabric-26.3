package ru.toxic_dev.network.common;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import ru.toxic_dev.network.common.payloads.client.*;
import ru.toxic_dev.network.common.payloads.server.EncounterContentPayloadS2C;
import ru.toxic_dev.network.common.payloads.server.EncounterEndPayloadS2C;
import ru.toxic_dev.network.common.payloads.server.EncounterStartPayloadS2C;
import ru.toxic_dev.network.common.payloads.server.EncounterEntityListPayloadS2C;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


public class PacketsS2C {

/*
       //1.20.1
       public static void sendTurnPacketS2C(List<Entity> entitiesList, List<ServerPlayerEntity> recipientsList, UUID encounterUUID) {
        PacketByteBuf buffer = PacketByteBufs.create();
        buffer.writeUuid(encounterUUID);

        for (ServerPlayerEntity p: recipientsList) {
            ServerPlayNetworking.send(p, NetworkConstants.ENCOUNTER_S2C_NEXT_TURN, buffer);
        }
    }*/


    public static void sendEncounterStart(List<ServerPlayerEntity> playersList, UUID encounterUUID) {
        EncounterStartPayloadS2C payload = new EncounterStartPayloadS2C(encounterUUID);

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


    public static void sendEntityList(List<Entity> entitiesList, ServerPlayerEntity response) {
        List<Integer> entityIdList = entitiesList.stream()
                .map(Entity::getId)
                .collect(Collectors.toList());

        EncounterEntityListPayloadS2C payload = new EncounterEntityListPayloadS2C(entityIdList);
        ServerPlayNetworking.send(response, payload);
    }


    public static void sendEncounterContent(List<Entity> entitiesList, List<ServerPlayerEntity> gmList, UUID encounterUUID) {
        List<Integer> entityIdList = entitiesList.stream()
                .map(Entity::getId)
                .collect(Collectors.toList());

        List<Integer> gmIdList = gmList.stream()
                .map(Entity::getId)
                .collect(Collectors.toList());

        EncounterContentPayloadS2C payload = new EncounterContentPayloadS2C(encounterUUID, gmIdList, entityIdList);

        for (Entity entity : entitiesList) {
            if (entity instanceof ServerPlayerEntity player) {
                ServerPlayNetworking.send(player, payload);
                gmList.remove(entity);
            }
        }

        for (ServerPlayerEntity gm : gmList) {
            ServerPlayNetworking.send(gm, payload);
        }
    }

    public static void registerPayloadsS() {
        PayloadTypeRegistry.playC2S().register(AddEntitiesToEncounterPayloadC2S.ID, AddEntitiesToEncounterPayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(ChatMessagePayloadC2S.ID, ChatMessagePayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(CreateEncounterPayloadC2S.ID, CreateEncounterPayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(DrawUpEncounterListPayloadC2S.ID, DrawUpEncounterListPayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(DrawUpEntityListPayloadC2S.ID, DrawUpEntityListPayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(EndEncounterPayloadC2S.ID, EndEncounterPayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(NextTurnEncounterPayloadC2S.ID, NextTurnEncounterPayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(RollStatPayloadC2S.ID, RollStatPayloadC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(StartEncounterPayloadC2S.ID, StartEncounterPayloadC2S.CODEC);
    }
}
