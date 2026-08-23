package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import ru.toxic_dev.network.common.NetworkConstants;

public record ItemStackAbilityPayloadC2S(ItemStack stack) implements CustomPacketPayload {
    public static final Type<ItemStackAbilityPayloadC2S> TYPE = new Type<>(NetworkConstants.WEAPON_C2S_ABILITY);

    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStackAbilityPayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, payload.stack());
                    },
                    buf -> new ItemStackAbilityPayloadC2S(
                            ItemStack.OPTIONAL_STREAM_CODEC.decode(buf)
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
