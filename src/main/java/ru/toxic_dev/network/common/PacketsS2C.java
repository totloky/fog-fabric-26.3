package ru.toxic_dev.network.common;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import ru.toxic_dev.network.common.payloads.client.*;
import ru.toxic_dev.network.common.payloads.server.*;
import ru.toxic_dev.network.common.payloads.server.EncounterEventPayloadS2C;
import ru.toxic_dev.network.common.payloads.client.EncounterEventResponsePayloadC2S;
import ru.toxic_dev.ttrpg.abilities.Ability;
import ru.toxic_dev.ttrpg.attributes.AttributesContainer;
import ru.toxic_dev.ttrpg.attributes.BoundedStats;
import ru.toxic_dev.ttrpg.attributes.StrictStats;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;
import ru.toxic_dev.ttrpg.encounter.EncounterEventType;
import ru.toxic_dev.ttrpg.encounter.EncounterServer;
import ru.toxic_dev.ttrpg.encounter.EncounterState;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Utility class for sending server-to-client packets.
 * Handles all S2C packet creation and transmission for encounters, attributes, and player data.
 */
public class PacketsS2C {

    /**
     * Sends an encounter start notification to the specified players.
     *
     * @param playersList the list of players to notify
     * @param encounterUUID the UUID of the encounter that started
     */
    public static void sendEncounterStart(List<ServerPlayer> playersList, UUID encounterUUID) {
        EncounterStartPayloadS2C payload = new EncounterStartPayloadS2C(encounterUUID);

        for (ServerPlayer p : playersList) {
            ServerPlayNetworking.send(p, payload);
        }
    }

    public static void sendEncounterStart(ServerPlayer player, UUID encounterUUID) {
        EncounterStartPayloadS2C payload = new EncounterStartPayloadS2C(encounterUUID);
        ServerPlayNetworking.send(player, payload);
    }

    /**
     * Sends a queue forward notification to the specified players.
     *
     * @param playersList the list of players to notify
     * @param encounterUUID the UUID of the encounter
     * @param entityUuid the UUID of the entity being moved forward
     */
    public static void sendQueueForward(List<ServerPlayer> playersList, UUID encounterUUID, UUID entityUuid) {
        QueueForwardEncounterEntityS2C payload = new QueueForwardEncounterEntityS2C(encounterUUID, entityUuid);

        for (ServerPlayer p : playersList) {
            ServerPlayNetworking.send(p, payload);
        }
    }

    /**
     * Sends a queue backward notification to the specified players.
     *
     * @param playersList the list of players to notify
     * @param encounterUUID the UUID of the encounter
     * @param entityUuid the UUID of the entity being moved backward
     */
    public static void sendQueueBackward(List<ServerPlayer> playersList, UUID encounterUUID, UUID entityUuid) {
        QueueBackwardEncounterEntityS2C payload = new QueueBackwardEncounterEntityS2C(encounterUUID, entityUuid);

        for (ServerPlayer p : playersList) {
            ServerPlayNetworking.send(p, payload);
        }
    }

    /**
     * Sends an encounter end notification to the specified players.
     *
     * @param playersList the list of players to notify
     * @param encounterUUID the UUID of the encounter that ended
     */
    public static void sendEncounterEnd(List<ServerPlayer> playersList, UUID encounterUUID) {
        EncounterEndPayloadS2C payload = new EncounterEndPayloadS2C(encounterUUID);
        for (ServerPlayer p : playersList) {
            ServerPlayNetworking.send(p, payload);
        }
    }

    public static void sendEncounterEnd(ServerPlayer player, UUID encounterUUID) {
        EncounterEndPayloadS2C payload = new EncounterEndPayloadS2C(encounterUUID);
        ServerPlayNetworking.send(player, payload);
    }

    /**
     * Sends a list of entity images to a specific player.
     *
     * @param images the list of EncounterEntityImage objects to send
     * @param response the player to receive the packet
     */
    public static void sendEntityList(List<EncounterEntityImage> images, ServerPlayer response) {
        EncounterEntityListPayloadS2C payload = new EncounterEntityListPayloadS2C(images);
        ServerPlayNetworking.send(response, payload);
    }

    /**
     * Sends encounter content (entity images, GM UUIDs, and progress status) to all recipients.
     * Also includes online gamemasters who may not be in the recipient list.
     *
     * @param encounterServer the encounter server instance
     * @param recipients the list of players to receive the content
     */
    public static void sendEncounterContent(EncounterServer encounterServer, List<ServerPlayer> recipients) {
        List<EncounterEntityImage> images = encounterServer.getEncounterEntitiesImages();
        List<UUID> gmUuids = encounterServer.getGmUuidList();
        EncounterContentPayloadS2C payload = new EncounterContentPayloadS2C(encounterServer.getEncounterUUID(), gmUuids, images, encounterServer.inProgress, encounterServer.getCurrentState());

        List<ServerPlayer> recipientsGamemasters = encounterServer.server.getPlayerList().getPlayers().stream()
                .filter(player -> player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER) &&
                        !recipients.contains(player))
                .toList();

