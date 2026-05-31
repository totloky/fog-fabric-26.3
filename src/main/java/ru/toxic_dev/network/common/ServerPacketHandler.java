package ru.toxic_dev.network.common;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import ru.toxic_dev.FRS;
import ru.toxic_dev.chat.ChatMessageBuilder;
import ru.toxic_dev.chat.MessageSender;
import ru.toxic_dev.chat.RollMessageBuilder;
import ru.toxic_dev.chat.WeaponMessageBuilder;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolumes;
import ru.toxic_dev.data_components.FrsDataComponents;
import ru.toxic_dev.network.common.payloads.client.*;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.PlayerFrsAttributesAccessor;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;
import ru.toxic_dev.ttrpg.encounter.EncounterServer;
import ru.toxic_dev.ttrpg.attributes.StrictStats;
import ru.toxic_dev.ttrpg.encounter.ServerEncounterEntityImage;
import ru.toxic_dev.utils.EncounterUtil;
import ru.toxic_dev.utils.RollingUtil;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Handles server-side packet reception and processing for client-to-server communications.
 * Registers global receivers for various payload types including chat, rolling, and encounter management.
 */
public class ServerPacketHandler {

    /**
     * Registers all packet receivers for server-side handling of client payloads.
     */
    public static void registerPacketReceiver() {

        // Chat message handler
        ServerPlayNetworking.registerGlobalReceiver(ChatMessagePayloadC2S.TYPE,
                (payload, context) -> {
                    String playerName = payload.playerDisplayName();
                    String message = payload.content();
                    ChatChannels channel = channelByIndex(payload.channelIndex());
                    ChatVolumes volume = volumeByIndex(payload.volumeIndex());
                    ChatMessageBuilder chatMessageBuilder = new ChatMessageBuilder(playerName, message, channel, volume);
                    MessageSender.sendMessage(chatMessageBuilder, context.server(), context.player());
                });

        // Stat roll handler
        ServerPlayNetworking.registerGlobalReceiver(RollStatPayloadC2S.TYPE,
                (payload, context) -> {
                    StrictStats stat = payload.stat();

                    MutableComponent diceResult = RollingUtil.rollStat(stat, context.player());
                    MutableComponent rolledStat = Component.translatable("frs.text.chat_stat_" + stat.getName());
                    MutableComponent message = Component.literal("");
                    message.append(Component.translatable("frs.text.chat_stat_check").withStyle(ChatFormatting.GOLD))
                            .append(rolledStat.withStyle(ChatFormatting.DARK_AQUA)).append(diceResult);
                    RollMessageBuilder rollMessageBuilder = new RollMessageBuilder(context.player().getName().getString(), message, ChatChannels.ROLL, ChatVolumes.LOUD);
                    MessageSender.sendMessage(rollMessageBuilder, context.server(), context.player());
                });

        /*
        ENCOUNTER ZONE
         */

        // Draw up entity list - get nearby entities to add to encounter
        ServerPlayNetworking.registerGlobalReceiver(DrawUpEntityListPayloadC2S.TYPE, (payload, context) -> {
            UUID encounterUUID = payload.encounterUUID();
            EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(encounterUUID);

            if (!encounter.getGmUuidList().contains(context.player().getUUID())) return;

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

        // Draw up encounter list - refresh entire encounter with nearby entities
        ServerPlayNetworking.registerGlobalReceiver(DrawUpEncounterListPayloadC2S.TYPE,
                (payload, context) -> {
                    UUID encounterUUID = payload.encounterUUID();
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(encounterUUID);

                    if (!encounter.getGmUuidList().contains(context.player().getUUID())) return;

                    encounter.unmarkPlayers(encounter.getEncounterPlayers());

                    int radius = payload.radius();
                    List<Entity> nearbyEntities = EncounterUtil.getPlayersAndMobsServer(context.player(), radius);
                    List<ServerEncounterEntityImage> images = nearbyEntities.stream()
                            .map(ServerEncounterEntityImage::new)
                            .toList();

                    encounter.refillEncounterEntities(images);
                    PacketsS2C.sendEncounterContent(encounter, encounter.getRecipients());
                });

        // Add entities to existing encounter
        ServerPlayNetworking.registerGlobalReceiver(AddEntitiesToEncounterPayloadC2S.TYPE,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(uuid);

                    if (!encounter.getGmUuidList().contains(context.player().getUUID())) return;

                    List<UUID> entitiesUuidsList = payload.entityUuidsList();
                    ArrayList<EncounterEntityImage> images = new ArrayList<>();

                    for (UUID entitieUuid : entitiesUuidsList) {
                        Entity entity = context.player().level().getEntity(entitieUuid);
                        if (entity instanceof ServerPlayer) {
                            FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes((ServerPlayer) entity);
                            if (attributesContainer.getEncounter() == null) {
                                encounter.markPlayer((ServerPlayer) entity);
                                images.add(new EncounterEntityImage(entity));
                            }
                        } else {
                            images.add(new EncounterEntityImage(entity));
                        }
                    }

                    encounter.addImages(images);
                    PacketsS2C.sendEncounterContent(encounter, encounter.getRecipients());
                });

        // Create new encounter
        ServerPlayNetworking.registerGlobalReceiver(CreateEncounterPayloadC2S.TYPE,
                (payload, context) -> {
                    if (context.player().permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
                        UUID uuid = UUID.randomUUID();
                        EncounterServer encounter = new EncounterServer(context.server(), context.player());
                        encounter.setEncounterUUID(uuid);
                        FRS.ENCOUNTER_STORAGE.put(uuid, encounter);
                        PacketsS2C.sendEncounterContent(
                                encounter,
                                encounter.getRecipients());
                    }
                });

        // Queue entity forward in turn order
        ServerPlayNetworking.registerGlobalReceiver(QueueForwardEncounterEntityPayloadC2S.TYPE,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(uuid);
                    if (!encounter.getGmUuidList().contains(context.player().getUUID())) return;
                    encounter.queueForward(payload.entityUuid());
                    List<ServerPlayer> recipients = encounter.getRecipients();
                    recipients.remove(context.player());
                    PacketsS2C.sendQueueForward(recipients, uuid, payload.entityUuid());
                });

        // Queue entity backward in turn order
        ServerPlayNetworking.registerGlobalReceiver(QueueBackwardEncounterEntityPayloadC2S.TYPE,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(uuid);
                    if (!encounter.getGmUuidList().contains(context.player().getUUID())) return;
                    encounter.queueBackward(payload.entityUuid());
                    List<ServerPlayer> recipients = encounter.getRecipients();
                    recipients.remove(context.player());
                    PacketsS2C.sendQueueBackward(recipients, uuid, payload.entityUuid());
                });

