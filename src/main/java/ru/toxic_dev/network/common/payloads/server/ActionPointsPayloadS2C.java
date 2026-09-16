package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

/**
 * Server-to-client payload for synchronizing a player's action points.
 */
public record ActionPointsPayloadS2C(float actions) implements CustomPacketPayload {

    public static final Type<ActionPointsPayloadS2C> TYPE = new Type<>(NetworkConstants.ACTION_POINTS_S2C);

    public static final StreamCodec<RegistryFriendlyByteBuf, ActionPointsPayloadS2C> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> buf.writeFloat(payload.actions),
                    buf -> new ActionPointsPayloadS2C(buf.readFloat())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
