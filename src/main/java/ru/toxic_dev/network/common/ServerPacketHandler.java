package ru.toxic_dev.network.common;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.util.Formatting;
import net.minecraft.text.Text;
import ru.toxic_dev.FRS;
import ru.toxic_dev.chat.ChatMessageBuilder;
import ru.toxic_dev.chat.MessageSender;
import ru.toxic_dev.chat.RollMessageBuilder;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolume;
import ru.toxic_dev.network.common.payloads.client.*;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;
import ru.toxic_dev.ttrpg.encounter.EncounterServer;
import ru.toxic_dev.ttrpg.Stats;
import ru.toxic_dev.ttrpg.encounter.ServerEncounterEntityImage;
import ru.toxic_dev.utils.EncounterUtil;
import ru.toxic_dev.utils.RollingUtil;

import java.util.*;
import java.util.stream.Collectors;


public class ServerPacketHandler {
    public static void registerPacketReceiver() {

        ServerPlayNetworking.registerGlobalReceiver(ChatMessagePayloadC2S.ID,
                (payload, context) -> {
                    String playerName = payload.playerDisplayName();
                    String message = payload.content();
                    ChatChannels channel = channelByIndex(payload.channelIndex());
                    ChatVolume volume = volumeByIndex(payload.volumeIndex());
                    ChatMessageBuilder chatMessageBuilder = new ChatMessageBuilder(playerName, message, channel, volume);
                    MessageSender.sendMessage(chatMessageBuilder, context.server(), context.player());
                });


        ServerPlayNetworking.registerGlobalReceiver(RollStatPayloadC2S.ID,
                (payload, context) -> {
                    Stats stat = payload.stat();

                    MutableText diceResult = RollingUtil.rollStat(stat, context.player());
                    MutableText rolledStat = Text.translatable("frs.text.chat_stat_" + stat.getDataBaseColumn());
                    MutableText message = Text.literal("");
                    message.append(Text.translatable("frs.text.chat_stat_check").formatted(Formatting.GOLD))
                            .append(rolledStat.formatted(Formatting.DARK_AQUA)).append(diceResult);
                    RollMessageBuilder rollMessageBuilder = new RollMessageBuilder(context.player().getName().getString(), message, ChatChannels.ROLL, ChatVolume.LOUD);
                    MessageSender.sendMessage(rollMessageBuilder, context.server(), context.player());
                });


        /*
        ENCOUNTER ZONE
         */

        //draw up entityList
        ServerPlayNetworking.registerGlobalReceiver(DrawUpEntityListPayloadC2S.ID, (payload, context) -> {
            UUID encounterUUID = payload.encounterUUID();
            int radius = payload.radius();

            EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(encounterUUID);
            List<ServerEncounterEntityImage> actualEntities = encounter.getServerEncounterEntitiesImages();

            Set<Integer> actualEntityIds = actualEntities.stream()
                    .map(ServerEncounterEntityImage::getEntityId)
                    .collect(Collectors.toSet());

            List<EncounterEntityImage> images = new ArrayList<>();

            if (radius > 0) {
                List<Entity> nearbyEntities = EncounterUtil.getPlayersAndMobsServer(context.player(), radius);

                images = nearbyEntities.stream()
                        .filter(entity -> !actualEntityIds.contains(entity.getId()))
                        .map(EncounterEntityImage::new)
                        .collect(Collectors.toList());
            }

            PacketsS2C.sendEntityList(images, context.player());
        });

        //draw up encounterList
        ServerPlayNetworking.registerGlobalReceiver(DrawUpEncounterListPayloadC2S.ID,
                (payload, context) -> {
                    UUID encounterUUID = payload.encounterUUID();
                    int radius = payload.radius();
                    List<Entity> nearbyEntities = EncounterUtil.getPlayersAndMobsServer(context.player(), radius);
                    List<ServerEncounterEntityImage> images = nearbyEntities.stream()
                            .map(ServerEncounterEntityImage::new)
                            .toList();

                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(encounterUUID);
                    encounter.refillEncounterEntities(images);
                    PacketsS2C.sendEncounterContent(encounter, encounter.formRecipientsList());
                });


        ServerPlayNetworking.registerGlobalReceiver(AddEntitiesToEncounterPayloadC2S.ID,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounterServer = FRS.ENCOUNTER_STORAGE.get(uuid);

                    List<UUID> entitiesUuidsList = payload.entityUuidsList();
                    ArrayList<ServerEncounterEntityImage> images = new ArrayList<>();

                    for (UUID entitieUuid: entitiesUuidsList) {
                        images.add(new ServerEncounterEntityImage(context.player().getWorld().getEntity(entitieUuid)));
                    }

                    encounterServer.addImages(images);
                    PacketsS2C.sendEncounterContent(encounterServer, encounterServer.formRecipientsList());
                });


