package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

/**
 * Server-to-client payload for synchronizing a player's movement points.
 */
public record MovementPointsPayloadS2C(int movementPoints) implements CustomPacketPayload {

    public static final Type<MovementPointsPayloadS2C> TYPE = new Type<>(NetworkConstants.MOVEMENT_POINTS_S2C);

    public static final StreamCodec<RegistryFriendlyByteBuf, MovementPointsPayloadS2C> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> buf.writeInt(payload.movementPoints),
                    buf -> new MovementPointsPayloadS2C(buf.readInt())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
