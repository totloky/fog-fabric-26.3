package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

/**
 * Client-to-server payload sent when a player responds to an encounter event notification.
 * Indicates that the player has acknowledged the event and is ready to continue.
 */
public record EncounterEventResponsePayloadC2S(UUID encounterUuid, UUID sourceUuid, UUID targetUuid, boolean doAction) implements CustomPacketPayload {
    public static final Type<EncounterEventResponsePayloadC2S> TYPE = new Type<>(NetworkConstants.ENCOUNTER_EVENT_RESPONSE_C2S);

    public static final StreamCodec<RegistryFriendlyByteBuf, EncounterEventResponsePayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeUUID(payload.encounterUuid());
                        buf.writeUUID(payload.sourceUuid());
                        buf.writeUUID(payload.targetUuid());
                        buf.writeBoolean(payload.doAction());
                    },
                    buf -> new EncounterEventResponsePayloadC2S(
                            buf.readUUID(),
                            buf.readUUID(),
                            buf.readUUID(),
                            buf.readBoolean()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
