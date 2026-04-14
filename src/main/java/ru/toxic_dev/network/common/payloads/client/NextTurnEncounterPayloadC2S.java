package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

/**
 * Client-to-server payload for requesting to advance to the next turn in an encounter.
 * Sent by the GM or the current turn owner.
 *
 * @param encounterUUID the UUID of the encounter to advance
 */
public record NextTurnEncounterPayloadC2S(UUID encounterUUID) implements CustomPacketPayload {

    public static final Type<NextTurnEncounterPayloadC2S> TYPE = new Type<>(NetworkConstants.ENCOUNTER_C2S_NEXT_TURN);

    public static final StreamCodec<RegistryFriendlyByteBuf, NextTurnEncounterPayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> buf.writeUUID(payload.encounterUUID()),
                    buf -> new NextTurnEncounterPayloadC2S(buf.readUUID())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}