package ru.toxic_dev.network.common;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import ru.toxic_dev.FrsMain;
import ru.toxic_dev.chat.*;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolumes;
import ru.toxic_dev.chat.message_templates.AbilityMessage;
import ru.toxic_dev.chat.message_templates.RollMessage;
import ru.toxic_dev.chat.message_templates.WeaponMessage;
import ru.toxic_dev.data_components.DataComponents;
import ru.toxic_dev.data_components.ItemAbilityComponent;
import ru.toxic_dev.network.common.payloads.client.*;
import ru.toxic_dev.ttrpg.ActionTypes;
import ru.toxic_dev.ttrpg.abilities.Ability;
import ru.toxic_dev.ttrpg.attributes.*;
import ru.toxic_dev.ttrpg.encounter.*;
import ru.toxic_dev.utils.DiceResultPairUtil;
import ru.toxic_dev.utils.EncounterUtil;
import ru.toxic_dev.utils.RollingUtil;
import ru.toxic_dev.utils.ServerControlUtil;
import ru.toxic_dev.utils.accessors.EntityFieldsAccessorUtil;
import ru.toxic_dev.utils.accessors.PlayerFieldsAccessorUtil;

import javax.naming.ldap.Control;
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

        /*
        CHAT ZONE
         */

        // Chat message handler
        ServerPlayNetworking.registerGlobalReceiver(ChatMessagePayloadC2S.TYPE,
                (payload, context) -> {
                    ServerPlayer player = context.player();
                    Component effectiveDisplayName = ServerControlUtil.getEffectiveDisplayName(player);
                    String playerName = effectiveDisplayName.getString();
                    String message = payload.content();
                    ChatChannels channel = payload.channel();
                    ChatVolumes volume = payload.volume();
                    ChatMessageBuilder chatMessageBuilder = new ChatMessageBuilder(playerName, message, channel, volume);
                    MessageSender.sendMessage(chatMessageBuilder, context.server(), player);
                });

        // Stat roll handler
        ServerPlayNetworking.registerGlobalReceiver(RollStatPayloadC2S.TYPE,
                (payload, context) -> {
                    StrictStats stat = payload.stat();
                    ServerPlayer player = context.player();

                    Component effectiveDisplayName = ServerControlUtil.getEffectiveDisplayName(player);
                    MutableComponent diceResult = RollingUtil.rollStat(stat, player).getTextResult();
                    MutableComponent rolledStat = Component.translatable("frs.text.chat_stat_" + stat.getName());
                    MutableComponent message = Component.empty();
                    message.append(Component.translatable("frs.text.chat_stat_check").withStyle(ChatFormatting.GOLD))
                            .append(rolledStat.withStyle(ChatFormatting.DARK_AQUA)).append(diceResult);
                    RollMessage rollMessageBuilder = new RollMessage(
                        effectiveDisplayName,
                        message,
                        ChatChannels.ROLL,
                        ChatVolumes.LOUD
                    );
                    MessageSender.sendMessage(rollMessageBuilder, context.server(), player);
                });

        /*
        ENTITY ZONE
         */

        // Assign attributes to entity
        ServerPlayNetworking.registerGlobalReceiver(AssignAttributesToEntityPayloadC2S.TYPE,
                (payload, context) -> {
                    UUID entityUUID = payload.entity();
                    AttributesContainer attributes = payload.container();

                    ServerPlayer player = context.player();
                    ServerLevel level = player.level();

                    context.server().execute(() -> {
                        Entity entity = level.getEntity(entityUUID);
                        if (!(entity instanceof LivingEntity)) return;
                        EntityFieldsAccessorUtil.assignStatsToEntity((LivingEntity) entity, attributes);
                    });
                });

        ServerPlayNetworking.registerGlobalReceiver(RequestEntityAttributesPayloadC2S.TYPE,
                (payload, context) -> {
                    UUID entityUUID = payload.entity();

                    ServerPlayer player = context.player();
                    ServerLevel level = player.level();

                    context.server().execute(() -> {
                        Entity entity = level.getEntity(entityUUID);
                        if (!(entity instanceof LivingEntity)) return;
                        AttributesContainer attributes = EntityFieldsAccessorUtil.getAttributes((LivingEntity) entity);
                        ArrayList<Ability> abilities = EntityFieldsAccessorUtil.getAbilities((LivingEntity) entity);
                        PacketsS2C.sendEntityAttributes(attributes, abilities, entityUUID, player);
                    });
                });

        /*
        ENCOUNTER ZONE
         */

        // Draw up entity list - get nearby entities to add to encounter
        ServerPlayNetworking.registerGlobalReceiver(DrawUpEntityListPayloadC2S.TYPE, (payload, context) -> {
            UUID encounterUUID = payload.encounterUUID();
            EncounterServer encounter = FrsMain.ENCOUNTER_STORAGE.get(encounterUUID);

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
                    EncounterServer encounter = FrsMain.ENCOUNTER_STORAGE.get(encounterUUID);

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
                    EncounterServer encounter = FrsMain.ENCOUNTER_STORAGE.get(uuid);

                    if (!encounter.getGmUuidList().contains(context.player().getUUID())) return;

                    List<UUID> entitiesUuidsList = payload.entityUuidsList();
                    ArrayList<EncounterEntityImage> images = new ArrayList<>();

                    for (UUID entitieUuid : entitiesUuidsList) {
                        Entity entity = context.player().level().getEntity(entitieUuid);
                        if (entity instanceof ServerPlayer) {
                            EncounterData encounterData = PlayerFieldsAccessorUtil.getAttributes((ServerPlayer) entity).getEncounterData();
                            if (encounterData.getEncounter() == null) {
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
                        FrsMain.ENCOUNTER_STORAGE.put(uuid, encounter);
                        PacketsS2C.sendEncounterContent(
                                encounter,
                                encounter.getRecipients());
                    }
                });

        // Queue entity forward in turn order
        ServerPlayNetworking.registerGlobalReceiver(QueueForwardEncounterEntityPayloadC2S.TYPE,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FrsMain.ENCOUNTER_STORAGE.get(uuid);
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
                    EncounterServer encounter = FrsMain.ENCOUNTER_STORAGE.get(uuid);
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
                    EncounterServer encounter = FrsMain.ENCOUNTER_STORAGE.get(uuid);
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
                    EncounterServer encounter = FrsMain.ENCOUNTER_STORAGE.get(uuid);
                    if (!encounter.getGmUuidList().contains(context.player().getUUID())) return;
                    encounter.startEncounter();
                    PacketsS2C.sendEncounterStart(encounter.getRecipients(), uuid);
                });

        // Request initiative rolls
        ServerPlayNetworking.registerGlobalReceiver(RequestInitiativeRollPayloadC2S.TYPE,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FrsMain.ENCOUNTER_STORAGE.get(uuid);
                    if (!encounter.getGmUuidList().contains(context.player().getUUID())) return;
                    encounter.startInitiativePhase();
                    // Send initiative roll request to all participants
                    for (EncounterEntityImage image : encounter.getEncounterEntitiesImages()) {
                        if (image.entityType.equals(EncounterEntityTypes.PLAYER)) {
                            ServerPlayer player = context.server().getPlayerList().getPlayer(image.getEntityUuid());
                            if (player != null) {
                                PacketsS2C.sendEncounterEvent(
                                        player,
                                        encounter.getEncounterUUID(),
                                        context.player().getUUID(),
                                        image.getEntityUuid(),
                                        "Инициатива",
                                        ru.toxic_dev.ttrpg.encounter.EncounterEventType.INITIATIVE
                                );
                            }
                        } else {
                            DiceResultPairUtil pair = RollingUtil.rollInitiative((LivingEntity) context.player().level().getEntity(image.getEntityUuid()));
                            int initiativeValue = pair.getResultNumber();
                            if (encounter.getCurrentState() == EncounterState.WAITING_FOR_INITIATIVE) {
                                encounter.recordInitiativeRoll(image.getEntityUuid(), initiativeValue);
                                MutableComponent message = Component.translatable("frs.text.roll.initiative_roll_message", initiativeValue);

                                RollMessage rollMessageBuilder = new RollMessage(
                                        Component.literal(image.getEntityName()),
                                        message,
                                        ChatChannels.ROLL,
                                        ChatVolumes.LOUD
                                );
                                MessageSender.sendMessage(rollMessageBuilder, context.server(), context.player());

                                // Send initiative results to all GMs
                                for (UUID gmUuid : encounter.getGmUuidList()) {
                                    ServerPlayer gm = context.server().getPlayerList().getPlayer(gmUuid);
                                    if (gm != null) {
                                        PacketsS2C.sendInitiativeRollResult(gm, payload.encounterUUID(), encounter.getInitiativeRolls());
                                    }
                                }
                            }
                        }
                    }
                });

        // Initiative roll response
        ServerPlayNetworking.registerGlobalReceiver(InitiativeRollResponsePayloadC2S.TYPE,
                (payload, context) -> {
                    UUID encounterUuid = payload.encounterUUID();
                    UUID playerUuid = payload.playerUuid();
                    DiceResultPairUtil pair = RollingUtil.rollInitiative(context.player());
                    int initiativeValue = pair.getResultNumber();

                    EncounterServer encounter = FrsMain.ENCOUNTER_STORAGE.get(encounterUuid);
                    if (encounter != null && encounter.getCurrentState() == EncounterState.WAITING_FOR_INITIATIVE) {
                        encounter.recordInitiativeRoll(playerUuid, initiativeValue);


                        Component effectiveDisplayName = ServerControlUtil.getEffectiveDisplayName(context.player());
                        MutableComponent message = Component.translatable("frs.text.roll.initiative_roll_message", initiativeValue);

                        RollMessage rollMessageBuilder = new RollMessage(
                                effectiveDisplayName,
                                message,
                                ChatChannels.ROLL,
                                ChatVolumes.LOUD
                        );
                        MessageSender.sendMessage(rollMessageBuilder, context.server(), context.player());

                        // Send initiative results to all GMs
                        for (UUID gmUuid : encounter.getGmUuidList()) {
                            ServerPlayer gm = context.server().getPlayerList().getPlayer(gmUuid);
                            if (gm != null) {
                                PacketsS2C.sendInitiativeRollResult(gm, encounterUuid, encounter.getInitiativeRolls());
                            }
                        }
                    }
                });

        // Sort by initiative
        ServerPlayNetworking.registerGlobalReceiver(SortByInitiativePayloadC2S.TYPE,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FrsMain.ENCOUNTER_STORAGE.get(uuid);
                    if (!encounter.getGmUuidList().contains(context.player().getUUID())) return;
                    encounter.sortByInitiative();
                    PacketsS2C.sendEncounterContent(encounter, encounter.getRecipients());
                });

        // Request initiative roll for selected entities
        ServerPlayNetworking.registerGlobalReceiver(RequestSelectedInitiativeRollPayloadC2S.TYPE,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FrsMain.ENCOUNTER_STORAGE.get(uuid);
                    if (!encounter.getGmUuidList().contains(context.player().getUUID())) return;
                    encounter.changeState(EncounterState.WAITING_FOR_INITIATIVE);

                    List<EncounterEntityImage> images = payload.selectedEntityUuids().stream()
                            .map(entityUuid -> encounter.getEncounterEntitiesImages().stream()
                                    .filter(e -> e.getEntityUuid().equals(entityUuid))
                                    .findFirst()
                                    .orElse(null))
                            .filter(Objects::nonNull)
                            .toList();

                    for (EncounterEntityImage image : images) {
                        encounter.addPendingRoll(image.getEntityUuid());
                    }

                    for (EncounterEntityImage image : images) {
                        if (image.entityType.equals(EncounterEntityTypes.PLAYER)) {
                            ServerPlayer player = context.server().getPlayerList().getPlayer(image.getEntityUuid());
                            if (player != null) {
                                PacketsS2C.sendEncounterEvent(
                                        player,
                                        encounter.getEncounterUUID(),
                                        context.player().getUUID(),
                                        image.getEntityUuid(),
                                        "Инициатива",
                                        ru.toxic_dev.ttrpg.encounter.EncounterEventType.INITIATIVE
                                );
                            }
                        } else {
                            DiceResultPairUtil pair = RollingUtil.rollInitiative((LivingEntity) context.player().level().getEntity(image.getEntityUuid()));
                            int initiativeValue = pair.getResultNumber();
                            encounter.recordInitiativeRoll(image.getEntityUuid(), initiativeValue);
                            MutableComponent message = Component.translatable("frs.text.roll.initiative_roll_message", initiativeValue);

                            RollMessage rollMessageBuilder = new RollMessage(
                                    Component.literal(image.getEntityName()),
                                    message,
                                    ChatChannels.ROLL,
                                    ChatVolumes.LOUD
                            );
                            MessageSender.sendMessage(rollMessageBuilder, context.server(), context.player());

                            // Send initiative results to all GMs
                            for (UUID gmUuid : encounter.getGmUuidList()) {
                                ServerPlayer gm = context.server().getPlayerList().getPlayer(gmUuid);
                                if (gm != null) {
                                    PacketsS2C.sendInitiativeRollResult(gm, payload.encounterUUID(), encounter.getInitiativeRolls());
                                }
                            }
                        }
                    }
                });

        // Next turn in encounter
        ServerPlayNetworking.registerGlobalReceiver(NextTurnEncounterPayloadC2S.TYPE,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FrsMain.ENCOUNTER_STORAGE.get(uuid);
                    if (!encounter.whoseTurnItIs().equals(context.player().getUUID())
                            && !encounter.getGmUuidList().contains(context.player().getUUID())) return;
                    encounter.nextTurn();
                });

        // End encounter
        ServerPlayNetworking.registerGlobalReceiver(EndEncounterPayloadC2S.TYPE,
                (payload, context) -> {
                    UUID uuid = payload.encounterUUID();
                    EncounterServer encounter = FrsMain.ENCOUNTER_STORAGE.get(uuid);
                    if (!encounter.getGmUuidList().contains(context.player().getUUID()) &&
                            !context.player().permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) return;
                    encounter.endEncounter();
                    PacketsS2C.sendEncounterEnd(encounter.getRecipients(), encounter.getEncounterUUID());
                });

        //Item usage
        ServerPlayNetworking.registerGlobalReceiver(ItemStackAttackPayloadC2S.TYPE,
                (payload, context) -> {
                    handleItemUsage(context.server(), context.player(), payload.stack(), null, payload.actionType());
                });

        //Item targeted usage
        ServerPlayNetworking.registerGlobalReceiver(ItemStackTargetedAttackPayloadC2S.TYPE,
                (payload, context) -> {
                    Entity target = context.player().level().getEntity(payload.targetUuid());
                    handleItemUsage(context.server(), context.player(), payload.stack(), target, payload.actionType());
                });

        //Item ability usage
        ServerPlayNetworking.registerGlobalReceiver(ItemStackAbilityPayloadC2S.TYPE,
                (payload, context) -> {
                    handleAbilityUsage(context.server(), context.player(), payload.stack());
                });

        //Item ability targeted usage
        ServerPlayNetworking.registerGlobalReceiver(ItemStackTargetedAbilityPayloadC2S.TYPE,
                (payload, context) -> {
                    Entity target = context.player().level().getEntity(payload.targetUuid());
                    handleAbilityUsage(context.server(), context.player(), payload.stack(), target);
                });

        //Ability usage
        ServerPlayNetworking.registerGlobalReceiver(AbilityUsagePayloadC2S.TYPE,
                (payload, context) -> {
                    handleAbilityUsage(context.server(), context.player(), payload.ability());
                });

        //Ability targeted usage
        ServerPlayNetworking.registerGlobalReceiver(TargetedAbilityUsagePayloadC2S.TYPE,
                (payload, context) -> {
                    Entity target = context.player().level().getEntity(payload.targetUuid());
                    handleAbilityUsage(context.server(), context.player(), payload.ability(), target);
                });

        //Loading ability in item
        ServerPlayNetworking.registerGlobalReceiver(LoadAbilityPayloadC2S.TYPE,
                (payload, context) -> {
                    if (PlayerFieldsAccessorUtil.getAbilities(context.player()).contains(payload.ability())) {
                        context.player().getMainHandItem().set(DataComponents.ITEM_ABILITY, new ItemAbilityComponent(payload.ability()));
                        //TODO заменить на транслетабл и какие-то информативные сообщения
                        context.player().sendSystemMessage(Component.literal("Ты прав").withStyle(ChatFormatting.RED));
                    } else {
                        context.player().sendSystemMessage(Component.literal("Ты не прав").withStyle(ChatFormatting.RED));
                    }
                });

        // Encounter event response handler - processes player's response to encounter event notification
        ServerPlayNetworking.registerGlobalReceiver(EncounterEventResponsePayloadC2S.TYPE,
                (payload, context) -> {
                    UUID encounterUuid = payload.encounterUuid();
                    EncounterServer encounter = FrsMain.ENCOUNTER_STORAGE.get(encounterUuid);

                    if (encounter != null && encounter.hasPendingAttack()) {
                        UUID sourceUuid = payload.sourceUuid();
                        UUID targetUuid = payload.targetUuid();
                        if (encounter.getPendingAttackAttacker().equals(sourceUuid) &&
                            encounter.getPendingAttackTargets().contains(targetUuid)) {

                            LivingEntity source = (LivingEntity) context.player().level().getEntity(sourceUuid);
                            LivingEntity target = (LivingEntity) context.player().level().getEntity(targetUuid);

                            if (source != null && target != null) {
                                if (payload.doAction()) {
                                    encounter.processAttackWithDefence(source, target);
                                } else {
                                    encounter.processAttackWithoutDefence(source, target);
                                }

                                List<UUID> remainingTargets = encounter.getPendingAttackTargets().stream()
                                        .filter(uuid -> !uuid.equals(targetUuid))
                                        .toList();

                                if (remainingTargets.isEmpty()) {
                                    encounter.clearPendingAttack();
                                } else {
                                    if (encounter.isWeaponAttack()) {
                                        encounter.setPendingAttack(sourceUuid, remainingTargets, encounter.getPendingAttackWeapon());
                                    } else {
                                        encounter.setPendingAttack(sourceUuid, remainingTargets, encounter.getPendingAttackAbility());
                                    }
                                }
                            }
                        }
                    }
                });
    }

    private static void handleItemUsage(MinecraftServer server, ServerPlayer player, ItemStack stack, Entity target, ActionTypes actionType) {
        EncounterData encounterData = PlayerFieldsAccessorUtil.getAttributes(player).getEncounterData();
        boolean isInEncounter = encounterData != null && encounterData.getEncounter() != null;

        if (!stack.has(DataComponents.WEAPON_DATA)) {
            return;
        }

        Component effectiveDisplayName = ServerControlUtil.getEffectiveDisplayName(player);
        Component targetDisplayName = target != null ? target.getDisplayName() : null;
        MutableComponent rollResult = RollingUtil.rollWeaponDamage(stack, player).getTextResult();
        WeaponMessage messageBuilder = new WeaponMessage(
                effectiveDisplayName,
                targetDisplayName,
                stack.getStyledHoverName(),
                rollResult,
                actionType,
                ChatChannels.ROLL,
                ChatVolumes.SPEECH
        );

        if (!isInEncounter) {
            MessageSender.sendMessage(messageBuilder, server, player);
            return;
        }

        EncounterServer encounter = FrsMain.ENCOUNTER_STORAGE.get(encounterData.getEncounter());
        if (encounter == null) {
            AttributesManager.removePlayerFromEncounter(player, encounterData.getEncounter());
            MessageSender.sendMessage(messageBuilder, server, player);
        } else if (encounter.primaryAction(ServerControlUtil.getEffectiveEntity(player))) {
            if (target instanceof ServerPlayer targetPlayer) {
                List<UUID> targets = List.of(targetPlayer.getUUID());
                encounter.setPendingAttack(player.getUUID(), targets, stack);
                PacketsS2C.sendEncounterEvent(
                        targetPlayer,
                        encounter.getEncounterUUID(),
                        player.getUUID(),
                        targetPlayer.getUUID(),
                        effectiveDisplayName.getString(),
                        EncounterEventType.ATTACK
                );
                return;
            }
            MessageSender.sendMessage(messageBuilder, server, player);
        } else {
            player.sendSystemMessage(Component.translatable("frs.text.action.denied").withStyle(ChatFormatting.RED));
        }
    }

    public static void handleAbilityUsage(MinecraftServer server, ServerPlayer player, Ability ability) {
        handleAbilityUsage(server, player, ability, null);
    }

    public static void handleAbilityUsage(MinecraftServer server, ServerPlayer player, ItemStack stack) {
        handleAbilityUsage(server, player, stack.get(DataComponents.ITEM_ABILITY).ability(), null);
    }

    public static void handleAbilityUsage(MinecraftServer server, ServerPlayer player, ItemStack stack, Entity target) {
        handleAbilityUsage(server, player, stack.get(DataComponents.ITEM_ABILITY).ability(), target);
    }

    public static void handleAbilityUsage(MinecraftServer server, ServerPlayer player, Ability ability, Entity target) {
        EncounterData encounterData = PlayerFieldsAccessorUtil.getAttributes(player).getEncounterData();
        boolean isInEncounter = encounterData != null && encounterData.getEncounter() != null;

        Component effectiveDisplayName = ServerControlUtil.getEffectiveDisplayName(player);
        Component targetDisplayName = target != null ? target.getDisplayName() : null;
        DiceResultPairUtil rollResult = RollingUtil.rollAbility(ability, player);
        AbilityMessage messageBuilder = new AbilityMessage(
                effectiveDisplayName,
                targetDisplayName,
                Component.literal(ability.name()).withStyle(ChatFormatting.AQUA),
                rollResult.getTextResult(),
                ChatChannels.ROLL,
                ChatVolumes.SPEECH
        );

        if (!isInEncounter) {
            MessageSender.sendMessage(messageBuilder, server, player);
            return;
        }

        EncounterServer encounter = FrsMain.ENCOUNTER_STORAGE.get(encounterData.getEncounter());
        if (encounter == null) {
            AttributesManager.removePlayerFromEncounter(player, encounterData.getEncounter());
            MessageSender.sendMessage(messageBuilder, server, player);
        } else if (encounter.primaryAction(player)) {
            // Send encounter event notification if target is a player
            if (target instanceof ServerPlayer targetPlayer) {
                List<UUID> targets = List.of(targetPlayer.getUUID());
                encounter.setPendingAttack(player.getUUID(), targets, ability);
                PacketsS2C.sendEncounterEvent(
                        targetPlayer,
                        encounter.getEncounterUUID(),
                        player.getUUID(),
                        targetPlayer.getUUID(),
                        effectiveDisplayName.getString(),
                        EncounterEventType.ATTACK
                );
                // Don't send the roll message yet - wait for player response
                return;
            }
            MessageSender.sendMessage(messageBuilder, server, player);
        } else {
            player.sendSystemMessage(Component.translatable("frs.text.action.denied").withStyle(ChatFormatting.RED));
        }
    }
}