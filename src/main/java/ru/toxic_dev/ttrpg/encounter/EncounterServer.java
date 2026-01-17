package ru.toxic_dev.ttrpg.encounter;

import net.minecraft.server.network.ServerPlayerEntity;
import ru.toxic_dev.network.common.PacketsS2C;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.PlayerFrsAttributesAccessor;

import java.util.*;

import static ru.toxic_dev.FRS.ENCOUNTER_STORAGE;

public class EncounterServer implements Encounter {
    public boolean inProgress = false;
    public ArrayList<ServerEncounterEntityImage> encounterEntities;
    public List<ServerPlayerEntity> encounterPlayers;
    public UUID encounterUUID;
    public List<ServerPlayerEntity> gmList;

    public EncounterServer(ServerPlayerEntity gm) {
        this.encounterEntities = new ArrayList<>();
        this.gmList = new ArrayList<>();
        this.gmList.add(gm);
    }

    public void nextTurn() {
        ServerEncounterEntityImage entity = this.encounterEntities.removeFirst();
        this.encounterEntities.addLast(entity);
        PacketsS2C.sendEncounterContent(this, formRecipientsList());
    }

    public void startEncounter() {
        this.inProgress = true;
        for (ServerPlayerEntity player: formRecipientsList()) {
            FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(player);
            attributesContainer.setEncounterActive(true);
            PlayerFrsAttributesAccessor.setAttributes(player, attributesContainer);
        }
    }

    public void addImages(List<ServerEncounterEntityImage> entities) {
        this.encounterEntities.addAll(entities);
/*        this.encounterPlayers = encounterEntities.stream()
                .filter(e -> e instanceof ServerPlayerEntity)
                .map(e -> ServerWorld.)
                .toList();*/
    }

    public void removeImages(List<ServerEncounterEntityImage> entities) {
        this.encounterEntities.removeAll(entities);
/*        this.encounterPlayers = encounterEntities.stream()
                .filter(e -> e instanceof ServerPlayerEntity)
                .map(e -> (ServerPlayerEntity) e)
                .toList();*/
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

    public void refillEncounterEntities(List<ServerEncounterEntityImage> encounterEntities) {
        this.encounterEntities.clear();
        this.encounterEntities.addAll(encounterEntities);

/*        this.encounterPlayers = encounterEntities.stream()
                .filter(e -> e.entityType.equals(EncounterEntityTypes.PLAYER))
                .map(e -> (ServerPlayerEntity) e)
                .toList();*/
    }

    public List<ServerEncounterEntityImage> getServerEncounterEntitiesImages() {
        return this.encounterEntities.stream().toList();
    }

    public List<EncounterEntityImage> getEncounterEntitiesImages() {
        return this.encounterEntities.stream()
                .map(EncounterEntityImage.class::cast)
                .toList();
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
