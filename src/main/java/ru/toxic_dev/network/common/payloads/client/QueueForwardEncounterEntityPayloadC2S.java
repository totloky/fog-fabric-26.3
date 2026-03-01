package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

public record QueueForwardEncounterEntityPayloadC2S(UUID encounterUUID, UUID entityUuid) implements CustomPayload {
    public static final CustomPayload.Id<QueueForwardEncounterEntityPayloadC2S> ID =
            new CustomPayload.Id<>(NetworkConstants.ENCOUNTER_C2S_QUEUE_FORWARD_ENTITY);

    public static final PacketCodec<PacketByteBuf, QueueForwardEncounterEntityPayloadC2S> CODEC =
            PacketCodec.of(
                    (payload, buf) -> {
                        buf.writeUuid(payload.encounterUUID());
                        buf.writeUuid(payload.entityUuid());
                    },
                    buf -> new QueueForwardEncounterEntityPayloadC2S(
                            buf.readUuid(),
                            buf.readUuid()
                    )
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