        // Remove entities from encounter
        ServerPlayNetworking.registerGlobalReceiver(RemoveEncounterEntitiesPayloadC2S.TYPE,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(uuid);
                    if (!encounter.getGmUuidList().contains(context.player().getUUID()) &&
                            !context.player().permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) return;
                    List<UUID> entitiesUuidsList = payload.entityUuidsList();
                    List<ServerPlayer> recipientsList = context.server().getPlayerList().getPlayers().stream()
                            .filter(player -> entitiesUuidsList.contains(player.getUUID()))
                            .toList();

                    encounter.removeImages(entitiesUuidsList);
                    PacketsS2C.sendEncounterContent(encounter, encounter.getRecipients());
                    PacketsS2C.sendEncounterEnd(recipientsList, encounter.getEncounterUUID());
                });

        // Start encounter
        ServerPlayNetworking.registerGlobalReceiver(StartEncounterPayloadC2S.TYPE,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(uuid);
                    if (!encounter.getGmUuidList().contains(context.player().getUUID())) return;
                    encounter.startEncounter();
                    PacketsS2C.sendEncounterStart(encounter.getRecipients(), uuid);
                });

        // Next turn in encounter
        ServerPlayNetworking.registerGlobalReceiver(NextTurnEncounterPayloadC2S.TYPE,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(uuid);
                    if (!encounter.whoseTurnItIs().equals(context.player().getUUID())
                            && !encounter.getGmUuidList().contains(context.player().getUUID())) return;
                    encounter.nextTurn();
                });

        // End encounter
        ServerPlayNetworking.registerGlobalReceiver(EndEncounterPayloadC2S.TYPE,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FRS.ENCOUNTER_STORAGE.get(uuid);
                    if (!encounter.getGmUuidList().contains(context.player().getUUID()) &&
                            !context.player().permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) return;
                    encounter.endEncounter();
                    PacketsS2C.sendEncounterEnd(encounter.getRecipients(), encounter.getEncounterUUID());
                });

        //Item usage
        ServerPlayNetworking.registerGlobalReceiver(ItemStackAttackPayloadC2S.TYPE,
                (payload, context) -> {
                    ItemStack stack = payload.stack();
                    if (stack.has(FrsDataComponents.WEAPON_FORMULA)) {
                        MutableComponent mutableText = RollingUtil.rollWeapon(stack, context.player());
                        WeaponMessageBuilder weaponMessageBuilder = new WeaponMessageBuilder(
                                context.player().getDisplayName(),
                                null,
                                stack.getStyledHoverName(),
                                mutableText,
                                payload.actionType(),
                                ChatChannels.ROLL,
                                ChatVolumes.SPEECH);
                        MessageSender.sendMessage(weaponMessageBuilder, context.server(), context.player());
                    }
                });


        //Item usage
        ServerPlayNetworking.registerGlobalReceiver(ItemStackTargetedAttackPayloadC2S.TYPE,
                (payload, context) -> {
                    ItemStack stack = payload.stack();
                    if (stack.has(FrsDataComponents.WEAPON_FORMULA)) {
                        Entity target = context.player().level().getEntity(payload.targetUuid());
                        MutableComponent mutableText = RollingUtil.rollWeapon(stack, context.player());
                        WeaponMessageBuilder weaponMessageBuilder = new WeaponMessageBuilder(
                                context.player().getDisplayName(),
                                target.getDisplayName(),
                                stack.getStyledHoverName(),
                                mutableText,
                                payload.actionType(),
                                ChatChannels.ROLL,
                                ChatVolumes.SPEECH);
                        MessageSender.sendMessage(weaponMessageBuilder, context.server(), context.player());
                    }
                });
    }

    /**
     * Converts an integer index to the corresponding ChatChannels enum value.
     *
     * @param index the channel index (2=GM, 3=OOC, 4=ACTION, default=COMMON)
     * @return the matching ChatChannels enum value
     */
    public static ChatChannels channelByIndex(int index) {
        return switch (index) {
            case 2 -> ChatChannels.GM;
            case 3 -> ChatChannels.OOC;
            case 4 -> ChatChannels.ACTION;
            default -> ChatChannels.COMMON;
        };
    }

    /**
     * Converts an integer index to the corresponding ChatVolume enum value.
     *
     * @param index the volume index (2=WHISPER, 3=QUIET, 4=IN_A_LOW_VOICE, 5=LOUD, 6=YELL, 7=SHOUT, 8=WORLD, 9=DIVINE_VOICE, 10=CUSTOM, default=SPEECH)
     * @return the matching ChatVolume enum value
     */
    public static ChatVolumes volumeByIndex(int index) {
        return switch (index) {
            case 2 -> ChatVolumes.WHISPER;
            case 3 -> ChatVolumes.QUIET;
            case 4 -> ChatVolumes.IN_A_LOW_VOICE;
            case 5 -> ChatVolumes.LOUD;
            case 6 -> ChatVolumes.YELL;
            case 7 -> ChatVolumes.SHOUT;
            case 8 -> ChatVolumes.WORLD;
            case 9 -> ChatVolumes.DIVINE_VOICE;
            case 10 -> ChatVolumes.CUSTOM;
            default -> ChatVolumes.SPEECH;
        };
    }
}