        ServerPlayNetworking.registerGlobalReceiver(CreateEncounterPayloadC2S.ID,
                (payload, context) -> {
                    UUID uuid = UUID.randomUUID();
                    EncounterServer encounter = new EncounterServer(context.player());
                    encounter.setEncounterUUID(uuid);
                    FRS.ENCOUNTER_STORAGE.put(uuid, encounter);
                    PacketsS2C.sendEncounterContent(
                            encounter,
                            encounter.formRecipientsList());
                });


        ServerPlayNetworking.registerGlobalReceiver(QueueForwardEncounterEntityPayloadC2S.ID,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterEntityImage entity = new EncounterEntityImage(context.player().getWorld().getEntityById(payload.entityId()));
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(uuid);
                    encounter.queueForward(entity);
                    List<ServerPlayerEntity> recipients = encounter.formRecipientsList();
                    recipients.remove(context.player());
                    PacketsS2C.sendQueueForward(recipients, uuid, payload.entityId());
                });


        ServerPlayNetworking.registerGlobalReceiver(QueueBackwardEncounterEntityPayloadC2S.ID,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterEntityImage entity = new EncounterEntityImage(context.player().getWorld().getEntityById(payload.entityId()));
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(uuid);
                    encounter.queueBackward(entity);
                    List<ServerPlayerEntity> recipients = encounter.formRecipientsList();
                    recipients.remove(context.player());
                    PacketsS2C.sendQueueBackward(recipients, uuid, payload.entityId());
                });


        ServerPlayNetworking.registerGlobalReceiver(RemoveEncounterEntitiesPayloadC2S.ID,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounterServer = FRS.ENCOUNTER_STORAGE.get(uuid);

                    List<UUID> entitiesUuidsList = payload.entityUuidsList();
                    ArrayList<ServerEncounterEntityImage> images = new ArrayList<>();

                    for (UUID entitieUuid: entitiesUuidsList) {
                        images.add(new ServerEncounterEntityImage(context.player().getWorld().getEntity(entitieUuid)));
                    }

                    encounterServer.removeImages(images);
                    PacketsS2C.sendEncounterContent(encounterServer, encounterServer.formRecipientsList());
                });


        ServerPlayNetworking.registerGlobalReceiver(StartEncounterPayloadC2S.ID,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounterServer = FRS.ENCOUNTER_STORAGE.get(uuid);
                    encounterServer.startEncounter();
                    PacketsS2C.sendEncounterStart(encounterServer.formRecipientsList(), uuid);
                });


        ServerPlayNetworking.registerGlobalReceiver(NextTurnEncounterPayloadC2S.ID,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    FRS.ENCOUNTER_STORAGE.get(uuid).nextTurn();
                });


        ServerPlayNetworking.registerGlobalReceiver(EndEncounterPayloadC2S.ID,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(uuid);
                    encounter.endEncounter();
                    PacketsS2C.sendEncounterEnd(encounter.formRecipientsList(), encounter.getEncounterUUID());
                });
    }

    public static ChatChannels channelByIndex(int index) {
        return switch (index) {
            case 2 -> ChatChannels.GM;
            case 3 -> ChatChannels.OOC;
            case 4 -> ChatChannels.ACTION;
            default -> ChatChannels.COMMON;
        };
    }

    public static ChatVolume volumeByIndex(int index) {
        return switch (index) {
            case 2 -> ChatVolume.WHISPER;
            case 3 -> ChatVolume.QUIET;
            case 4 -> ChatVolume.IN_A_LOW_VOICE;
            case 5 -> ChatVolume.LOUD;
            case 6 -> ChatVolume.YELL;
            case 7 -> ChatVolume.SHOUT;
            case 8 -> ChatVolume.WORLD;
            case 9 -> ChatVolume.DIVINE_VOICE;
            case 10 -> ChatVolume.CUSTOM;
            default -> ChatVolume.SPEECH;
        };
    }
}