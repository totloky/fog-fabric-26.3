package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

/**
 * Server-to-client payload for notifying that an encounter has started.
 *
 * @param encounterUUID the UUID of the encounter that started
 */
public record EncounterStartPayloadS2C(UUID encounterUUID) implements CustomPacketPayload {

    public static final Type<EncounterStartPayloadS2C> TYPE = new Type<>(NetworkConstants.ENCOUNTER_S2C_START);

    public static final StreamCodec<RegistryFriendlyByteBuf, EncounterStartPayloadS2C> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> buf.writeUUID(payload.encounterUUID),
                    buf -> new EncounterStartPayloadS2C(buf.readUUID())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}