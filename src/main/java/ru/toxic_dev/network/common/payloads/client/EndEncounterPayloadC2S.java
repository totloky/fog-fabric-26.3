package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

/**
 * Client-to-server payload for requesting to end an encounter.
 * Sent by the GM or a player with sufficient permissions to terminate the encounter.
 *
 * @param encounterUUID the UUID of the encounter to end
 */
public record EndEncounterPayloadC2S(UUID encounterUUID) implements CustomPacketPayload {

    public static final Type<EndEncounterPayloadC2S> TYPE = new Type<>(NetworkConstants.ENCOUNTER_C2S_END);

    public static final StreamCodec<RegistryFriendlyByteBuf, EndEncounterPayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> buf.writeUUID(payload.encounterUUID()),
                    buf -> new EndEncounterPayloadC2S(buf.readUUID())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}