package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

/**
 * Client-to-server payload for requesting a list of entities near a player.
 * Used to draw up available entities that can be added to an encounter.
 *
 * @param encounterUUID the UUID of the encounter
 * @param radius the radius in blocks to search for entities
 */
public record DrawUpEntityListPayloadC2S(UUID encounterUUID, int radius) implements CustomPacketPayload {

    public static final Type<DrawUpEntityListPayloadC2S> TYPE = new Type<>(NetworkConstants.ENCOUNTER_C2S_DRAW_UP_ENTITY_LIST);

    public static final StreamCodec<RegistryFriendlyByteBuf, DrawUpEntityListPayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeUUID(payload.encounterUUID());
                        buf.writeInt(payload.radius);
                    },
                    buf -> new DrawUpEntityListPayloadC2S(
                            buf.readUUID(),
                            buf.readInt()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}