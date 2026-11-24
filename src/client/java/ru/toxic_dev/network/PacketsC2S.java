package ru.toxic_dev.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import ru.toxic_dev.network.common.payloads.client.*;
import ru.toxic_dev.network.common.payloads.client.EncounterEventResponsePayloadC2S;
import ru.toxic_dev.network.common.payloads.client.RequestSelectedInitiativeRollPayloadC2S;
import ru.toxic_dev.ttrpg.ActionTypes;
import ru.toxic_dev.ttrpg.abilities.Ability;
import ru.toxic_dev.ttrpg.attributes.AttributesContainer;
import ru.toxic_dev.ttrpg.attributes.StrictStats;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;

import java.util.*;

import static ru.toxic_dev.FrsClient.CLIENT_CHAT_MANAGER;

/**
 * Utility class for sending client-to-server packets.
 * Provides methods for sending chat messages, stat rolls, and encounter management requests.
 */
public class PacketsC2S {

    /**
     * Sends a chat message to the server.
     *
     * @param player the player sending the message
     * @param content the message content
     */
    public static void sendChatMessageC2S(Player player, String content) {
        ChatMessagePayloadC2S payload = new ChatMessagePayloadC2S(
                player.getDisplayName().getString(), content,
                CLIENT_CHAT_MANAGER.getChatChannel(), CLIENT_CHAT_MANAGER.getChatVolume());

        ClientPlayNetworking.send(payload);
    }

