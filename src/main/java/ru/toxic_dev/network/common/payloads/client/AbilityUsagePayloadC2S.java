package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.abilities.Ability;

public record AbilityUsagePayloadC2S(Ability ability) implements CustomPacketPayload {
    public static final Type<AbilityUsagePayloadC2S> TYPE = new Type<>(NetworkConstants.ABILITY_C2S);

    public static final StreamCodec<RegistryFriendlyByteBuf, AbilityUsagePayloadC2S> STREAM_CODEC =
            StreamCodec.composite(
                    Ability.ABILITY_CODEC,
                    AbilityUsagePayloadC2S::ability,
                    AbilityUsagePayloadC2S::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
