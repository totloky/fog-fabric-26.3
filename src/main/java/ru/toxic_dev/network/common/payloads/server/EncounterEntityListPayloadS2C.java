package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;

import java.util.List;

public record EncounterEntityListPayloadS2C(List<EncounterEntityImage> entityImages) implements CustomPayload {
    public static final CustomPayload.Id<EncounterEntityListPayloadS2C> ID = new CustomPayload.Id<>(NetworkConstants.ENCOUNTER_S2C_ENTITY_LIST);

    public static final PacketCodec<PacketByteBuf, EncounterEntityListPayloadS2C> CODEC =
            PacketCodec.tuple(
                    EncounterEntityImage.ENTITY_IMAGES_LIST_CODEC,
                    EncounterEntityListPayloadS2C::entityImages,
                    EncounterEntityListPayloadS2C::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
