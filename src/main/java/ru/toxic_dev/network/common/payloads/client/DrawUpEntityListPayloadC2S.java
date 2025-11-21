package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

public record DrawUpEntityListPayloadC2S(UUID encounterUUID, int radius) implements CustomPayload {
    public static final CustomPayload.Id<DrawUpEntityListPayloadC2S> ID =
            new CustomPayload.Id<>(NetworkConstants.ENCOUNTER_C2S_DRAW_UP_ENTITY_LIST);

    public static final PacketCodec<PacketByteBuf, DrawUpEntityListPayloadC2S> CODEC =
            PacketCodec.of(
                    (payload, buf) -> {
                        buf.writeUuid(payload.encounterUUID());
                        buf.writeInt(payload.radius);
                    },
                    buf -> new DrawUpEntityListPayloadC2S(
                            buf.readUuid(),
                            buf.readInt()
                    )
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
