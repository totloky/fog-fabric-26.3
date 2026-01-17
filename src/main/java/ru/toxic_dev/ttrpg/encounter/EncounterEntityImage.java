package ru.toxic_dev.ttrpg.encounter;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class EncounterEntityImage {
    public int entityId;
    public EncounterEntityTypes entityType;
    public String entityName;
    public UUID entityUuid;

    public EncounterEntityImage(Entity entity) {
        entityId = entity.getId();
        entityType = determineEntityType(entity);
        entityName = entity.getDisplayName().getString();
        entityUuid = entity.getUuid();
    }

    public EncounterEntityImage(int entityId, String entityName, EncounterEntityTypes entityType, UUID uuid) {
        this.entityId = entityId;
        this.entityType = entityType;
        this.entityName = entityName;
        this.entityUuid = uuid;
    }


    private EncounterEntityTypes determineEntityType(Entity entity) {
        if (entity instanceof PlayerEntity) {
            return EncounterEntityTypes.PLAYER;
        }
        return EncounterEntityTypes.ETC;
    }

    public int getEntityId() {
        return entityId;
    }

    public void setEntityId(int entityId) {
        this.entityId = entityId;
    }

    public EncounterEntityTypes getEntityType() {
        return entityType;
    }

    public void setEntityType(EncounterEntityTypes entityType) {
        this.entityType = entityType;
    }

    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public UUID getEntityUuid() {
        return entityUuid;
    }

    public void setEntityUuid(UUID entityName) {
        this.entityUuid = entityUuid;
    }

    public static final PacketCodec<PacketByteBuf, EncounterEntityImage> ENTITY_IMAGE_CODEC =
            PacketCodec.of(
                    (image, buf) -> {
                        buf.writeInt(image.getEntityId());
                        buf.writeString(image.getEntityName());
                        buf.writeEnumConstant(image.getEntityType());
                        buf.writeUuid(image.getEntityUuid());
                    },
                    buf -> new EncounterEntityImage(
                            buf.readInt(),
                            buf.readString(),
                            buf.readEnumConstant(EncounterEntityTypes.class),
                            buf.readUuid())
            );

    public static final PacketCodec<PacketByteBuf, List<EncounterEntityImage>> ENTITY_IMAGES_LIST_CODEC =
            PacketCodecs.collection(
                    ArrayList::new,
                    EncounterEntityImage.ENTITY_IMAGE_CODEC
            );
}
