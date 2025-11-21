package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

public record DrawUpEncounterListPayloadC2S(UUID encounterUUID, int radius) implements CustomPayload {
    public static final CustomPayload.Id<DrawUpEncounterListPayloadC2S> ID =
            new CustomPayload.Id<>(NetworkConstants.ENCOUNTER_C2S_DRAW_UP_ENCOUNTER_LIST);

    public static final PacketCodec<PacketByteBuf, DrawUpEncounterListPayloadC2S> CODEC =
            PacketCodec.of(
                    (payload, buf) -> {
                        buf.writeUuid(payload.encounterUUID());
                        buf.writeInt(payload.radius);
                    },
                    buf -> new DrawUpEncounterListPayloadC2S(
                            buf.readUuid(),
                            buf.readInt()
                    )
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
