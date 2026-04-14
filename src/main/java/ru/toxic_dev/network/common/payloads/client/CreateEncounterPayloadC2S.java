package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

/**
 * Client-to-server payload for requesting to create a new encounter.
 * Sent by a GM to initialize a new encounter session.
 * This payload carries no additional data.
 */
public record CreateEncounterPayloadC2S() implements CustomPacketPayload {

    public static final Type<CreateEncounterPayloadC2S> TYPE = new Type<>(NetworkConstants.ENCOUNTER_C2S_CREATE);

    public static final StreamCodec<RegistryFriendlyByteBuf, CreateEncounterPayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {},
                    buf -> new CreateEncounterPayloadC2S()
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}