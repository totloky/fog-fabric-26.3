package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;

import java.util.Optional;
import java.util.UUID;

/**
 * Server-to-client payload for synchronizing a player's FRS attributes.
 * Contains all character stats, health, mana, weight, actions, and encounter state.
 *
 * @param container the FrsAttributesContainer containing all player attribute data
 */
public record PlayerFRSAttributesPayloadS2C(FrsAttributesContainer container) implements CustomPacketPayload {

    public static final Type<PlayerFRSAttributesPayloadS2C> TYPE = new Type<>(NetworkConstants.PLAYER_S2C_FRS_ATTRIBUTES_CONTAINER);

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerFRSAttributesPayloadS2C> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeInt(payload.container.getPhysique());
                        buf.writeInt(payload.container.getFlair());
                        buf.writeInt(payload.container.getAgility());
                        buf.writeInt(payload.container.getConstitution());
                        buf.writeInt(payload.container.getMind());
                        buf.writeInt(payload.container.getSpirit());
                        buf.writeFloat(payload.container.getHealth());
                        buf.writeFloat(payload.container.getMaxHealth());
                        buf.writeFloat(payload.container.getMana());
                        buf.writeFloat(payload.container.getMaxMana());
                        buf.writeFloat(payload.container.getWeight());
                        buf.writeFloat(payload.container.getMaxWeight());
                        buf.writeFloat(payload.container.getPrimaryActions());
                        buf.writeFloat(payload.container.getSecondaryActions());

                        buf.writeBoolean(payload.container.isEncounterInProgress());
                        Optional<UUID> uuidOptional = Optional.ofNullable(payload.container.getEncounter());
                        buf.writeBoolean(uuidOptional.isPresent());
                        uuidOptional.ifPresent(buf::writeUUID);
                    },
                    buf -> new PlayerFRSAttributesPayloadS2C(
                            FrsAttributesContainer.builder()
                                    .stats(buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt())
                                    .health(buf.readFloat(), buf.readFloat())
                                    .mana(buf.readFloat(), buf.readFloat())
                                    .weight(buf.readFloat(), buf.readFloat())
                                    .actions(buf.readFloat(), buf.readFloat())
                                    .encounter(buf.readBoolean(), determinateActiveEncounter(buf))
                                    .build()
                    )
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