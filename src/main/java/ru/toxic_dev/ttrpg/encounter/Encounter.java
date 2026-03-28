package ru.toxic_dev.ttrpg.encounter;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

public interface Encounter {
    void startEncounter();
    void nextTurn();
    ArrayList<EncounterEntityImage> getEncounterEntitiesImages();
    UUID getEncounterUUID();

    default void queueForward(UUID entityUuid) {
        Optional<EncounterEntityImage> image = getEncounterEntitiesImages().stream()
                .filter(im -> im.getEntityUuid().equals(entityUuid))
                .findFirst();

        if (image.isPresent()) {
            int entityIndex = getEncounterEntitiesImages().indexOf(image.get());
            swapElements(entityIndex, entityIndex-1);
        }
    }


    default void queueBackward(UUID entityUuid) {
        Optional<EncounterEntityImage> image = getEncounterEntitiesImages().stream()
                .filter(im -> im.getEntityUuid().equals(entityUuid))
                .findFirst();

        if (image.isPresent()) {
            int entityIndex = getEncounterEntitiesImages().indexOf(image.get());
            swapElements(entityIndex, entityIndex+1);
        }
    }

    default UUID whoseTurnItIs() {
        return getEncounterEntitiesImages().getFirst().getEntityUuid();
    }

    default void swapElements(int index1, int index2) {
        if (index1 < 0 || index2 < 0 || index1 >= getEncounterEntitiesImages().size() || index2 >= getEncounterEntitiesImages().size()) {
            return;
        }

        EncounterEntityImage temp = getEncounterEntitiesImages().get(index1);
        getEncounterEntitiesImages().set(index1, getEncounterEntitiesImages().get(index2));
        getEncounterEntitiesImages().set(index2, temp);
    }

    default EncounterEntityImage getImageByEntityUuid(UUID entityUuid) {
        Optional<EncounterEntityImage> image = getEncounterEntitiesImages().stream()
                .filter(im -> im.getEntityUuid().equals(entityUuid))
                .findFirst();

        return image.orElse(null);
    }
}
