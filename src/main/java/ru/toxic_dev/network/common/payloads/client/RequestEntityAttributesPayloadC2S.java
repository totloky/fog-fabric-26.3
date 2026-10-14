package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.attributes.AttributesContainer;

import java.util.UUID;

public record RequestEntityAttributesPayloadC2S(UUID entity) implements CustomPacketPayload {

    public static final Type<RequestEntityAttributesPayloadC2S> TYPE = new Type<>(NetworkConstants.ATTRIBUTES_C2S_REQUEST);

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestEntityAttributesPayloadC2S> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC,
                    RequestEntityAttributesPayloadC2S::entity,
                    RequestEntityAttributesPayloadC2S::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
