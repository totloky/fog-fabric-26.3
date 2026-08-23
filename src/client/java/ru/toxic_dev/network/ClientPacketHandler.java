package ru.toxic_dev.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import ru.toxic_dev.FrsClient;
import ru.toxic_dev.gui.EncounterScreen;
import ru.toxic_dev.gui.EncountersListScreen;
import ru.toxic_dev.gui.PlayerPickUpScreen;
import ru.toxic_dev.network.common.payloads.server.*;
import ru.toxic_dev.ttrpg.EncounterClient;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesManager;
import ru.toxic_dev.ttrpg.attributes.PlayerFrsFieldsAccessor;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Handles client-side packet reception and processing for server-to-client communications.
 * Registers global receivers for encounter content, entity lists, attributes, and player role updates.
 */
public class ClientPacketHandler {

    /**
     * Registers all packet receivers for client-side handling of server payloads.
     */
    public static void registerPacketReceiver() {

        // Encounter content receiver - updates encounter state and UI
        ClientPlayNetworking.registerGlobalReceiver(EncounterContentPayloadS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    UUID encounterUUID = payload.encounterUUID();
                    List<UUID> gmUuids = payload.gmUuidList();

                    List<EncounterEntityImage> entityImages = payload.entityImages();
                    List<UUID> entityUuids = entityImages.stream().map(EncounterEntityImage::getEntityUuid).toList();

                    if (!FrsClient.CLIENT_ENCOUNTERS.containsKey(encounterUUID)) {
                        EncounterClient encounter = new EncounterClient(entityImages, gmUuids.contains(context.client().player.getUUID()), encounterUUID);
                        encounter.setInProgress(payload.inProgress());
                        FrsAttributesContainer attributesContainer = PlayerFrsFieldsAccessor.getAttributes(context.player());
                        if (payload.inProgress()
                                && !attributesContainer.isEncounterInProgress()
                                && (entityUuids.contains(context.player().getUUID()) || gmUuids.contains(context.player().getUUID()))) {
                            attributesContainer.setEncounterInProgress(true);
                            attributesContainer.setEncounter(encounter.getEncounterUUID());
                            PlayerFrsFieldsAccessor.setAttributes(context.client().player, attributesContainer);
                        }

                        FrsClient.CLIENT_ENCOUNTERS.put(encounterUUID, encounter);

                        if (context.client().screen instanceof EncountersListScreen) {
                            ((EncountersListScreen) context.client().screen).addButtonsToScrollWidget();
                        }
                    } else {
                        if (!entityUuids.contains(context.player().getUUID()) && !gmUuids.contains(context.player().getUUID()) && FrsClient.PERMISSION_LEVEL < 2) {
                            FrsClient.CLIENT_ENCOUNTERS.get(encounterUUID).endEncounter();
                            FrsAttributesContainer attributesContainer = PlayerFrsFieldsAccessor.getAttributes(context.player());
                            attributesContainer.setEncounterInProgress(false);
                            attributesContainer.setEncounter(null);
                            if (context.client().screen instanceof EncounterScreen) {
                                ((EncounterScreen) context.client().screen).onClose();
                                return;
                            }
                        }
                        FrsClient.CLIENT_ENCOUNTERS.get(encounterUUID).refillEncounterEntities(entityImages);
                    }
                }));

        // Entity list receiver - updates entity pick-up screen
        ClientPlayNetworking.registerGlobalReceiver(EncounterEntityListPayloadS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    ArrayList<EncounterEntityImage> entityImages = (ArrayList<EncounterEntityImage>) payload.entityImages();

                    if (context.client().screen instanceof PlayerPickUpScreen) {
                        ((PlayerPickUpScreen) context.client().screen).fillEntityList(entityImages);
                    }
                }));

        // Encounter start receiver - marks encounter as in progress
        ClientPlayNetworking.registerGlobalReceiver(EncounterStartPayloadS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    FrsClient.CLIENT_ENCOUNTERS.get(payload.encounterUUID()).setInProgress(true);
                    FrsAttributesContainer attributesContainer = PlayerFrsFieldsAccessor.getAttributes(context.player());
                    attributesContainer.setEncounterInProgress(true);
                    attributesContainer.setEncounter(payload.encounterUUID());
                    PlayerFrsFieldsAccessor.setAttributes(context.player(), attributesContainer);
                }));

        // Encounter end receiver - cleans up encounter state
        ClientPlayNetworking.registerGlobalReceiver(EncounterEndPayloadS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    UUID encounterUuid = payload.encounterUUID();
                    FrsAttributesContainer attributesContainer = PlayerFrsFieldsAccessor.getAttributes(context.player());
                    if (attributesContainer.getEncounter() != null) {
                        if (attributesContainer.getEncounter().equals(encounterUuid)) {
                            attributesContainer.setEncounterInProgress(false);
                            attributesContainer.setEncounter(null);
                            PlayerFrsFieldsAccessor.setAttributes(context.player(), attributesContainer);

                            if (context.client().screen instanceof EncounterScreen) {
                                if (((EncounterScreen) context.client().screen).getEncounterClient().getEncounterUUID().equals(encounterUuid)) {
                                    context.client().screen.onClose();
                                }
                            }
                        }
                    }

                    FrsClient.CLIENT_ENCOUNTERS.get(encounterUuid).endEncounter();
                    if (context.client().screen instanceof EncountersListScreen) {
                        ((EncountersListScreen) context.client().screen).addButtonsToScrollWidget();
                    }
                }));

        // Player attributes receiver - updates FRS attributes
        ClientPlayNetworking.registerGlobalReceiver(PlayerFrsAttributesPayloadS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    PlayerFrsFieldsAccessor.setAttributes(context.player(), payload.container());
                }));

        // Player role receiver - updates permission level
        ClientPlayNetworking.registerGlobalReceiver(PlayerRolePayloadS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    FrsClient.PERMISSION_LEVEL = payload.permissionLevel();
                }));

        // Queue forward receiver - moves entity forward in turn order
        ClientPlayNetworking.registerGlobalReceiver(QueueForwardEncounterEntityS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    EncounterClient encounter = FrsClient.CLIENT_ENCOUNTERS.get(payload.encounterUuid());
                    encounter.queueForward(payload.entityUuid());
                }));

        // Queue backward receiver - moves entity backward in turn order
        ClientPlayNetworking.registerGlobalReceiver(QueueBackwardEncounterEntityS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    EncounterClient encounter = FrsClient.CLIENT_ENCOUNTERS.get(payload.encounterUuid());
                    encounter.queueBackward(payload.entityUuid());
                }));

        ClientPlayNetworking.registerGlobalReceiver(PlayerFrsStrictAttributePayloadS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    FrsAttributesManager.updateStrictStat(context.player(), payload.stat(), payload.value());
                }));

        ClientPlayNetworking.registerGlobalReceiver(PlayerFrsBoundedAttributePayloadS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    FrsAttributesManager.updateBoundedStat(context.player(), payload.stat(), payload.value());
                }));

        ClientPlayNetworking.registerGlobalReceiver(PlayerFrsAbilitiesPayloadS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    PlayerFrsFieldsAccessor.setAbilities(context.player(), payload.abilities());
                }));
    }
}