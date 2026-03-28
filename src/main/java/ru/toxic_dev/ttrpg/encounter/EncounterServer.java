package ru.toxic_dev.ttrpg.encounter;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import ru.toxic_dev.events_sub.EncounterPlayerJoinListener;
import ru.toxic_dev.network.common.PacketsS2C;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.PlayerFrsAttributesAccessor;

import java.util.*;

import static ru.toxic_dev.FRS.ENCOUNTER_STORAGE;

public class EncounterServer implements Encounter {
    public boolean inProgress = false;
    public ArrayList<EncounterEntityImage> encounterImages;
    public ArrayList<ServerPlayerEntity> encounterPlayers;
    public UUID encounterUUID;
    public List<UUID> gmUuidList;
    public MinecraftServer server;
    private EncounterPlayerJoinListener playerReconnectListener;

    public EncounterServer(MinecraftServer server, ServerPlayerEntity gm) {
        this.encounterImages = new ArrayList<>();
        this.gmUuidList = new ArrayList<>();
        this.gmUuidList.add(gm.getUuid());
        this.server = server;
        this.playerReconnectListener = new EncounterPlayerJoinListener(this);
        this.playerReconnectListener.register();
    }

    public void nextTurn() {
        EncounterEntityImage entity = this.encounterImages.removeFirst();
        this.encounterImages.addLast(entity);
        PacketsS2C.sendEncounterContent(this, getRecipients());
    }

    public void startEncounter() {
        this.inProgress = true;
        for (ServerPlayerEntity player: getRecipients()) {
            FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(player);
            attributesContainer.setEncounterInProgress(true);
            PlayerFrsAttributesAccessor.setAttributes(player, attributesContainer);
        }
    }

    public void addImages(List<EncounterEntityImage> entities) {
        this.encounterImages.addAll(entities);
        refillEncounterPlayers();
    }

    public void removeImages(List<UUID> entitiesUuidList) {
        List<EncounterEntityImage> foundedImages = encounterImages.stream()
                .filter(entity -> entitiesUuidList.contains(entity.getEntityUuid()))
                .toList();

        this.encounterImages.removeAll(foundedImages);
        refillEncounterPlayers();
    }


    public void endEncounter() {
        if (encounterPlayers != null) {
            for (ServerPlayerEntity player: encounterPlayers) {
                unmarkPlayer(player);
            }
        }

        playerReconnectListener.clearEncounterOnClose();
        playerReconnectListener = null;
        ENCOUNTER_STORAGE.remove(this.encounterUUID);
    }

    public void action() {
    }

    public List<ServerPlayerEntity> getRecipients() {
        List<ServerPlayerEntity> recipientsList = new ArrayList<>();
        if (encounterPlayers != null) {
            recipientsList.addAll(encounterPlayers);
        }

        if (gmUuidList != null) {
            for (UUID Uuid : gmUuidList) {
                ServerPlayerEntity e = server.getPlayerManager().getPlayer(Uuid);
                if (!recipientsList.contains(e)) recipientsList.add(e);
            }
        }
        return recipientsList;
    }

    private void refillEncounterPlayers() {
        List<ServerPlayerEntity> newEncounterPlayers = encounterImages.stream()
                .filter(e -> e.entityType.equals(EncounterEntityTypes.PLAYER))
                .map(e -> server.getPlayerManager().getPlayer(e.getEntityUuid()))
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

    public void markPlayer(ServerPlayerEntity player) {
        FrsAttributesContainer container = PlayerFrsAttributesAccessor.getAttributes(player);
        container.setEncounter(this.encounterUUID);
        container.setEncounterInProgress(this.inProgress);
        PlayerFrsAttributesAccessor.setAttributes(player, container);
    }

    public void unmarkPlayer(ServerPlayerEntity player) {
        FrsAttributesContainer container = PlayerFrsAttributesAccessor.getAttributes(player);
        container.setEncounter(null);
        container.setEncounterInProgress(false);
        PlayerFrsAttributesAccessor.setAttributes(player, container);
    }

    public void unmarkPlayers(List<ServerPlayerEntity> players) {
        if (encounterPlayers != null) {
            for (ServerPlayerEntity player: players) {
                FrsAttributesContainer container = PlayerFrsAttributesAccessor.getAttributes(player);
                container.setEncounter(null);
                container.setEncounterInProgress(false);
                PlayerFrsAttributesAccessor.setAttributes(player, container);
            }
        }
    }

    public void notifyAboutPlayerDisconnect(ServerPlayerEntity player) {
        this.encounterPlayers.remove(player);
    }

    public void notifyAboutPlayerReconnect(ServerPlayerEntity player) {
        this.encounterPlayers.add(player);
        markPlayer(player);
    }

    public void setEncounterUUID(UUID uuid) {
        this.encounterUUID = uuid;
    }

    public UUID getEncounterUUID() {
        return this.encounterUUID;
    }

    public void refillEncounterEntities(List<ServerEncounterEntityImage> encounterEntities) {
        this.encounterImages.clear();
        this.encounterImages.addAll(encounterEntities);
        refillEncounterPlayers();
    }

    public ArrayList<EncounterEntityImage> getEncounterEntitiesImages() {
        return this.encounterImages;
    }

    public List<ServerPlayerEntity> getEncounterPlayers() {
        return this.encounterPlayers;
    }

    public void setInProgress(boolean inProgress) {
        this.inProgress = inProgress;
    }

    public List<UUID> getGmUuidList() {
        return this.gmUuidList;
    }
}