        recipients.addAll(recipientsGamemasters);

        for (Entity entity : recipients) {
            if (entity instanceof ServerPlayer player) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }

    /**
     * Sends encounter content to a single player.
     *
     * @param encounterServer the encounter server instance
     * @param player the player to receive the content
     */
    public static void sendEncounterContent(EncounterServer encounterServer, ServerPlayer player) {
        List<EncounterEntityImage> images = encounterServer.getEncounterEntitiesImages();
        List<UUID> gmUuids = encounterServer.getGmUuidList();
        EncounterContentPayloadS2C payload = new EncounterContentPayloadS2C(encounterServer.getEncounterUUID(), gmUuids, images, encounterServer.inProgress, encounterServer.getCurrentState());
        ServerPlayNetworking.send(player, payload);
    }

    /**
     * Sends a player's FRS attributes container to the client.
     *
     * @param container the FrsAttributesContainer to send
     * @param player the player to receive the packet
     */
    public static void sendPlayerContainer(AttributesContainer container, ServerPlayer player) {
        PlayerAttributesPayloadS2C payload = new PlayerAttributesPayloadS2C(container);
        ServerPlayNetworking.send(player, payload);
    }

    public static void sendPlayerAbilities(ArrayList<Ability> abilities, ServerPlayer player) {
        PlayerAbilitiesPayloadS2C payload = new PlayerAbilitiesPayloadS2C(abilities);
        ServerPlayNetworking.send(player, payload);
    }

    public static void sendBoundedStat(AttributesContainer container, ServerPlayer player, BoundedStats stat) {
        PlayerBoundedAttributePayloadS2C payload = new PlayerBoundedAttributePayloadS2C(stat, container.getBoundedStatValue(stat));
        ServerPlayNetworking.send(player, payload);
    }

    public static void sendMovementPoints(ServerPlayer player, int movementPoints) {
        MovementPointsPayloadS2C payload = new MovementPointsPayloadS2C(movementPoints);
        ServerPlayNetworking.send(player, payload);
    }

    public static void sendActions(ServerPlayer player, float actions) {
        ActionPointsPayloadS2C payload = new ActionPointsPayloadS2C(actions);
        ServerPlayNetworking.send(player, payload);
    }

    public static void sendStrictStat(AttributesContainer container, ServerPlayer player, StrictStats stat) {
        PlayerStrictAttributePayloadS2C payload = new PlayerStrictAttributePayloadS2C(stat, container.getStrictStatValue(stat));
        ServerPlayNetworking.send(player, payload);
    }

    /**
     * Sends entity attributes and abilities to a player (for GM riding functionality).
     *
     * @param attributes the attributes container of the entity
     * @param abilities the abilities list of the entity
     * @param entityUuid the UUID of the entity
     * @param player the player to receive the packet
     */
    public static void sendEntityAttributes(AttributesContainer attributes, ArrayList<Ability> abilities, UUID entityUuid, ServerPlayer player) {
        EntityAttributesPayloadS2C payload = new EntityAttributesPayloadS2C(entityUuid, attributes, abilities);
        ServerPlayNetworking.send(player, payload);
    }

    /**
     * Sends the player's permission role level to the client.
     * Maps permission levels to numeric values: 4=OWNERS, 3=ADMINS, 2=GAMEMASTERS, 1=MODERATORS, 0=default.
     *
     * @param player the player to receive the role packet
     */
    public static void sendPlayerRole(ServerPlayer player) {
        int permissionLevel;
        if (player.permissions().hasPermission(Permissions.COMMANDS_OWNER)) {
            permissionLevel = 4;
        } else if (player.permissions().hasPermission(Permissions.COMMANDS_ADMIN)) {
            permissionLevel = 3;
        } else if (player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            permissionLevel = 2;
        } else if (player.permissions().hasPermission(Permissions.COMMANDS_MODERATOR)) {
            permissionLevel = 1;
        } else {
            permissionLevel = 0;
        }

        PlayerRolePayloadS2C payload = new PlayerRolePayloadS2C(permissionLevel);
        ServerPlayNetworking.send(player, payload);
    }

    /**
     * Sends an encounter event notification to the target player.
     *
     * @param targetPlayer the player receiving the event notification
     * @param encounterUuid the UUID of the encounter
     * @param sourceUuid the UUID of the entity triggering the event
     * @param sourceName the name of the entity triggering the event
     * @param eventType the type of encounter event (ATTACK, INITIATIVE, etc.)
     */
    public static void sendEncounterEvent(ServerPlayer targetPlayer, UUID encounterUuid, UUID sourceUuid, UUID targetUuid,
                                         String sourceName, EncounterEventType eventType) {
        EncounterEventPayloadS2C payload = new EncounterEventPayloadS2C(
                encounterUuid, sourceUuid, targetUuid, sourceName, eventType
        );
        ServerPlayNetworking.send(targetPlayer, payload);
    }