    /**
     * Sends a stat roll request to the server.
     *
     * @param stat the stat to roll (PHYSIQUE, FLAIR, AGILITY, etc.)
     */
    public static void rollStatC2S(StrictStats stat) {
        RollStatPayloadC2S payload = new RollStatPayloadC2S(stat);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Requests to refresh the encounter list with nearby entities within the specified radius.
     *
     * @param encounterUuid the UUID of the encounter
     * @param radius the radius in blocks to search for entities
     */
    public static void drawUpEncounterListC2S(UUID encounterUuid, int radius) {
        DrawUpEncounterListPayloadC2S payload = new DrawUpEncounterListPayloadC2S(encounterUuid, radius);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Requests a list of nearby entities that can be added to an encounter.
     *
     * @param encounterUuid the UUID of the encounter
     * @param radius the radius in blocks to search for entities
     */
    public static void drawUpEntityListC2S(UUID encounterUuid, int radius) {
        DrawUpEntityListPayloadC2S payload = new DrawUpEntityListPayloadC2S(encounterUuid, radius);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Adds players/entities to an existing encounter.
     *
     * @param encounterUuid the UUID of the encounter
     * @param images the list of entity images to add
     */
    public static void addPlayersToEncounter(UUID encounterUuid, List<EncounterEntityImage> images) {
        List<UUID> entityUuidList = images.stream()
                .map(EncounterEntityImage::getEntityUuid)
                .toList();

        AddEntitiesToEncounterPayloadC2S payload = new AddEntitiesToEncounterPayloadC2S(encounterUuid, entityUuidList);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Moves an entity forward in the encounter turn order.
     *
     * @param encounterUuid the UUID of the encounter
     * @param entityUuid the UUID of the entity to move forward
     */
    public static void queueForwardEntity(UUID encounterUuid, UUID entityUuid) {
        QueueForwardEncounterEntityPayloadC2S payload = new QueueForwardEncounterEntityPayloadC2S(encounterUuid, entityUuid);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Moves an entity backward in the encounter turn order.
     *
     * @param encounterUuid the UUID of the encounter
     * @param entityUuid the UUID of the entity to move backward
     */
    public static void queueBackwardEntity(UUID encounterUuid, UUID entityUuid) {
        QueueBackwardEncounterEntityPayloadC2S payload = new QueueBackwardEncounterEntityPayloadC2S(encounterUuid, entityUuid);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Removes players/entities from an encounter.
     *
     * @param encounterUuid the UUID of the encounter
     * @param images the list of entity images to remove
     */
    public static void removePlayersFromEncounter(UUID encounterUuid, List<EncounterEntityImage> images) {
        List<UUID> entityUuidList = images.stream()
                .map(EncounterEntityImage::getEntityUuid)
                .toList();

        RemoveEncounterEntitiesPayloadC2S payload = new RemoveEncounterEntitiesPayloadC2S(encounterUuid, entityUuidList);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Requests to create a new encounter.
     */
    public static void createEncounterC2S() {
        CreateEncounterPayloadC2S payload = new CreateEncounterPayloadC2S();
        ClientPlayNetworking.send(payload);
    }

    /**
     * Requests to start an encounter.
     *
     * @param encounterUuid the UUID of the encounter to start
     */
    public static void startEncounterC2S(UUID encounterUuid) {
        StartEncounterPayloadC2S payload = new StartEncounterPayloadC2S(encounterUuid);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Requests to advance to the next turn in an encounter.
     *
     * @param encounterUuid the UUID of the encounter
     */
    public static void nextTurnEncounterC2S(UUID encounterUuid) {
        NextTurnEncounterPayloadC2S payload = new NextTurnEncounterPayloadC2S(encounterUuid);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Requests to end an encounter.
     *
     * @param encounterUuid the UUID of the encounter to end
     */
    public static void endEncounterC2S(UUID encounterUuid) {
        EndEncounterPayloadC2S payload = new EndEncounterPayloadC2S(encounterUuid);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Sends a weapon interaction request to the server.
     *
     * @param stack the item stack being used
     * @param actionType the action type (ATTACK or HEAL)
     */
    public static void weaponInteractionC2S(ItemStack stack, ActionTypes actionType) {
        ItemStackAttackPayloadC2S payload = new ItemStackAttackPayloadC2S(stack, actionType);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Sends a targeted weapon interaction request to the server.
     *
     * @param stack the item stack being used
     * @param actionType the action type (ATTACK or HEAL)
     * @param target the target entity
     */
    public static void weaponTargetedInteractionC2S(ItemStack stack, ActionTypes actionType, Entity target) {
        ItemStackTargetedAttackPayloadC2S payload = new ItemStackTargetedAttackPayloadC2S(stack, actionType, target.getUUID());
        ClientPlayNetworking.send(payload);
    }

    /**
     * Sends an ability usage request to the server.
     *
     * @param ability the ability being used
     */
    public static void abilityInteractionC2S(Ability ability) {
        AbilityUsagePayloadC2S payload = new AbilityUsagePayloadC2S(ability);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Sends a targeted ability usage request to the server.
     *
     * @param ability the ability being used
     * @param target the target entity
     */
    public static void abilityTargetedInteractionC2S(Ability ability, Entity target) {
        TargetedAbilityUsagePayloadC2S payload = new TargetedAbilityUsagePayloadC2S(ability, target.getUUID());
        ClientPlayNetworking.send(payload);
    }

    /**
     * Sends a request to load an ability.
     *
     * @param ability the ability to load
     */
    public static void loadAbilityC2S(Ability ability) {
        LoadAbilityPayloadC2S payload = new LoadAbilityPayloadC2S(ability);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Assigns attributes to an entity on the server.
     *
     * @param entityUuid the UUID of the entity to assign attributes to
     * @param container the attributes container to assign
     */
    public static void assignAttributesToEntityC2S(UUID entityUuid, AttributesContainer container) {
        AssignAttributesToEntityPayloadC2S payload = new AssignAttributesToEntityPayloadC2S(entityUuid, container);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Request entity attributes from the server.
     *
     * @param entityUuid the UUID of the entity to request attributes
     */
    public static void requestEntityAttributesC2S(UUID entityUuid) {
        RequestEntityAttributesPayloadC2S payload = new RequestEntityAttributesPayloadC2S(entityUuid);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Sends a response to an encounter event notification to the server.
     *
     * @param encounterUuid the UUID of the encounter
     * @param sourceUuid the UUID of the entity triggering the event
     * @param targetUuid the UUID of the target player (the one responding)
     */
    public static void sendEncounterEventResponse(UUID encounterUuid, UUID sourceUuid, UUID targetUuid, boolean doAction) {
        EncounterEventResponsePayloadC2S payload = new EncounterEventResponsePayloadC2S(encounterUuid, sourceUuid, targetUuid, doAction);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Requests initiative rolls from all encounter participants.
     *
     * @param encounterUuid the UUID of the encounter
     */
    public static void requestInitiativeRollC2S(UUID encounterUuid) {
        RequestInitiativeRollPayloadC2S payload = new RequestInitiativeRollPayloadC2S(encounterUuid);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Requests initiative rolls from selected entities.
     *
     * @param encounterUuid the UUID of the encounter
     * @param selectedEntityUuids the list of UUIDs of selected entities to roll initiative for
     */
    public static void requestSelectedInitiativeRollC2S(UUID encounterUuid, List<UUID> selectedEntityUuids) {
        RequestSelectedInitiativeRollPayloadC2S payload = new RequestSelectedInitiativeRollPayloadC2S(encounterUuid, selectedEntityUuids);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Sends an initiative roll result to the server.
     *
     * @param encounterUuid the UUID of the encounter
     * @param playerUuid the UUID of the player rolling
     */
    public static void sendInitiativeRollResponse(UUID encounterUuid, UUID playerUuid) {
        InitiativeRollResponsePayloadC2S payload = new InitiativeRollResponsePayloadC2S(encounterUuid, playerUuid);
        ClientPlayNetworking.send(payload);
    }

    /**
     * Requests to sort encounter entities by initiative.
     *
     * @param encounterUuid the UUID of the encounter
     */
    public static void sortEncounterByInitiativeC2S(UUID encounterUuid) {
        SortByInitiativePayloadC2S payload = new SortByInitiativePayloadC2S(encounterUuid);
        ClientPlayNetworking.send(payload);
    }
}