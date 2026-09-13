package ru.toxic_dev.ttrpg.encounter;

import ru.toxic_dev.ttrpg.ActionTypes;

import java.util.UUID;

public class EncounterAction {
    private ActionTypes actionType;
    private UUID a;
    private UUID b;

    public EncounterAction(UUID a, ActionTypes actionType, UUID b) {
        this.a = a;
        this.actionType = actionType;
        this.b = b;
    }

    public ActionTypes getActionType() {
        return actionType;
    }

    public UUID getA() {
        return a;
    }

    public UUID getB() {
        return b;
    }
}
