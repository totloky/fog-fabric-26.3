package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

/**
 * Client-to-server payload for requesting initiative rolls from all participants.
 * Sent when the GM initiates an initiative roll phase.
 *
 * @param encounterUUID the UUID of the encounter
 */
public record RequestInitiativeRollPayloadC2S(UUID encounterUUID) implements CustomPacketPayload {

    public static final Type<RequestInitiativeRollPayloadC2S> TYPE = new Type<>(NetworkConstants.ENCOUNTER_C2S_REQUEST_INITIATIVE);

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestInitiativeRollPayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> buf.writeUUID(payload.encounterUUID()),
                    buf -> new RequestInitiativeRollPayloadC2S(buf.readUUID())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
