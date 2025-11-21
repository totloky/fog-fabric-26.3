package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.List;
import java.util.UUID;

public record EncounterContentPayloadS2C(UUID encounterUUID, List<Integer> gmIdList, List<Integer> entityIdList) implements CustomPayload {
    public static final CustomPayload.Id<EncounterContentPayloadS2C> ID =
            new CustomPayload.Id<>(NetworkConstants.ENCOUNTER_S2C_CONTENT);

    public static final PacketCodec<PacketByteBuf, EncounterContentPayloadS2C> CODEC =
            PacketCodec.of(
                    (payload, buf) -> {
                        buf.writeUuid(payload.encounterUUID());
                        buf.writeCollection(payload.gmIdList(), PacketByteBuf::writeInt);
                        buf.writeCollection(payload.entityIdList(), PacketByteBuf::writeInt);
                    },
                    buf -> new EncounterContentPayloadS2C(
                         buf.readUuid(),
                         buf.readList(PacketByteBuf::readInt),
                         buf.readList(PacketByteBuf::readInt)
                    )
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
