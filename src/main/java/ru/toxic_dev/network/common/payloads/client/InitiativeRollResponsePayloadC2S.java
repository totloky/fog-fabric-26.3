package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

/**
 * Client-to-server payload for submitting an initiative roll result.
 * Sent when a player responds to an initiative roll request.
 *
 * @param encounterUUID the UUID of the encounter
 * @param playerUuid the UUID of the player submitting the roll
 */
public record InitiativeRollResponsePayloadC2S(UUID encounterUUID, UUID playerUuid) implements CustomPacketPayload {

    public static final Type<InitiativeRollResponsePayloadC2S> TYPE = new Type<>(NetworkConstants.ENCOUNTER_C2S_INITIATIVE_RESPONSE);

    public static final StreamCodec<RegistryFriendlyByteBuf, InitiativeRollResponsePayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeUUID(payload.encounterUUID());
                        buf.writeUUID(payload.playerUuid());
                    },
                    buf -> new InitiativeRollResponsePayloadC2S(
                            buf.readUUID(),
                            buf.readUUID()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
