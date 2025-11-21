package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.Stats;

public record RollStatPayloadC2S(Stats stat) implements CustomPayload {
    public static final CustomPayload.Id<RollStatPayloadC2S> ID =
            new CustomPayload.Id<>(NetworkConstants.ROLL_STAT);

    public static final PacketCodec<PacketByteBuf, RollStatPayloadC2S> CODEC =
            PacketCodec.of(
                    (payload, buf) -> buf.writeEnumConstant(payload.stat),
                    buf -> new RollStatPayloadC2S(
                            buf.readEnumConstant(Stats.class)
                    )
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
