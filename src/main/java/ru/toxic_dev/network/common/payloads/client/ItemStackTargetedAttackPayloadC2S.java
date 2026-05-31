package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.WeaponActionTypes;

import java.util.UUID;

public record ItemStackTargetedAttackPayloadC2S(ItemStack stack, WeaponActionTypes actionType, UUID targetUuid) implements CustomPacketPayload {
    public static final Type<ItemStackTargetedAttackPayloadC2S> TYPE = new Type<>(NetworkConstants.WEAPON_TARGETED_INTERACTION);

    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStackTargetedAttackPayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, payload.stack());
                        buf.writeEnum(payload.actionType());
                        buf.writeUUID(payload.targetUuid());
                    },
                    buf -> new ItemStackTargetedAttackPayloadC2S(
                            ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
                            buf.readEnum(WeaponActionTypes.class),
                            buf.readUUID()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
