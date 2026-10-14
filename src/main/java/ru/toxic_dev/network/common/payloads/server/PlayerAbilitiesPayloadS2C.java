package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.abilities.Ability;

import java.util.ArrayList;

public record PlayerAbilitiesPayloadS2C(ArrayList<Ability> abilities) implements CustomPacketPayload {

    public static final Type<PlayerAbilitiesPayloadS2C> TYPE = new Type<>(NetworkConstants.PLAYER_S2C_FRS_ABILITIES);

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerAbilitiesPayloadS2C> STREAM_CODEC =
            StreamCodec.composite(
                    Ability.ABILITY_LIST_CODEC,
                    PlayerAbilitiesPayloadS2C::abilities,
                    PlayerAbilitiesPayloadS2C::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}