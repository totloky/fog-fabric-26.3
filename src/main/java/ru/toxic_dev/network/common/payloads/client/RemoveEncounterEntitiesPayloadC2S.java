package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.List;
import java.util.UUID;

/**
 * Client-to-server payload for removing entities from an encounter.
 * Sent when the GM wants to remove specific entities from the encounter.
 *
 * @param encounterUUID the UUID of the encounter
 * @param entityUuidsList the list of UUIDs of entities to remove
 */
public record RemoveEncounterEntitiesPayloadC2S(UUID encounterUUID, List<UUID> entityUuidsList) implements CustomPacketPayload {

    public static final Type<RemoveEncounterEntitiesPayloadC2S> TYPE = new Type<>(NetworkConstants.ENCOUNTER_C2S_REMOVE_ENTITIES);

    public static final StreamCodec<RegistryFriendlyByteBuf, RemoveEncounterEntitiesPayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        UUIDUtil.STREAM_CODEC.encode(buf, payload.encounterUUID());
                        UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs.list())
                                .encode(buf, payload.entityUuidsList());
                    },
                    buf -> new RemoveEncounterEntitiesPayloadC2S(
                            UUIDUtil.STREAM_CODEC.decode(buf),
                            UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf)
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}