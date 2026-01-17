package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.List;
import java.util.UUID;

public record AddEntitiesToEncounterPayloadC2S(UUID encounterUUID, List<UUID> entityUuidsList) implements CustomPayload {
    public static final CustomPayload.Id<AddEntitiesToEncounterPayloadC2S> ID =
            new CustomPayload.Id<>(NetworkConstants.ENCOUNTER_C2S_ADD_ENTITIES);

    public static final PacketCodec<PacketByteBuf, AddEntitiesToEncounterPayloadC2S> CODEC =
            PacketCodec.of(
                    (payload, buf) -> {
                        buf.writeUuid(payload.encounterUUID());
                        buf.writeCollection(payload.entityUuidsList, (buffer, uuid) -> buffer.writeUuid(uuid));
                    },
                    buf -> new AddEntitiesToEncounterPayloadC2S(
                            buf.readUuid(),
                            buf.readList(buffer -> buffer.readUuid())
                    )
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
