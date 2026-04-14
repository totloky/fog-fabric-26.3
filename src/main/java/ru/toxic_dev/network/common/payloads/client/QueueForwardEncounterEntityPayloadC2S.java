package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

/**
 * Client-to-server payload for requesting to move an entity forward in the encounter turn order.
 * Sent when the GM wants to reorder entities in the turn queue.
 *
 * @param encounterUUID the UUID of the encounter
 * @param entityUuid the UUID of the entity to move forward
 */
public record QueueForwardEncounterEntityPayloadC2S(UUID encounterUUID, UUID entityUuid) implements CustomPacketPayload {

    public static final Type<QueueForwardEncounterEntityPayloadC2S> TYPE = new Type<>(NetworkConstants.ENCOUNTER_C2S_QUEUE_FORWARD_ENTITY);

    public static final StreamCodec<RegistryFriendlyByteBuf, QueueForwardEncounterEntityPayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeUUID(payload.encounterUUID());
                        buf.writeUUID(payload.entityUuid());
                    },
                    buf -> new QueueForwardEncounterEntityPayloadC2S(
                            buf.readUUID(),
                            buf.readUUID()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}