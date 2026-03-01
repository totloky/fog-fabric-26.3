package ru.toxic_dev.ttrpg.encounter;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import ru.toxic_dev.network.common.PacketsS2C;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.PlayerFrsAttributesAccessor;

import java.util.*;

import static ru.toxic_dev.FRS.ENCOUNTER_STORAGE;

public class EncounterServer implements Encounter {
    public boolean inProgress = false;
    public ArrayList<EncounterEntityImage> encounterEntities;
    public List<ServerPlayerEntity> encounterPlayers;
    public UUID encounterUUID;
    public List<ServerPlayerEntity> gmList;
    public MinecraftServer server;

    public EncounterServer(MinecraftServer server, ServerPlayerEntity gm) {
        this.encounterEntities = new ArrayList<>();
        this.gmList = new ArrayList<>();
        this.gmList.add(gm);
        this.server = server;
    }

    public void nextTurn() {
        EncounterEntityImage entity = this.encounterEntities.removeFirst();
        this.encounterEntities.addLast(entity);
        PacketsS2C.sendEncounterContent(this, getRecipients());
    }

    public void startEncounter() {
        this.inProgress = true;
        for (ServerPlayerEntity player: getRecipients()) {
            FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(player);
            attributesContainer.setEncounterActive(true);
            PlayerFrsAttributesAccessor.setAttributes(player, attributesContainer);
        }
    }

    public void addImages(List<EncounterEntityImage> entities) {
        this.encounterEntities.addAll(entities);
        refillEncounterPlayers();
    }

    public void removeImages(List<UUID> entitiesUuidList) {
        List<EncounterEntityImage> foundedImages = encounterEntities.stream()
                .filter(entity -> entitiesUuidList.contains(entity.getEntityUuid()))
                .toList();

        this.encounterEntities.removeAll(foundedImages);
        refillEncounterPlayers();
    }


    public void endEncounter() {
        if (encounterPlayers != null) {
            for (ServerPlayerEntity player: encounterPlayers) {
                FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(player);
                attributesContainer.setEncounterActive(false);
                PlayerFrsAttributesAccessor.setAttributes(player, attributesContainer);
            }
        }
        ENCOUNTER_STORAGE.remove(this);
    }

    public void action() {
    }

    public List<ServerPlayerEntity> getRecipients() {
        List<ServerPlayerEntity> recipientsList = new ArrayList<>();
        if (encounterPlayers != null) {
            recipientsList.addAll(encounterPlayers);
        }

        if (gmList != null) {
            for (ServerPlayerEntity e : gmList) {
                if (!recipientsList.contains(e)) recipientsList.add(e);
            }
        }
        return recipientsList;
    }

    private void refillEncounterPlayers() {
        this.encounterPlayers = encounterEntities.stream()
                .filter(e -> e.entityType.equals(EncounterEntityTypes.PLAYER))
                .map(e -> server.getPlayerManager().getPlayer(e.getEntityUuid()))
                .toList();
    }

    public void setEncounterUUID(UUID uuid) {
        this.encounterUUID = uuid;
    }

    public UUID getEncounterUUID() {
        return this.encounterUUID;
    }

    public void refillEncounterEntities(List<ServerEncounterEntityImage> encounterEntities) {
        this.encounterEntities.clear();
        this.encounterEntities.addAll(encounterEntities);
        refillEncounterPlayers();
    }

    public ArrayList<EncounterEntityImage> getEncounterEntitiesImages() {
        return this.encounterEntities;
    }

    public List<ServerPlayerEntity> getEncounterPlayers() {
        return this.encounterPlayers;
    }

    public void setInProgress(boolean inProgress) {
        this.inProgress = inProgress;
    }

    public List<ServerPlayerEntity> getGmList() {
        return this.gmList;
    }
}
