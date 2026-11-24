package ru.toxic_dev.ttrpg;

import ru.toxic_dev.network.PacketsC2S;
import ru.toxic_dev.ttrpg.encounter.Encounter;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;
import ru.toxic_dev.ttrpg.encounter.EncounterState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static ru.toxic_dev.FrsClient.CLIENT_ENCOUNTERS;

public class EncounterClient implements Encounter {
    private ArrayList<EncounterEntityImage> encounterEntities;
    private final UUID encounterUUID;
    private boolean isPlayerGM;
    private boolean inProgress;
    private EncounterState currentState;
    private Map<UUID, Integer> initiativeRolls;

    public EncounterClient(List<EncounterEntityImage> encounterEntities, boolean isPlayerGM, UUID encounterUUID) {
        this.encounterEntities = new ArrayList<>(encounterEntities);
        this.isPlayerGM = isPlayerGM;
        this.encounterUUID = encounterUUID;
        this.inProgress = false;
        this.initiativeRolls = new HashMap<>();
    }

    public void nextTurn() {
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

    @Override
    public ArrayList<EncounterEntityImage> getEncounterEntitiesImages() {
        return this.encounterEntities;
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

    public Map<UUID, Integer> getInitiativeRolls() {
        return initiativeRolls;
    }

    public Integer getInitiativeRoll(UUID entityUuid) {
        if (initiativeRolls != null) {
            return initiativeRolls.get(entityUuid);
        } else {
            return null;
        }
    }

    public void setCurrentState(EncounterState currentState) {
        this.currentState = currentState;
    }

    public EncounterState getCurrentState() {
        return currentState;
    }

    public void setInitiativeRoll(UUID entityUuid, int initiativeValue) {
        this.initiativeRolls.put(entityUuid, initiativeValue);
    }

    public void clearInitiativeRolls() {
        this.initiativeRolls.clear();
    }
}
