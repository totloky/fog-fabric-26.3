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
 * Client-to-server payload for requesting initiative rolls from selected entities.
 * Sent when the GM wants to re-roll initiative for specific selected entities.
 *
 * @param encounterUUID the UUID of the encounter
 * @param selectedEntityUuids the list of UUIDs of selected entities to roll initiative for
 */
public record RequestSelectedInitiativeRollPayloadC2S(UUID encounterUUID, List<UUID> selectedEntityUuids) implements CustomPacketPayload {

    public static final Type<RequestSelectedInitiativeRollPayloadC2S> TYPE = new Type<>(NetworkConstants.ENCOUNTER_C2S_REQUEST_SELECTED_INITIATIVE);

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestSelectedInitiativeRollPayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        UUIDUtil.STREAM_CODEC.encode(buf, payload.encounterUUID());
                        UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, payload.selectedEntityUuids());
                    },
                    buf -> new RequestSelectedInitiativeRollPayloadC2S(
                            UUIDUtil.STREAM_CODEC.decode(buf),
                            UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf)
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
