package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.abilities.Ability;
import ru.toxic_dev.ttrpg.attributes.AttributesContainer;

import java.util.ArrayList;
import java.util.UUID;

public record EntityAttributesPayloadS2C(UUID entityUuid, AttributesContainer attributes, ArrayList<Ability> abilities) implements CustomPacketPayload {

    public static final Type<EntityAttributesPayloadS2C> TYPE = new Type<>(NetworkConstants.ENTITY_S2C_FRS_ATTRIBUTES);

    public static final StreamCodec<RegistryFriendlyByteBuf, EntityAttributesPayloadS2C> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC,
                    EntityAttributesPayloadS2C::entityUuid,
                    AttributesContainer.ATTRIBUTES_CONTAINER_STREAM_CODEC,
                    EntityAttributesPayloadS2C::attributes,
                    Ability.ABILITY_LIST_CODEC,
                    EntityAttributesPayloadS2C::abilities,
                    EntityAttributesPayloadS2C::new
            );

    private static @NotNull StreamCodec<RegistryFriendlyByteBuf, EntityAttributesPayloadS2C> getStreamCodec() {
        return STREAM_CODEC;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
