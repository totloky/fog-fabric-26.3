package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.List;
import java.util.UUID;

public record RemoveEncounterEntitiesPayloadC2S(UUID encounterUUID, List<UUID> entityUuidsList) implements CustomPayload {
    public static final Id<RemoveEncounterEntitiesPayloadC2S> ID =
            new Id<>(NetworkConstants.ENCOUNTER_C2S_REMOVE_ENTITIES);

    public static final PacketCodec<PacketByteBuf, RemoveEncounterEntitiesPayloadC2S> CODEC =
            PacketCodec.of(
                    (payload, buf) -> {
                        buf.writeUuid(payload.encounterUUID());
                        buf.writeCollection(payload.entityUuidsList, (buffer, uuid) -> buffer.writeUuid(uuid));
                    },
                    buf -> new RemoveEncounterEntitiesPayloadC2S(
                            buf.readUuid(),
                            buf.readList(buffer -> buffer.readUuid())
                    )
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
