package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.attributes.BoundedStats;
import ru.toxic_dev.ttrpg.attributes.StrictStats;

public record PlayerFrsBoundedAttributePayloadS2C(BoundedStats stat, float value) implements CustomPacketPayload {

    public static final Type<PlayerFrsBoundedAttributePayloadS2C> TYPE = new Type<>(NetworkConstants.PLAYER_S2C_FRS_BOUNDED_ATTRIBUTE_UPDATE);

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerFrsBoundedAttributePayloadS2C> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeEnum(payload.stat);
                        buf.writeFloat(payload.value);
                    },
                    buf -> new PlayerFrsBoundedAttributePayloadS2C(
                            buf.readEnum(BoundedStats.class),
                            buf.readFloat()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}