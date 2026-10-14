package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.attributes.AttributesContainer;

import java.util.UUID;

public record AssignAttributesToEntityPayloadC2S(UUID entity, AttributesContainer container) implements CustomPacketPayload {

    public static final Type<AssignAttributesToEntityPayloadC2S> TYPE = new Type<>(NetworkConstants.ATTRIBUTES_C2S_ASSIGN);

    public static final StreamCodec<RegistryFriendlyByteBuf, AssignAttributesToEntityPayloadC2S> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC,
                    AssignAttributesToEntityPayloadC2S::entity,
                    AttributesContainer.ATTRIBUTES_CONTAINER_STREAM_CODEC,
                    AssignAttributesToEntityPayloadC2S::container,
                    AssignAttributesToEntityPayloadC2S::new
            );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
