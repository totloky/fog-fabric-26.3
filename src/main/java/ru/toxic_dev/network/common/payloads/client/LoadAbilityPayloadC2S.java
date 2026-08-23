package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.abilities.Ability;

public record LoadAbilityPayloadC2S(Ability ability) implements CustomPacketPayload {
    public static final Type<LoadAbilityPayloadC2S> TYPE = new Type<>(NetworkConstants.LOAD_ABILITY_C2S);

    public static final StreamCodec<RegistryFriendlyByteBuf, LoadAbilityPayloadC2S> STREAM_CODEC =
            StreamCodec.composite(
                    Ability.ABILITY_CODEC,
                    LoadAbilityPayloadC2S::ability,
                    LoadAbilityPayloadC2S::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
