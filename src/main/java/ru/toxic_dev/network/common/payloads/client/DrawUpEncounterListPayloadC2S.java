package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

/**
 * Client-to-server payload for requesting to refresh the entire encounter list with nearby entities.
 * Used to completely rebuild the encounter entity list based on a radius search.
 *
 * @param encounterUUID the UUID of the encounter
 * @param radius the radius in blocks to search for entities
 */
public record DrawUpEncounterListPayloadC2S(UUID encounterUUID, int radius) implements CustomPacketPayload {

    public static final Type<DrawUpEncounterListPayloadC2S> TYPE = new Type<>(NetworkConstants.ENCOUNTER_C2S_DRAW_UP_ENCOUNTER_LIST);

    public static final StreamCodec<RegistryFriendlyByteBuf, DrawUpEncounterListPayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeUUID(payload.encounterUUID());
                        buf.writeInt(payload.radius);
                    },
                    buf -> new DrawUpEncounterListPayloadC2S(
                            buf.readUUID(),
                            buf.readInt()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}