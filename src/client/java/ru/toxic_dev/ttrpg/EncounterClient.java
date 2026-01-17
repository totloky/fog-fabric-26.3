package ru.toxic_dev.ttrpg;

import net.minecraft.entity.Entity;
import ru.toxic_dev.network.PacketsC2S;
import ru.toxic_dev.ttrpg.encounter.Encounter;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static ru.toxic_dev.FRSClient.CLIENT_ENCOUNTERS;

public class EncounterClient implements Encounter {
    public ArrayList<EncounterEntityImage> encounterEntities;
    public UUID encounterUUID;
    public boolean isPlayerGM;
    public boolean inProgress;

    public EncounterClient(List<EncounterEntityImage> encounterEntities, boolean isPlayerGM, UUID encounterUUID) {
        this.encounterEntities = new ArrayList<>(encounterEntities);
        this.isPlayerGM = isPlayerGM;
        this.encounterUUID = encounterUUID;
        this.inProgress = false;
    }

    public void nextTurn() {
        if (encounterEntities.size() <= 1) {
            endEncounter();
        }
    }

    public void startEncounter() {
    }

    public void addEntities(List<EncounterEntityImage> images) {
        PacketsC2S.addPlayersToEncounter(this.getEncounterUUID(), images);
    }

    public void endEncounter() {
        CLIENT_ENCOUNTERS.remove(this.encounterUUID);
    }


    public void refillEncounterEntities(List<EncounterEntityImage> encounterEntities) {
        this.encounterEntities.clear();
        this.encounterEntities.addAll(encounterEntities);
    }

    public List<EncounterEntityImage> getEncounterEntitiesImages() {
        return this.encounterEntities.stream().toList();
    }

    public UUID getEncounterUUID() {
        return encounterUUID;
    }

    public void setPlayerGM(boolean isPlayerGM) {
        this.isPlayerGM = isPlayerGM;
    }

    public boolean isPlayerGM() {
        return this.isPlayerGM;
    }

    public boolean isInProgress() {
        return this.inProgress;
    }

    public void setInProgress(boolean inProgress) {
        this.inProgress = inProgress;
    }
}
