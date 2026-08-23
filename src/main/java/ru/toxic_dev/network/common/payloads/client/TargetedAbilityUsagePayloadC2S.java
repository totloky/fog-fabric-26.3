package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.abilities.Ability;

import java.util.UUID;

public record TargetedAbilityUsagePayloadC2S(Ability ability, UUID targetUuid) implements CustomPacketPayload {
    public static final Type<TargetedAbilityUsagePayloadC2S> TYPE = new Type<>(NetworkConstants.TARGETED_ABILITY_C2S);

    private static final StreamCodec<RegistryFriendlyByteBuf, UUID> UUID_CODEC = StreamCodec.of(
            (buf, uuid) -> {
                buf.writeUUID(uuid);
            },
            buf -> buf.readUUID()
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, TargetedAbilityUsagePayloadC2S> STREAM_CODEC =
            StreamCodec.composite(
                    Ability.ABILITY_CODEC,
                    TargetedAbilityUsagePayloadC2S::ability,
                    UUID_CODEC,
                    TargetedAbilityUsagePayloadC2S::targetUuid,
                    TargetedAbilityUsagePayloadC2S::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
