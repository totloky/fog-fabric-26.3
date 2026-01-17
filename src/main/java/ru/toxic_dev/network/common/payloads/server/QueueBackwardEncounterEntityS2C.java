package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

public record QueueBackwardEncounterEntityS2C(UUID encounterUUID, int entityId) implements CustomPayload {
    public static final Id<QueueBackwardEncounterEntityS2C> ID = new Id<>(NetworkConstants.ENCOUNTER_S2C_QUEUE_BACKWARD_ENTITY);

    public static final PacketCodec<PacketByteBuf, QueueBackwardEncounterEntityS2C> CODEC =
            PacketCodec.of(
                    (payload, buf) ->
                    {
                        buf.writeUuid(payload.encounterUUID);
                        buf.writeInt(payload.entityId);
                    },
                    buf -> new QueueBackwardEncounterEntityS2C(
                            buf.readUuid(),
                            buf.readInt()
                    )
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
