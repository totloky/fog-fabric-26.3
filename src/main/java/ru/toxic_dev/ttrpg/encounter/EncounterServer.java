package ru.toxic_dev.ttrpg.encounter;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import ru.toxic_dev.network.common.PacketsS2C;
import ru.toxic_dev.utils.accessors.AttributesAccessor;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesManager;

import java.util.*;

import static ru.toxic_dev.FrsMain.ENCOUNTER_STORAGE;

/**
 * Server-side implementation of an encounter (combat/event session).
 * Manages participants, turn order, and encounter state for a group of players and entities.
 */
public class EncounterServer implements Encounter {
    public boolean inProgress = false;
    public ArrayList<EncounterEntityImage> encounterImages;
    public ArrayList<ServerPlayer> encounterPlayers;
    public UUID encounterUUID;
    public List<UUID> gmUuidList;
    public MinecraftServer server;
    private EncounterAction currentAction;

    /**
     * Creates a new encounter session with the specified Game Master.
     *
     * @param server the Minecraft server instance
     * @param gm the ServerPlayer acting as the Game Master for this encounter
     */
    public EncounterServer(MinecraftServer server, ServerPlayer gm) {
        this.encounterImages = new ArrayList<>();
        this.gmUuidList = new ArrayList<>();
        this.gmUuidList.add(gm.getUUID());
        this.server = server;
    }

    /**
     * Advances to the next turn in the encounter by rotating the entity order.
     * Sends updated encounter content to all recipients.
     */
    public void nextTurn() {
        if (encounterImages.getFirst().entityType.equals(EncounterEntityTypes.PLAYER)) {
            FrsAttributesManager.onEncounterTurnEnd(server.getPlayerList().getPlayer(encounterImages.getFirst().getEntityUuid()));
        }

        EncounterEntityImage entity = this.encounterImages.removeFirst();
        this.encounterImages.addLast(entity);

        if (encounterImages.getFirst().entityType.equals(EncounterEntityTypes.PLAYER)) {
            FrsAttributesManager.onEncounterTurnStart(server.getPlayerList().getPlayer(encounterImages.getFirst().getEntityUuid()));
        }
        PacketsS2C.sendEncounterContent(this, getRecipients());
    }

    /**
     * Starts the encounter, marking it as in progress and updating all participants' attributes.
     */
    public void startEncounter() {
        this.inProgress = true;
        for (ServerPlayer player: getRecipients()) {
            FrsAttributesManager.startPlayerEncounter(player, this.encounterUUID);
        }
    }

    /**
     * Adds entity images to the encounter and refreshes the player list.
     *
     * @param entities the list of EncounterEntityImage objects to add
     */
    public void addImages(List<EncounterEntityImage> entities) {
        this.encounterImages.addAll(entities);
        refillEncounterPlayers();
    }

    /**
     * Removes entity images by their UUIDs and refreshes the player list.
     *
     * @param entitiesUuidList the list of UUIDs identifying which entities to remove
     */
    public void removeImages(List<UUID> entitiesUuidList) {
        List<EncounterEntityImage> foundedImages = encounterImages.stream()
                .filter(entity -> entitiesUuidList.contains(entity.getEntityUuid()))
                .toList();

        this.encounterImages.removeAll(foundedImages);
        refillEncounterPlayers();
    }

    /**
     * Ends the encounter, unmarks all players and cleans up resources.
     */
    public void endEncounter() {
        if (encounterPlayers != null) {
            for (ServerPlayer player: encounterPlayers) {
                unmarkPlayer(player);
            }
        }

        ENCOUNTER_STORAGE.remove(this.encounterUUID);
    }

    public boolean primaryAction(Entity entity) {
        if (checkTurn(entity.getUUID())) {
            // Handle both Player and LivingEntity
            if (entity instanceof Player player) {
                boolean consumed = FrsAttributesManager.consumeActionPoint(player, 1);
                if (consumed) {
                    FrsAttributesManager.burnMovementPoints(player);
                }
                return consumed;
            } else if (entity instanceof LivingEntity livingEntity && entity instanceof AttributesAccessor accessor) {
                // For LivingEntity with attributes, manually consume action points
                var container = accessor.frs$getAttributes();
                if (container != null && container.getEncounterData() != null) {
                    float actionPoints = container.getEncounterData().getActions();
                    if (actionPoints >= 1) {
                        container.getEncounterData().setActions(actionPoints - 1);
                        // Burn movement points
                        container.getEncounterData().setMovementPoints(0);
                        return true;
                    }
                }
                return false;
            }
        }
        return false;
    }

