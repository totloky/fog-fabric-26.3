package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

public record QueueForwardEncounterEntityS2C(UUID encounterUuid, UUID entityUuid) implements CustomPayload {
    public static final Id<QueueForwardEncounterEntityS2C> ID = new Id<>(NetworkConstants.ENCOUNTER_S2C_QUEUE_FORWARD_ENTITY);

    public static final PacketCodec<PacketByteBuf, QueueForwardEncounterEntityS2C> CODEC =
            PacketCodec.of(
                    (payload, buf) ->
                    {
                        buf.writeUuid(payload.encounterUuid);
                        buf.writeUuid(payload.entityUuid);
                    },
                    buf -> new QueueForwardEncounterEntityS2C(
                            buf.readUuid(),
                            buf.readUuid()
                    )
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
