package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;

public record PlayerRolePayloadS2C(int permissionLevel) implements CustomPayload {
    public static final Id<PlayerRolePayloadS2C> ID = new Id<>(NetworkConstants.ROLE_LEVEL);

    public static final PacketCodec<PacketByteBuf, PlayerRolePayloadS2C> CODEC =
            PacketCodec.of(
                    (payload, buf) -> buf.writeInt(payload.permissionLevel),
                    buf -> new PlayerRolePayloadS2C(buf.readInt())
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
