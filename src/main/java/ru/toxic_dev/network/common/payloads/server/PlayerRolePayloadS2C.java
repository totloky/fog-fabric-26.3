package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

/**
 * Server-to-client payload for sending a player's permission role level.
 * Used to synchronize client-side UI elements based on player permissions.
 *
 * @param permissionLevel the numeric permission level (0-4, where 4 is owner, 0 is default)
 */
public record PlayerRolePayloadS2C(int permissionLevel) implements CustomPacketPayload {

    public static final Type<PlayerRolePayloadS2C> TYPE = new Type<>(NetworkConstants.ROLE_LEVEL);

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerRolePayloadS2C> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> buf.writeInt(payload.permissionLevel),
                    buf -> new PlayerRolePayloadS2C(buf.readInt())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}