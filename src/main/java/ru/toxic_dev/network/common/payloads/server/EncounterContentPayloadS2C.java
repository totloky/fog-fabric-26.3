package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;
import ru.toxic_dev.ttrpg.encounter.EncounterState;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Server-to-client payload for sending complete encounter content.
 * Contains encounter UUID, GM list, entity images, encounter progress state, and current encounter state.
 *
 * @param encounterUUID the UUID of the encounter
 * @param gmUuidList the list of Game Master UUIDs for this encounter
 * @param entityImages the list of entity images in the encounter
 * @param inProgress whether the encounter is currently in progress
 * @param state the current state of the encounter (NORMAL, WAITING_FOR_INITIATIVE, etc.)
 */
public record EncounterContentPayloadS2C(UUID encounterUUID, List<UUID> gmUuidList, List<EncounterEntityImage> entityImages, boolean inProgress, EncounterState state) implements CustomPacketPayload {

    public static final Type<EncounterContentPayloadS2C> TYPE = new Type<>(NetworkConstants.ENCOUNTER_S2C_CONTENT);

    private static final StreamCodec<RegistryFriendlyByteBuf, UUID> UUID_CODEC = StreamCodec.of(
            (buf, uuid) -> {
                buf.writeUUID(uuid);
            },
            buf -> buf.readUUID()
    );

    private static final StreamCodec<RegistryFriendlyByteBuf, Boolean> BOOLEAN_CODEC = StreamCodec.of(
            RegistryFriendlyByteBuf::writeBoolean,
            RegistryFriendlyByteBuf::readBoolean
    );

    private static final StreamCodec<RegistryFriendlyByteBuf, List<UUID>> UUID_LIST_CODEC =
            ByteBufCodecs.collection(
                    ArrayList::new,
                    UUID_CODEC
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, EncounterContentPayloadS2C> STREAM_CODEC =
            StreamCodec.composite(
                    UUID_CODEC,
                    EncounterContentPayloadS2C::encounterUUID,
                    UUID_LIST_CODEC,
                    EncounterContentPayloadS2C::gmUuidList,
                    EncounterEntityImage.ENTITY_IMAGES_LIST_CODEC,
                    EncounterContentPayloadS2C::entityImages,
                    BOOLEAN_CODEC,
                    EncounterContentPayloadS2C::inProgress,
                    EncounterState.STREAM_CODEC,
                    EncounterContentPayloadS2C::state,
                    EncounterContentPayloadS2C::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}