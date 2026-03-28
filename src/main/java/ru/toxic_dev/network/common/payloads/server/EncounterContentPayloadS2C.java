package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record EncounterContentPayloadS2C(UUID encounterUUID, List<UUID> gmUuidList, List<EncounterEntityImage> entityImages, boolean inProgress) implements CustomPayload {
    public static final CustomPayload.Id<EncounterContentPayloadS2C> ID =
            new CustomPayload.Id<>(NetworkConstants.ENCOUNTER_S2C_CONTENT);


    private static final PacketCodec<PacketByteBuf, UUID> UUID_CODEC = PacketCodec.of(
            (uuid, buf) -> {
                buf.writeUuid(uuid);
            },
            buf -> buf.readUuid()
    );

    private static final PacketCodec<PacketByteBuf, Boolean> BOOLEAN_CODEC = PacketCodec.of(
            (bool, buf) -> {
                    buf.writeBoolean(bool);
                },
            PacketByteBuf::readBoolean
            );

    private static final PacketCodec<PacketByteBuf, List<UUID>> UUID_LIST_CODEC =
            PacketCodecs.collection(
                    ArrayList::new,
                    UUID_CODEC
            );


    public static final PacketCodec<PacketByteBuf, EncounterContentPayloadS2C> CODEC =
            PacketCodec.tuple(
                    UUID_CODEC,
                    EncounterContentPayloadS2C::encounterUUID,
                    UUID_LIST_CODEC,
                    EncounterContentPayloadS2C::gmUuidList,
                    EncounterEntityImage.ENTITY_IMAGES_LIST_CODEC,
                    EncounterContentPayloadS2C::entityImages,
                    BOOLEAN_CODEC,
                    EncounterContentPayloadS2C::inProgress,
                    EncounterContentPayloadS2C::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
