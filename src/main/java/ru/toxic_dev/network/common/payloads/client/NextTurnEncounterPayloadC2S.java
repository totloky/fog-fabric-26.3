package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

public record NextTurnEncounterPayloadC2S(UUID encounterUUID) implements CustomPayload {
    public static final CustomPayload.Id<NextTurnEncounterPayloadC2S> ID =
            new CustomPayload.Id<>(NetworkConstants.ENCOUNTER_C2S_NEXT_TURN);

    public static final PacketCodec<PacketByteBuf, NextTurnEncounterPayloadC2S> CODEC =
            PacketCodec.of(
                    (payload, buf) -> buf.writeUuid(payload.encounterUUID()),
                    buf -> new NextTurnEncounterPayloadC2S(
                            buf.readUuid()
                    )
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
