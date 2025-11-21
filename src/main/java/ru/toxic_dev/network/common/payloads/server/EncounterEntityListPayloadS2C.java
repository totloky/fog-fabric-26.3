package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.List;

public record EncounterEntityListPayloadS2C(List<Integer> entityIdList) implements CustomPayload {
    public static final CustomPayload.Id<EncounterEntityListPayloadS2C> ID = new CustomPayload.Id<>(NetworkConstants.ENCOUNTER_S2C_ENTITY_LIST);

    public static final PacketCodec<PacketByteBuf, EncounterEntityListPayloadS2C> CODEC =
            PacketCodec.of(
                    (payload, buf) -> buf.writeCollection(payload.entityIdList(), PacketByteBuf::writeInt),
                    buf -> new EncounterEntityListPayloadS2C(buf.readList(PacketByteBuf::readInt))
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
