package ru.toxic_dev.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import ru.toxic_dev.FrsClient;
import ru.toxic_dev.entity_helper.EntityAttributesCache;
import ru.toxic_dev.gui.EncounterScreen;
import ru.toxic_dev.gui.EncountersListScreen;
import ru.toxic_dev.gui.EntityAttributesAssignScreen;
import ru.toxic_dev.gui.PlayerPickUpScreen;
import ru.toxic_dev.network.common.payloads.server.*;
import ru.toxic_dev.ttrpg.EncounterClient;
import ru.toxic_dev.ttrpg.attributes.EncounterData;
import ru.toxic_dev.ttrpg.attributes.AttributesContainer;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesManager;
import ru.toxic_dev.utils.accessors.PlayerFieldsAccessorUtil;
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
                        EncounterData encounterData = PlayerFieldsAccessorUtil.getAttributes(context.player()).getEncounterData();
                        if (payload.inProgress()
                                && !encounterData.isEncounterInProgress()
                                && (entityUuids.contains(context.player().getUUID()) || gmUuids.contains(context.player().getUUID()))) {
                            encounterData.setEncounterInProgress(true);
                            encounterData.setEncounter(encounter.getEncounterUUID());
                        }

                        FrsClient.CLIENT_ENCOUNTERS.put(encounterUUID, encounter);

                        if (context.client().gui.screen() instanceof EncountersListScreen) {
                            ((EncountersListScreen) context.client().gui.screen()).addButtonsToScrollWidget();
                        }
                    } else {
                        if (!entityUuids.contains(context.player().getUUID()) && !gmUuids.contains(context.player().getUUID()) && FrsClient.PERMISSION_LEVEL < 2) {
                            FrsClient.CLIENT_ENCOUNTERS.get(encounterUUID).endEncounter();
                            AttributesContainer attributesContainer = PlayerFieldsAccessorUtil.getAttributes(context.player());
                            attributesContainer.getEncounterData().dropEncounterData();
                            if (context.client().gui.screen() instanceof EncounterScreen) {
                                ((EncounterScreen) context.client().gui.screen()).onClose();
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

                    if (context.client().gui.screen() instanceof PlayerPickUpScreen) {
                        ((PlayerPickUpScreen) context.client().gui.screen()).fillEntityList(entityImages);
                    }
                }));

        // Encounter start receiver - marks encounter as in progress
        ClientPlayNetworking.registerGlobalReceiver(EncounterStartPayloadS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    FrsClient.CLIENT_ENCOUNTERS.get(payload.encounterUUID()).setInProgress(true);
                    EncounterData encounterData = PlayerFieldsAccessorUtil.getAttributes(context.player()).getEncounterData();
                    encounterData.setEncounterInProgress(true);
                    encounterData.setEncounter(payload.encounterUUID());
                }));

        // Encounter end receiver - cleans up encounter state
        ClientPlayNetworking.registerGlobalReceiver(EncounterEndPayloadS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    UUID encounterUuid = payload.encounterUUID();
                    EncounterData encounterData = PlayerFieldsAccessorUtil.getAttributes(context.player()).getEncounterData();
                    if (encounterData.getEncounter() != null) {
                        if (encounterData.getEncounter().equals(encounterUuid)) {
                            encounterData.setEncounterInProgress(false);
                            encounterData.setEncounter(null);

                            if (context.client().gui.screen() instanceof EncounterScreen) {
                                if (((EncounterScreen) context.client().gui.screen()).getEncounterClient().getEncounterUUID().equals(encounterUuid)) {
                                    context.client().gui.screen().onClose();
                                }
                            }
                        }
                    }

                    EncounterClient encounter = FrsClient.CLIENT_ENCOUNTERS.get(encounterUuid);
                    if (encounter != null) {
                        encounter.endEncounter();
                    }
                    if (context.client().gui.screen() instanceof EncountersListScreen) {
                        ((EncountersListScreen) context.client().gui.screen()).addButtonsToScrollWidget();
                    }
                }));

        // Player attributes receiver - updates FRS attributes
        ClientPlayNetworking.registerGlobalReceiver(PlayerAttributesPayloadS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    PlayerFieldsAccessorUtil.setAttributes(context.player(), payload.container());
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

        ClientPlayNetworking.registerGlobalReceiver(PlayerStrictAttributePayloadS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    FrsAttributesManager.updateStrictStat(context.player(), payload.stat(), payload.value());
                }));

        ClientPlayNetworking.registerGlobalReceiver(PlayerBoundedAttributePayloadS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    FrsAttributesManager.updateBoundedStat(context.player(), payload.stat(), payload.value());
                }));

        ClientPlayNetworking.registerGlobalReceiver(PlayerAbilitiesPayloadS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    PlayerFieldsAccessorUtil.setAbilities(context.player(), payload.abilities());
                }));

        ClientPlayNetworking.registerGlobalReceiver(MovementPointsPayloadS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    PlayerFieldsAccessorUtil.getAttributes(context.player()).getEncounterData().setMovementPoints(payload.movementPoints());
                }));

        ClientPlayNetworking.registerGlobalReceiver(ActionPointsPayloadS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    PlayerFieldsAccessorUtil.getAttributes(context.player()).getEncounterData().setActions(payload.actions());
                }));

        // Entity attributes receiver - caches entity attributes and abilities for GM riding
        ClientPlayNetworking.registerGlobalReceiver(EntityAttributesPayloadS2C.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    if (context.client().gui.screen() instanceof EntityAttributesAssignScreen) {
                        ((EntityAttributesAssignScreen) context.client().gui.screen()).updateWithResponse(payload.attributes());
                    }
                    FrsClient.ENTITY_ATTRIBUTES_CACHE = new EntityAttributesCache(payload.attributes(), payload.abilities(), payload.entityUuid());
                }));
    }
}