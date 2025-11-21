package ru.toxic_dev.ttrpg;

import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import ru.toxic_dev.network.common.PacketsS2C;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static ru.toxic_dev.FRS.ENCOUNTER_STORAGE;

public class EncounterServer {
    public boolean inProgress = false;
    public ArrayDeque<Entity> encounterEntities;
    public List<ServerPlayerEntity> encounterPlayers;
    public UUID encounterUUID;
    public List<ServerPlayerEntity> gmList;

    public EncounterServer(List<Entity> encounterEntities, ArrayList<ServerPlayerEntity> gmList) {
        this.encounterEntities = new ArrayDeque<>(encounterEntities);
        this.encounterPlayers = encounterEntities.stream()
                .filter(e -> e instanceof ServerPlayerEntity)
                .map(e -> (ServerPlayerEntity) e)
                .toList();
        this.gmList = gmList;
    }

    public EncounterServer(ServerPlayerEntity gm) {
        this.encounterEntities = new ArrayDeque<>();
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
        PacketsS2C.sendEncounterStart(formRecipientsList(), this.getEncounterUUID());
    }

    public void addEntities(List<Entity> entities) {
        this.encounterEntities.addAll(entities);
        PacketsS2C.sendEncounterContent(this.getEntities(), this.getGmList(), this.getEncounterUUID());

    }

    public void endEncounter() {
        PacketsS2C.sendEncounterEnd(formRecipientsList(), this.getEncounterUUID());
        ENCOUNTER_STORAGE.remove(this);
    }

    public void action() {
    }

    private List<ServerPlayerEntity> formRecipientsList() {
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
