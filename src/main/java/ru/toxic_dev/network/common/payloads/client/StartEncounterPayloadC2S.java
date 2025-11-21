package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

public record StartEncounterPayloadC2S(UUID encounterUUID) implements CustomPayload {
    public static final CustomPayload.Id<StartEncounterPayloadC2S> ID =
            new CustomPayload.Id<>(NetworkConstants.ENCOUNTER_C2S_START);

    public static final PacketCodec<PacketByteBuf, StartEncounterPayloadC2S> CODEC =
            PacketCodec.of(
                    (payload, buf) -> buf.writeUuid(payload.encounterUUID()),
                    buf -> new StartEncounterPayloadC2S(
                            buf.readUuid()
                    )
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
