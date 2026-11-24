package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.encounter.EncounterEventType;

import java.util.UUID;

/**
 * Server-to-client payload sent when a player needs to respond to an encounter event.
 * Triggers the encounter event modal screen on the client.
 * Can be used for attacks, initiative rolls, saving throws, etc.
 */
public record EncounterEventPayloadS2C(UUID encounterUuid, UUID sourceUuid, UUID targetUuid, String sourceName, EncounterEventType eventType) implements CustomPacketPayload {
    public static final Type<EncounterEventPayloadS2C> TYPE = new Type<>(NetworkConstants.ENCOUNTER_EVENT_S2C);

    public static final StreamCodec<RegistryFriendlyByteBuf, EncounterEventPayloadS2C> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeUUID(payload.encounterUuid());
                        buf.writeUUID(payload.sourceUuid());
                        buf.writeUUID(payload.targetUuid());
                        buf.writeUtf(payload.sourceName());
                        buf.writeEnum(payload.eventType());
                    },
                    buf -> new EncounterEventPayloadS2C(
                            buf.readUUID(),
                            buf.readUUID(),
                            buf.readUUID(),
                            buf.readUtf(),
                            buf.readEnum(EncounterEventType.class)
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
