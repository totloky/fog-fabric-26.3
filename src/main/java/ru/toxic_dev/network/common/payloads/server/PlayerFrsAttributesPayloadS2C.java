package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.abilities.ManaPoolContainer;
import ru.toxic_dev.ttrpg.attributes.EncounterData;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;

import java.util.Optional;
import java.util.UUID;

/**
 * Server-to-client payload for synchronizing a player's FRS attributes.
 * Contains all character stats, health, mana, weight, actions, and encounter state.
 *
 * @param container the FrsAttributesContainer containing all player attribute data
 */
public record PlayerFrsAttributesPayloadS2C(FrsAttributesContainer container) implements CustomPacketPayload {

    public static final Type<PlayerFrsAttributesPayloadS2C> TYPE = new Type<>(NetworkConstants.PLAYER_S2C_FRS_ATTRIBUTES_CONTAINER);

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerFrsAttributesPayloadS2C> STREAM_CODEC =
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
                        ManaPoolContainer.STREAM_CODEC.encode(buf, payload.container.getManaContainer());
                        buf.writeFloat(payload.container.getWeight());
                        buf.writeFloat(payload.container.getMaxWeight());
                        buf.writeFloat(payload.container.getEncounterData().getActions());
                        buf.writeInt(payload.container.getEncounterData().getMovementPoints());
                        buf.writeInt(payload.container.getEncounterData().getLastX());
                        buf.writeInt(payload.container.getEncounterData().getLastY());
                        buf.writeInt(payload.container.getEncounterData().getLastZ());

                        buf.writeBoolean(payload.container.getEncounterData().isEncounterInProgress());
                        Optional<UUID> uuidOptional = Optional.ofNullable(payload.container.getEncounterData().getEncounter());
                        buf.writeBoolean(uuidOptional.isPresent());
                        uuidOptional.ifPresent(buf::writeUUID);
                    },
                    buf -> {
                        int physique = buf.readInt();
                        int flair = buf.readInt();
                        int agility = buf.readInt();
                        int constitution = buf.readInt();
                        int mind = buf.readInt();
                        int spirit = buf.readInt();
                        float health = buf.readFloat();
                        float maxHealth = buf.readFloat();
                        ManaPoolContainer manaContainer = ManaPoolContainer.STREAM_CODEC.decode(buf);
                        float weight = buf.readFloat();
                        float maxWeight = buf.readFloat();
                        float actions = buf.readFloat();
                        int movementPoints = buf.readInt();
                        int lastX = buf.readInt();
                        int lastY = buf.readInt();
                        int lastZ = buf.readInt();
                        boolean encounterInProgress = buf.readBoolean();
                        UUID encounter = buf.readBoolean() ? buf.readUUID() : null;

                        FrsAttributesContainer container =
                                FrsAttributesContainer.builder()
                                        .stats(physique, flair, agility, constitution, mind, spirit)
                                        .health(health, maxHealth)
                                        .mana(manaContainer)
                                        .weight(weight, maxWeight)
                                        .encounterData(new EncounterData(movementPoints, lastX, lastY, lastZ, actions, encounter, encounterInProgress))
                                        .build();

                        return new PlayerFrsAttributesPayloadS2C(container);
                    }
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