package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.List;
import java.util.UUID;

/**
 * Client-to-server payload for adding entities to an existing encounter.
 * Sent by the GM to add new players or mobs to the encounter.
 *
 * @param encounterUUID the UUID of the encounter to add entities to
 * @param entityUuidsList the list of UUIDs of entities to add to the encounter
 */
public record AddEntitiesToEncounterPayloadC2S(UUID encounterUUID, List<UUID> entityUuidsList) implements CustomPacketPayload {

    public static final Type<AddEntitiesToEncounterPayloadC2S> TYPE = new Type<>(NetworkConstants.ENCOUNTER_C2S_ADD_ENTITIES);

    public static final StreamCodec<RegistryFriendlyByteBuf, AddEntitiesToEncounterPayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeUUID(payload.encounterUUID());
                        buf.writeCollection(payload.entityUuidsList(), (buffer, uuid) -> buffer.writeUUID(uuid));
                    },
                    buf -> new AddEntitiesToEncounterPayloadC2S(
                            buf.readUUID(),
                            buf.readList(buffer -> buffer.readUUID())
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}