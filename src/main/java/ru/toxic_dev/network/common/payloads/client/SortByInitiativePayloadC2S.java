package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

/**
 * Client-to-server payload for requesting to sort encounter entities by initiative.
 * Sent when the GM wants to order the turn queue based on initiative rolls.
 *
 * @param encounterUUID the UUID of the encounter
 */
public record SortByInitiativePayloadC2S(UUID encounterUUID) implements CustomPacketPayload {

    public static final Type<SortByInitiativePayloadC2S> TYPE = new Type<>(NetworkConstants.ENCOUNTER_C2S_SORT_BY_INITIATIVE);

    public static final StreamCodec<RegistryFriendlyByteBuf, SortByInitiativePayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> buf.writeUUID(payload.encounterUUID()),
                    buf -> new SortByInitiativePayloadC2S(buf.readUUID())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
