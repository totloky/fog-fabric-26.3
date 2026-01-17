package ru.toxic_dev.network.common.payloads.server;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record EncounterContentPayloadS2C(UUID encounterUUID, List<Integer> gmIdList, List<EncounterEntityImage> entityImages) implements CustomPayload {
    public static final CustomPayload.Id<EncounterContentPayloadS2C> ID =
            new CustomPayload.Id<>(NetworkConstants.ENCOUNTER_S2C_CONTENT);


    private static final PacketCodec<PacketByteBuf, UUID> UUID_CODEC = PacketCodec.of(
            (uuid, buf) -> {
                    buf.writeUuid(uuid);
                },
            buf -> buf.readUuid()
            );


    private static final PacketCodec<ByteBuf, List<Integer>> INTEGER_LIST_CODEC =
            PacketCodecs.collection(
                    ArrayList::new,
                    PacketCodecs.INTEGER
            );


    public static final PacketCodec<PacketByteBuf, EncounterContentPayloadS2C> CODEC =
            PacketCodec.tuple(
                    UUID_CODEC,
                    EncounterContentPayloadS2C::encounterUUID,
                    INTEGER_LIST_CODEC,
                    EncounterContentPayloadS2C::gmIdList,
                    EncounterEntityImage.ENTITY_IMAGES_LIST_CODEC,
                    EncounterContentPayloadS2C::entityImages,
                    EncounterContentPayloadS2C::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
