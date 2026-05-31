package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.WeaponActionTypes;

public record ItemStackAttackPayloadC2S(ItemStack stack, WeaponActionTypes actionType) implements CustomPacketPayload {
    public static final Type<ItemStackAttackPayloadC2S> TYPE = new Type<>(NetworkConstants.WEAPON_INTERACTION);

    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStackAttackPayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, payload.stack());
                        buf.writeEnum(payload.actionType());
                    },
                    buf -> new ItemStackAttackPayloadC2S(
                            ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
                            buf.readEnum(WeaponActionTypes.class)
                    )
            );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
