package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.attributes.StrictStats;

/**
 * Client-to-server payload for requesting a stat roll.
 * Sent when a player wants to roll a specific character stat.
 *
 * @param stat the Stats enum value representing which stat to roll
 */
public record RollStatPayloadC2S(StrictStats stat) implements CustomPacketPayload {

    public static final Type<RollStatPayloadC2S> TYPE = new Type<>(NetworkConstants.ROLL_STAT);

    public static final StreamCodec<RegistryFriendlyByteBuf, RollStatPayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> buf.writeEnum(payload.stat),
                    buf -> new RollStatPayloadC2S(buf.readEnum(StrictStats.class))
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}