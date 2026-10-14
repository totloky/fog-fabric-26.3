package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.network.common.payloads.client.AbilityUsagePayloadC2S;
import ru.toxic_dev.ttrpg.abilities.Ability;
import ru.toxic_dev.ttrpg.abilities.ManaPoolContainer;
import ru.toxic_dev.ttrpg.attributes.AttributesContainer;
import ru.toxic_dev.ttrpg.attributes.EncounterData;

import java.util.Optional;
import java.util.UUID;

/**
 * Server-to-client payload for synchronizing a player's FRS attributes.
 * Contains all character stats, health, mana, weight, actions, and encounter state.
 *
 * @param container the FrsAttributesContainer containing all player attribute data
 */
public record PlayerAttributesPayloadS2C(AttributesContainer container) implements CustomPacketPayload {

    public static final Type<PlayerAttributesPayloadS2C> TYPE = new Type<>(NetworkConstants.PLAYER_S2C_FRS_ATTRIBUTES_CONTAINER);

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerAttributesPayloadS2C> STREAM_CODEC =
            StreamCodec.composite(
                    AttributesContainer.ATTRIBUTES_CONTAINER_STREAM_CODEC,
                    PlayerAttributesPayloadS2C::container,
                    PlayerAttributesPayloadS2C::new
            );

    /**
     * Reads and determines the active encounter UUID from the buffer if present.
     *
     * @param buf the buffer to read from
     * @return the encounter UUID or null if not present
     */
    public static UUID determinateActiveEncounter(RegistryFriendlyByteBuf buf) {
        Optional<UUID> activeEncounter = Optional.empty();
        if (buf.readBoolean()) {
            activeEncounter = Optional.of(buf.readUUID());
        }
        return activeEncounter.orElse(null);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}