    /**
     * Sends initiative roll results to the GM.
     *
     * @param gm the GM player receiving the results
     * @param encounterUuid the UUID of the encounter
     * @param initiativeRolls a map of entity UUIDs to their initiative values
     */
    public static void sendInitiativeRollResult(ServerPlayer gm, UUID encounterUuid, java.util.Map<UUID, Integer> initiativeRolls) {
        InitiativeRollResultPayloadS2C payload = new InitiativeRollResultPayloadS2C(encounterUuid, initiativeRolls);
        ServerPlayNetworking.send(gm, payload);
    }

    public static void sendEncounterState(List<ServerPlayer> recipients, UUID encounterUuid, EncounterState state) {
        EncounterStatePayloadS2C payload = new EncounterStatePayloadS2C(encounterUuid, state);
        for (ServerPlayer p : recipients) {
            ServerPlayNetworking.send(p, payload);
        }
    }

    /**
     * Registers all server-to-client and client-to-server payload types with Fabric API.
     * Must be called during mod initialization.
     */
    public static void registerPayloadsS() {
        // S2C (Server to Client) payloads
        PayloadTypeRegistry.clientboundPlay().register(EncounterContentPayloadS2C.TYPE, EncounterContentPayloadS2C.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(EncounterEndPayloadS2C.TYPE, EncounterEndPayloadS2C.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(EncounterEntityListPayloadS2C.TYPE, EncounterEntityListPayloadS2C.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(EncounterStartPayloadS2C.TYPE, EncounterStartPayloadS2C.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PlayerAttributesPayloadS2C.TYPE, PlayerAttributesPayloadS2C.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(QueueForwardEncounterEntityS2C.TYPE, QueueForwardEncounterEntityS2C.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(QueueBackwardEncounterEntityS2C.TYPE, QueueBackwardEncounterEntityS2C.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PlayerRolePayloadS2C.TYPE, PlayerRolePayloadS2C.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PlayerStrictAttributePayloadS2C.TYPE, PlayerStrictAttributePayloadS2C.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PlayerBoundedAttributePayloadS2C.TYPE, PlayerBoundedAttributePayloadS2C.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PlayerAbilitiesPayloadS2C.TYPE, PlayerAbilitiesPayloadS2C.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MovementPointsPayloadS2C.TYPE, MovementPointsPayloadS2C.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ActionPointsPayloadS2C.TYPE, ActionPointsPayloadS2C.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(EntityAttributesPayloadS2C.TYPE, EntityAttributesPayloadS2C.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(EncounterEventPayloadS2C.TYPE, EncounterEventPayloadS2C.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(InitiativeRollResultPayloadS2C.TYPE, InitiativeRollResultPayloadS2C.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(EncounterStatePayloadS2C.TYPE, EncounterStatePayloadS2C.STREAM_CODEC);

        // C2S (Client to Server) payloads
        PayloadTypeRegistry.serverboundPlay().register(AddEntitiesToEncounterPayloadC2S.TYPE, AddEntitiesToEncounterPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ChatMessagePayloadC2S.TYPE, ChatMessagePayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(CreateEncounterPayloadC2S.TYPE, CreateEncounterPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(DrawUpEncounterListPayloadC2S.TYPE, DrawUpEncounterListPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(DrawUpEntityListPayloadC2S.TYPE, DrawUpEntityListPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(EndEncounterPayloadC2S.TYPE, EndEncounterPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(NextTurnEncounterPayloadC2S.TYPE, NextTurnEncounterPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RollStatPayloadC2S.TYPE, RollStatPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(StartEncounterPayloadC2S.TYPE, StartEncounterPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(QueueForwardEncounterEntityPayloadC2S.TYPE, QueueForwardEncounterEntityPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(QueueBackwardEncounterEntityPayloadC2S.TYPE, QueueBackwardEncounterEntityPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RemoveEncounterEntitiesPayloadC2S.TYPE, RemoveEncounterEntitiesPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ItemStackAttackPayloadC2S.TYPE, ItemStackAttackPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ItemStackTargetedAttackPayloadC2S.TYPE, ItemStackTargetedAttackPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(AbilityUsagePayloadC2S.TYPE, AbilityUsagePayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ItemStackAbilityPayloadC2S.TYPE, ItemStackAbilityPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ItemStackTargetedAbilityPayloadC2S.TYPE, ItemStackTargetedAbilityPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(TargetedAbilityUsagePayloadC2S.TYPE, TargetedAbilityUsagePayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(LoadAbilityPayloadC2S.TYPE, LoadAbilityPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(AssignAttributesToEntityPayloadC2S.TYPE, AssignAttributesToEntityPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RequestEntityAttributesPayloadC2S.TYPE, RequestEntityAttributesPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(EncounterEventResponsePayloadC2S.TYPE, EncounterEventResponsePayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RequestInitiativeRollPayloadC2S.TYPE, RequestInitiativeRollPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(InitiativeRollResponsePayloadC2S.TYPE, InitiativeRollResponsePayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SortByInitiativePayloadC2S.TYPE, SortByInitiativePayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RequestSelectedInitiativeRollPayloadC2S.TYPE, RequestSelectedInitiativeRollPayloadC2S.STREAM_CODEC);
    }
}