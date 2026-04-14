package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;

import java.util.List;

/**
 * Server-to-client payload for sending a list of entity images to be displayed in the encounter UI.
 * Used when drawing up available entities to add to an encounter.
 *
 * @param entityImages the list of EncounterEntityImage objects to display
 */
public record EncounterEntityListPayloadS2C(List<EncounterEntityImage> entityImages) implements CustomPacketPayload {

    public static final Type<EncounterEntityListPayloadS2C> TYPE = new Type<>(NetworkConstants.ENCOUNTER_S2C_ENTITY_LIST);

    public static final StreamCodec<RegistryFriendlyByteBuf, EncounterEntityListPayloadS2C> STREAM_CODEC =
            StreamCodec.composite(
                    EncounterEntityImage.ENTITY_IMAGES_LIST_CODEC,
                    EncounterEntityListPayloadS2C::entityImages,
                    EncounterEntityListPayloadS2C::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}