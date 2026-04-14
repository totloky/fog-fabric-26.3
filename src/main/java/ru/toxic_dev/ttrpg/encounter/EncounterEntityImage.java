package ru.toxic_dev.ttrpg.encounter;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents an image/snapshot of an entity for encounter display purposes.
 * Stores essential entity information including ID, name, type, and UUID.
 */
public class EncounterEntityImage {
    public int entityId;
    public EncounterEntityTypes entityType;
    public String entityName;
    public UUID entityUuid;

    /**
     * Creates an EncounterEntityImage from a live Entity.
     *
     * @param entity the Entity to capture data from
     */
    public EncounterEntityImage(Entity entity) {
        entityId = entity.getId();
        entityType = determineEntityType(entity);
        entityName = entity.getDisplayName().getString();
        entityUuid = entity.getUUID();
    }

    /**
     * Creates an EncounterEntityImage with explicitly provided values.
     *
     * @param entityId the entity's network ID
     * @param entityName the display name of the entity
     * @param entityType the type classification of the entity
     * @param uuid the UUID of the entity
     */
    public EncounterEntityImage(int entityId, String entityName, EncounterEntityTypes entityType, UUID uuid) {
        this.entityId = entityId;
        this.entityType = entityType;
        this.entityName = entityName;
        this.entityUuid = uuid;
    }

    /**
     * Determines the EncounterEntityType based on the entity class.
     *
     * @param entity the Entity to evaluate
     * @return EncounterEntityTypes.PLAYER for players, otherwise EncounterEntityTypes.ETC
     */
    private EncounterEntityTypes determineEntityType(Entity entity) {
        if (entity instanceof Player) {
            return EncounterEntityTypes.PLAYER;
        }
        return EncounterEntityTypes.ETC;
    }

    /**
     * Returns the entity's network ID.
     *
     * @return the entity ID
     */
    public int getEntityId() {
        return entityId;
    }

    /**
     * Sets the entity's network ID.
     *
     * @param entityId the new entity ID
     */
    public void setEntityId(int entityId) {
        this.entityId = entityId;
    }

    /**
     * Returns the entity type classification.
     *
     * @return the EncounterEntityTypes value
     */
    public EncounterEntityTypes getEntityType() {
        return entityType;
    }

    /**
     * Sets the entity type classification.
     *
     * @param entityType the new EncounterEntityTypes value
     */
    public void setEntityType(EncounterEntityTypes entityType) {
        this.entityType = entityType;
    }

    /**
     * Returns the display name of the entity.
     *
     * @return the entity name as a String
     */
    public String getEntityName() {
        return entityName;
    }

    /**
     * Sets the display name of the entity.
     *
     * @param entityName the new entity name
     */
    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    /**
     * Returns the UUID of the entity.
     *
     * @return the entity UUID
     */
    public UUID getEntityUuid() {
        return entityUuid;
    }

    /**
     * Sets the UUID of the entity.
     *
     * @param entityUuid the new entity UUID
     */
    public void setEntityUuid(UUID entityUuid) {
        this.entityUuid = entityUuid;
    }

    /**
     * StreamCodec for serializing/deserializing a single EncounterEntityImage over the network.
     */
    public static final StreamCodec<FriendlyByteBuf, EncounterEntityImage> ENTITY_IMAGE_CODEC =
            StreamCodec.of(
                    (buf, image) -> {

                        buf.writeInt(image.getEntityId());
                        buf.writeUtf(image.getEntityName());
                        buf.writeEnum(image.getEntityType());
                        buf.writeUUID(image.getEntityUuid());
                    },
                    buf -> new EncounterEntityImage(
                            buf.readInt(),
                            buf.readUtf(),
                            buf.readEnum(EncounterEntityTypes.class),
                            buf.readUUID())
            );

    /**
     * StreamCodec for serializing/deserializing a List of EncounterEntityImage objects over the network.
     */
    public static final StreamCodec<FriendlyByteBuf, List<EncounterEntityImage>> ENTITY_IMAGES_LIST_CODEC =
            ByteBufCodecs.collection(
                    ArrayList::new,
                    EncounterEntityImage.ENTITY_IMAGE_CODEC
            );
}