package ru.toxic_dev.ttrpg;

import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import ru.toxic_dev.network.common.PacketsS2C;

import java.util.*;

import static ru.toxic_dev.FRS.ENCOUNTER_STORAGE;

public class EncounterServer implements Encounter {
    public boolean inProgress = false;
    public ArrayList<Entity> encounterEntities;
    public List<ServerPlayerEntity> encounterPlayers;
    public UUID encounterUUID;
    public List<ServerPlayerEntity> gmList;

    public EncounterServer(List<Entity> encounterEntities, ArrayList<ServerPlayerEntity> gmList) {
        this.encounterEntities = new ArrayList<>(encounterEntities);
        this.encounterPlayers = encounterEntities.stream()
                .filter(e -> e instanceof ServerPlayerEntity)
                .map(e -> (ServerPlayerEntity) e)
                .toList();
        this.gmList = gmList;
    }

    public EncounterServer(ServerPlayerEntity gm) {
        this.encounterEntities = new ArrayList<>();
        this.gmList = new ArrayList<>();
        this.gmList.add(gm);
    }

    public void nextTurn() {
        Entity entity = this.encounterEntities.removeFirst();
        this.encounterEntities.addLast(entity);
        PacketsS2C.sendEncounterContent(this.getEntities(), this.getGmList(), this.getEncounterUUID());
    }

    public void startEncounter() {
        this.inProgress = true;
        for (ServerPlayerEntity player: formRecipientsList()) {
            FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(player);
            attributesContainer.setEncounterActive(true);
            PlayerFrsAttributesAccessor.setAttributes(player, attributesContainer);
        }
    }

    public void addEntities(List<Entity> entities) {
        this.encounterEntities.addAll(entities);
        this.encounterPlayers = encounterEntities.stream()
                .filter(e -> e instanceof ServerPlayerEntity)
                .map(e -> (ServerPlayerEntity) e)
                .toList();
    }

    public void removeEntities(List<Entity> entities) {
        this.encounterEntities.removeAll(entities);
        this.encounterPlayers = encounterEntities.stream()
                .filter(e -> e instanceof ServerPlayerEntity)
                .map(e -> (ServerPlayerEntity) e)
                .toList();
    }

    @Override
    public void queueForward(Entity entity) {
        int entityIndex = encounterEntities.indexOf(entity);
        swapElements(entityIndex, entityIndex+1);
    }


    @Override
    public void queueBackward(Entity entity) {
        int entityIndex = encounterEntities.indexOf(entity);
        swapElements(entityIndex, entityIndex-1);
    }


    public void swapElements(int index1, int index2) {
        if (index1 < 0 || index2 < 0 || index1 >= encounterEntities.size() || index2 >= encounterEntities.size()) {
            throw new IndexOutOfBoundsException();
        }

        Entity temp = encounterEntities.get(index1);
        encounterEntities.set(index1, encounterEntities.get(index2));
        encounterEntities.set(index2, temp);
    }


    public void endEncounter() {
        for (ServerPlayerEntity player: encounterPlayers) {
            FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(player);
            attributesContainer.setEncounterActive(false);
            PlayerFrsAttributesAccessor.setAttributes(player, attributesContainer);
        }
        ENCOUNTER_STORAGE.remove(this);
    }

    public void action() {
    }

    public List<ServerPlayerEntity> formRecipientsList() {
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

    public void setEncounterUUID(UUID uuid) {
        this.encounterUUID = uuid;
    }

    public UUID getEncounterUUID() {
        return this.encounterUUID;
    }

    public void refillEncounterEntities(List<Entity> encounterEntities) {
        this.encounterEntities.clear();
        this.encounterEntities.addAll(encounterEntities);

        this.encounterPlayers = encounterEntities.stream()
                .filter(e -> e instanceof ServerPlayerEntity)
                .map(e -> (ServerPlayerEntity) e)
                .toList();
    }

    public List<Entity> getEntities() {
        return this.encounterEntities.stream().toList();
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
