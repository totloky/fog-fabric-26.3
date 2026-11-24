package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.encounter.EncounterState;

import java.util.UUID;

/**
 * Server-to-client payload for sending encounter state updates.
 * Contains encounter UUID and the current state of the encounter.
 *
 * @param encounterUUID the UUID of the encounter
 * @param state the current state of the encounter (NORMAL, WAITING_FOR_INITIATIVE, etc.)
 */
public record EncounterStatePayloadS2C(UUID encounterUUID, EncounterState state) implements CustomPacketPayload {

    public static final Type<EncounterStatePayloadS2C> TYPE = new Type<>(NetworkConstants.ENCOUNTER_S2C_STATE);

    private static final StreamCodec<RegistryFriendlyByteBuf, UUID> UUID_CODEC = StreamCodec.of(
            (buf, uuid) -> {
                buf.writeUUID(uuid);
            },
            buf -> buf.readUUID()
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, EncounterStatePayloadS2C> STREAM_CODEC =
            StreamCodec.composite(
                    UUID_CODEC,
                    EncounterStatePayloadS2C::encounterUUID,
                    EncounterState.STREAM_CODEC,
                    EncounterStatePayloadS2C::state,
                    EncounterStatePayloadS2C::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
