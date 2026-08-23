package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.attributes.StrictStats;

public record PlayerFrsStrictAttributePayloadS2C(StrictStats stat, int value) implements CustomPacketPayload {

    public static final Type<PlayerFrsStrictAttributePayloadS2C> TYPE = new Type<>(NetworkConstants.PLAYER_S2C_FRS_STRICT_ATTRIBUTE_UPDATE);

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerFrsStrictAttributePayloadS2C> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeEnum(payload.stat);
                        buf.writeInt(payload.value);
                    },
                    buf -> new PlayerFrsStrictAttributePayloadS2C(
                            buf.readEnum(StrictStats.class),
                            buf.readInt()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}