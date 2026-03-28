package ru.toxic_dev.network.common;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.command.DefaultPermissions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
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
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.PlayerFrsAttributesAccessor;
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
            EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(encounterUUID);

            if (!encounter.getGmUuidList().contains(context.player().getUuid())) return;

            int radius = payload.radius();
            List<EncounterEntityImage> actualEntities = encounter.getEncounterEntitiesImages();

            Set<Integer> actualEntityIds = actualEntities.stream()
                    .map(EncounterEntityImage::getEntityId)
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
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(encounterUUID);

                    if (!encounter.getGmUuidList().contains(context.player().getUuid())) return;

                    encounter.unmarkPlayers(encounter.getEncounterPlayers());

                    int radius = payload.radius();
                    List<Entity> nearbyEntities = EncounterUtil.getPlayersAndMobsServer(context.player(), radius);
                    List<ServerEncounterEntityImage> images = nearbyEntities.stream()
                            .map(ServerEncounterEntityImage::new)
                            .toList();

                    encounter.refillEncounterEntities(images);
                    PacketsS2C.sendEncounterContent(encounter, encounter.getRecipients());
                });


        ServerPlayNetworking.registerGlobalReceiver(AddEntitiesToEncounterPayloadC2S.ID,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(uuid);

                    if (!encounter.getGmUuidList().contains(context.player().getUuid())) return;

                    List<UUID> entitiesUuidsList = payload.entityUuidsList();
                    ArrayList<EncounterEntityImage> images = new ArrayList<>();

                    for (UUID entitieUuid: entitiesUuidsList) {
                        Entity entity = context.player().getEntityWorld().getEntity(entitieUuid);
                        if (entity instanceof ServerPlayerEntity) {
                            FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes((ServerPlayerEntity) entity);
                            if (attributesContainer.getEncounter() == null) {
                                encounter.markPlayer((ServerPlayerEntity) entity);
                                images.add(new EncounterEntityImage(entity));
                            }
                        } else {
                            images.add(new EncounterEntityImage(entity));
                        }
                    }

                    encounter.addImages(images);
                    PacketsS2C.sendEncounterContent(encounter, encounter.getRecipients());
                });


        ServerPlayNetworking.registerGlobalReceiver(CreateEncounterPayloadC2S.ID,
                (payload, context) -> {
                    if (context.player().getPermissions().hasPermission(DefaultPermissions.GAMEMASTERS)) {
                        UUID uuid = UUID.randomUUID();
                        EncounterServer encounter = new EncounterServer(context.server(), context.player());
                        encounter.setEncounterUUID(uuid);
                        FRS.ENCOUNTER_STORAGE.put(uuid, encounter);
                        PacketsS2C.sendEncounterContent(
                                encounter,
                                encounter.getRecipients());
                    }
                });


        ServerPlayNetworking.registerGlobalReceiver(QueueForwardEncounterEntityPayloadC2S.ID,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(uuid);
                    if (!encounter.getGmUuidList().contains(context.player().getUuid())) return;
                    encounter.queueForward(payload.entityUuid());
                    List<ServerPlayerEntity> recipients = encounter.getRecipients();
                    recipients.remove(context.player());
                    PacketsS2C.sendQueueForward(recipients, uuid, payload.entityUuid());
                });


        ServerPlayNetworking.registerGlobalReceiver(QueueBackwardEncounterEntityPayloadC2S.ID,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(uuid);
                    if (!encounter.getGmUuidList().contains(context.player().getUuid())) return;
                    encounter.queueBackward(payload.entityUuid());
                    List<ServerPlayerEntity> recipients = encounter.getRecipients();
                    recipients.remove(context.player());
                    PacketsS2C.sendQueueBackward(recipients, uuid, payload.entityUuid());
                });


        ServerPlayNetworking.registerGlobalReceiver(RemoveEncounterEntitiesPayloadC2S.ID,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(uuid);
                    if (!encounter.getGmUuidList().contains(context.player().getUuid()) && !context.player().getPermissions().hasPermission(DefaultPermissions.GAMEMASTERS)) return;
                    List<UUID> entitiesUuidsList = payload.entityUuidsList();
                    List<ServerPlayerEntity> recipientsList = context.server().getPlayerManager().getPlayerList().stream()
                            .filter(player -> entitiesUuidsList.contains(player.getUuid()))
                            .toList();

                    encounter.removeImages(entitiesUuidsList);
                    PacketsS2C.sendEncounterContent(encounter, encounter.getRecipients());
                    PacketsS2C.sendEncounterEnd(recipientsList, encounter.getEncounterUUID());
                });


        ServerPlayNetworking.registerGlobalReceiver(StartEncounterPayloadC2S.ID,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(uuid);
                    if (!encounter.getGmUuidList().contains(context.player().getUuid())) return;
                    encounter.startEncounter();
                    PacketsS2C.sendEncounterStart(encounter.getRecipients(), uuid);
                });


        ServerPlayNetworking.registerGlobalReceiver(NextTurnEncounterPayloadC2S.ID,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(uuid);
                    if (!encounter.whoseTurnItIs().equals(context.player().getUuid())
                            && !encounter.getGmUuidList().contains(context.player().getUuid())) return;
                    encounter.nextTurn();
                });


        ServerPlayNetworking.registerGlobalReceiver(EndEncounterPayloadC2S.ID,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(uuid);
                    if (!encounter.getGmUuidList().contains(context.player().getUuid()) &&
                            !context.player().getPermissions().hasPermission(DefaultPermissions.GAMEMASTERS)) return;
                    encounter.endEncounter();
                    PacketsS2C.sendEncounterEnd(encounter.getRecipients(), encounter.getEncounterUUID());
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