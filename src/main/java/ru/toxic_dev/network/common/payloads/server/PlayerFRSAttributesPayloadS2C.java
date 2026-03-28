package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;

import java.util.Optional;
import java.util.UUID;

public record PlayerFRSAttributesPayloadS2C(FrsAttributesContainer container) implements CustomPayload {
    public static final CustomPayload.Id<PlayerFRSAttributesPayloadS2C> ID =
            new CustomPayload.Id<>(NetworkConstants.PLAYER_S2C_FRS_ATTRIBUTES_CONTAINER);

    public static final PacketCodec<PacketByteBuf, PlayerFRSAttributesPayloadS2C> CODEC =
            PacketCodec.of(
                    (payload, buf) -> {
                        buf.writeInt(payload.container.getPhysique());
                        buf.writeInt(payload.container.getFlair());
                        buf.writeInt(payload.container.getAgility());
                        buf.writeInt(payload.container.getConstitution());
                        buf.writeInt(payload.container.getMind());
                        buf.writeInt(payload.container.getSpirit());
                        buf.writeInt(payload.container.getHealth());
                        buf.writeInt(payload.container.getMaxHealth());
                        buf.writeInt(payload.container.getMana());
                        buf.writeInt(payload.container.getMaxMana());
                        buf.writeInt(payload.container.getWeight());
                        buf.writeInt(payload.container.getMaxWeight());
                        buf.writeInt(payload.container.getPrimaryActions());
                        buf.writeInt(payload.container.getSecondaryActions());

                        buf.writeBoolean(payload.container.isEncounterInProgress());
                        Optional<UUID> uuidOptional = Optional.ofNullable(payload.container.getEncounter());
                        buf.writeBoolean(uuidOptional.isPresent());
                        uuidOptional.ifPresent(buf::writeUuid);
                    },
                    buf -> new PlayerFRSAttributesPayloadS2C(
                            FrsAttributesContainer.builder()
                                    .stats(buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt())
                                    .health(buf.readInt(), buf.readInt())
                                    .mana(buf.readInt(), buf.readInt())
                                    .weight(buf.readInt(), buf.readInt())
                                    .actions(buf.readInt(), buf.readInt())
                                    .encounter(buf.readBoolean(), determinateActiveEncounter(buf))
                                    .build()
                    )
            );

    public static UUID determinateActiveEncounter(PacketByteBuf buf) {
        Optional<UUID> activeEncounter = Optional.empty();
        if (buf.readBoolean()) {
            activeEncounter = Optional.of(buf.readUuid());
        }
        return activeEncounter.orElse(null);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
