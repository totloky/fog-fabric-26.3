package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

/**
 * Client-to-server payload for requesting to move an entity backward in the encounter turn order.
 * Sent when the GM wants to reorder entities in the turn queue.
 *
 * @param encounterUUID the UUID of the encounter
 * @param entityUuid the UUID of the entity to move backward
 */
public record QueueBackwardEncounterEntityPayloadC2S(UUID encounterUUID, UUID entityUuid) implements CustomPacketPayload {

    public static final Type<QueueBackwardEncounterEntityPayloadC2S> TYPE = new Type<>(NetworkConstants.ENCOUNTER_C2S_QUEUE_BACKWARD_ENTITY);

    public static final StreamCodec<RegistryFriendlyByteBuf, QueueBackwardEncounterEntityPayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeUUID(payload.encounterUUID());
                        buf.writeUUID(payload.entityUuid());
                    },
                    buf -> new QueueBackwardEncounterEntityPayloadC2S(
                            buf.readUUID(),
                            buf.readUUID()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}