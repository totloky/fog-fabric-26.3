package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.UUID;

public record ItemStackTargetedAbilityPayloadC2S(ItemStack stack, UUID targetUuid) implements CustomPacketPayload {
    public static final Type<ItemStackTargetedAbilityPayloadC2S> TYPE = new Type<>(NetworkConstants.WEAPON_C2S_TARGETED_ABILITY);

    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStackTargetedAbilityPayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, payload.stack());
                        buf.writeUUID(payload.targetUuid());
                    },
                    buf -> new ItemStackTargetedAbilityPayloadC2S(
                            ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
                            buf.readUUID()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
