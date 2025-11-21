package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;

public record CreateEncounterPayloadC2S() implements CustomPayload {
    public static final CustomPayload.Id<CreateEncounterPayloadC2S> ID =
            new CustomPayload.Id<>(NetworkConstants.ENCOUNTER_C2S_CREATE);

    public static final PacketCodec<PacketByteBuf, CreateEncounterPayloadC2S> CODEC =
            PacketCodec.of(
                    (payload, buf) -> {},
                    buf -> new CreateEncounterPayloadC2S()
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}