package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

public record EncounterStartPayloadS2C(UUID encounterUUID) implements CustomPayload {
    public static final CustomPayload.Id<EncounterStartPayloadS2C> ID = new CustomPayload.Id<>(NetworkConstants.ENCOUNTER_S2C_START);

    public static final PacketCodec<PacketByteBuf, EncounterStartPayloadS2C> CODEC =
            PacketCodec.of(
                    (payload, buf) -> buf.writeUuid(payload.encounterUUID),
                    buf -> new EncounterStartPayloadS2C(buf.readUuid())
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