    /**
     * Returns a list of all players participating in this encounter, including GMs.
     *
     * @return a List of ServerPlayer recipients
     */
    public List<ServerPlayer> getRecipients() {
        List<ServerPlayer> recipientsList = new ArrayList<>();
        if (encounterPlayers != null) {
            recipientsList.addAll(encounterPlayers);
        }

        if (gmUuidList != null) {
            for (UUID Uuid : gmUuidList) {
                ServerPlayer e = server.getPlayerList().getPlayer(Uuid);
                if (!recipientsList.contains(e)) recipientsList.add(e);
            }
        }
        return recipientsList;
    }

    public UUID getWhoseTurnUuid() {
        return encounterImages.getFirst().getEntityUuid();
    }

    public boolean checkTurn(UUID uuid) {
        return getWhoseTurnUuid().equals(uuid);
    }

    /**
     * Refreshes the list of encounter players based on current entity images.
     * Unmarks players who are no longer in the encounter and marks new ones.
     */
    private void refillEncounterPlayers() {
        List<ServerPlayer> newEncounterPlayers = encounterImages.stream()
                .filter(e -> e.entityType.equals(EncounterEntityTypes.PLAYER))
                .map(e -> server.getPlayerList().getPlayer(e.getEntityUuid()))
                .filter(Objects::nonNull)
                .toList();

        if (encounterPlayers != null) {
            encounterPlayers.stream()
                    .filter(player -> !newEncounterPlayers.contains(player))
                    .forEach(this::unmarkPlayer);
        }

        newEncounterPlayers.forEach(this::markPlayer);

        this.encounterPlayers = new ArrayList<>(newEncounterPlayers);
    }

    /**
     * Marks a player as participating in this encounter by updating their attributes.
     *
     * @param player the ServerPlayer to mark
     */
    public void markPlayer(ServerPlayer player) {
        FrsAttributesManager.placePlayerInEncounter(player, this.encounterUUID);
        if (this.inProgress) {
            FrsAttributesManager.startPlayerEncounter(player, this.encounterUUID);
        }
    }

    /**
     * Unmarks a player, removing encounter-related flags from their attributes.
     *
     * @param player the ServerPlayer to unmark
     */
    public void unmarkPlayer(ServerPlayer player) {
        FrsAttributesManager.removePlayerFromEncounter(player, this.encounterUUID);
    }

    /**
     * Unmarks multiple players at once.
     *
     * @param players the list of ServerPlayer objects to unmark
     */
    public void unmarkPlayers(List<ServerPlayer> players) {
        if (encounterPlayers != null) {
            for (ServerPlayer player: players) {
                FrsAttributesManager.removePlayerFromEncounter(player, this.encounterUUID);
            }
        }
    }

    /**
     * Notifies the encounter that a player has disconnected.
     *
     * @param player the disconnected ServerPlayer
     */
    public void notifyAboutPlayerDisconnect(ServerPlayer player) {
        this.encounterPlayers.remove(player);
    }

    /**
     * Notifies the encounter that a player has reconnected.
     *
     * @param player the reconnected ServerPlayer
     */
    public void notifyAboutPlayerReconnect(ServerPlayer player) {
        this.encounterPlayers.add(player);
        markPlayer(player);
    }

    /**
     * Sets the unique identifier for this encounter.
     *
     * @param uuid the UUID to assign
     */
    public void setEncounterUUID(UUID uuid) {
        this.encounterUUID = uuid;
    }

    /**
     * Returns the unique identifier for this encounter.
     *
     * @return the encounter UUID
     */
    public UUID getEncounterUUID() {
        return this.encounterUUID;
    }

    /**
     * Refills the encounter with a new list of entity images and refreshes players.
     *
     * @param encounterEntities the list of ServerEncounterEntityImage objects
     */
    public void refillEncounterEntities(List<ServerEncounterEntityImage> encounterEntities) {
        this.encounterImages.clear();
        this.encounterImages.addAll(encounterEntities);
        refillEncounterPlayers();
    }

    /**
     * Returns the list of entity images in this encounter.
     *
     * @return an ArrayList of EncounterEntityImage objects
     */
    public ArrayList<EncounterEntityImage> getEncounterEntitiesImages() {
        return this.encounterImages;
    }

    /**
     * Returns the list of players currently in this encounter.
     *
     * @return a List of ServerPlayer objects
     */
    public List<ServerPlayer> getEncounterPlayers() {
        return this.encounterPlayers;
    }

    /**
     * Sets whether this encounter is in progress.
     *
     * @param inProgress true if the encounter is active, false otherwise
     */
    public void setInProgress(boolean inProgress) {
        this.inProgress = inProgress;
    }

    /**
     * Returns the list of Game Master UUIDs for this encounter.
     *
     * @return a List of UUIDs
     */
    public List<UUID> getGmUuidList() {
        return this.gmUuidList;
    }
}