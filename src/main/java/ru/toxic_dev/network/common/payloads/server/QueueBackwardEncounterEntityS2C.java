package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

/**
 * Server-to-client payload for notifying that an entity has been queued backward in the encounter turn order.
 *
 * @param encounterUuid the UUID of the encounter
 * @param entityUuid the UUID of the entity being moved backward
 */
public record QueueBackwardEncounterEntityS2C(UUID encounterUuid, UUID entityUuid) implements CustomPacketPayload {

    public static final Type<QueueBackwardEncounterEntityS2C> TYPE = new Type<>(NetworkConstants.ENCOUNTER_S2C_QUEUE_BACKWARD_ENTITY);

    public static final StreamCodec<RegistryFriendlyByteBuf, QueueBackwardEncounterEntityS2C> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeUUID(payload.encounterUuid);
                        buf.writeUUID(payload.entityUuid);
                    },
                    buf -> new QueueBackwardEncounterEntityS2C(
                            buf.readUUID(),
                            buf.readUUID()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}