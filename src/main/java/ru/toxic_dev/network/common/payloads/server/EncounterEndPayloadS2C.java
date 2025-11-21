package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

public record EncounterEndPayloadS2C(UUID encounterUUID) implements CustomPayload {
    public static final CustomPayload.Id<EncounterEndPayloadS2C> ID = new CustomPayload.Id<>(NetworkConstants.ENCOUNTER_S2C_END);

    public static final PacketCodec<PacketByteBuf, EncounterEndPayloadS2C> CODEC =
            PacketCodec.of(
                    (payload, buf) -> buf.writeUuid(payload.encounterUUID),
                    buf -> new EncounterEndPayloadS2C(buf.readUuid())
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
