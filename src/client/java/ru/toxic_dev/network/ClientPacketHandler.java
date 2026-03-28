package ru.toxic_dev.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import ru.toxic_dev.FRSClient;
import ru.toxic_dev.gui.EncounterScreen;
import ru.toxic_dev.gui.EncountersListScreen;
import ru.toxic_dev.gui.PlayerPickUpScreen;
import ru.toxic_dev.network.common.payloads.server.*;
import ru.toxic_dev.ttrpg.EncounterClient;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.PlayerFrsAttributesAccessor;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ClientPacketHandler {
    public static void registerPacketReceiver() {

        ClientPlayNetworking.registerGlobalReceiver(EncounterContentPayloadS2C.ID,
                (payload, context) -> context.client().execute(() -> {
                    UUID encounterUUID = payload.encounterUUID();
                    List<UUID> gmUuids = payload.gmUuidList();

                    List<EncounterEntityImage> entityImages = payload.entityImages();
                    List<UUID> entityUuids = entityImages.stream().map(EncounterEntityImage::getEntityUuid).toList();

                    if (!FRSClient.CLIENT_ENCOUNTERS.containsKey(encounterUUID)) {
                        EncounterClient encounter = new EncounterClient(entityImages, gmUuids.contains(context.client().player.getUuid()), encounterUUID);
                        encounter.setInProgress(payload.inProgress());
                        FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(context.player());
                        if (payload.inProgress()
                                && !attributesContainer.isEncounterInProgress()
                                && (entityUuids.contains(context.player().getUuid()) || gmUuids.contains(context.player().getUuid()))) {
                            attributesContainer.setEncounterInProgress(true);
                            attributesContainer.setEncounter(encounter.getEncounterUUID());
                            PlayerFrsAttributesAccessor.setAttributes(context.client().player, attributesContainer);
                        }

                        FRSClient.CLIENT_ENCOUNTERS.put(encounterUUID, encounter);

                        if (context.client().currentScreen instanceof EncountersListScreen) {
                            ((EncountersListScreen) context.client().currentScreen).addButtonsToScrollWidget();
                        }
                    } else {
                        if (!entityUuids.contains(context.player().getUuid()) && !gmUuids.contains(context.player().getUuid()) && FRSClient.PERMISSION_LEVEL < 2) {
                            FRSClient.CLIENT_ENCOUNTERS.get(encounterUUID).endEncounter();
                            FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(context.player());
                            attributesContainer.setEncounterInProgress(false);
                            attributesContainer.setEncounter(null);
                            if (context.client().currentScreen instanceof EncounterScreen) {
                                ((EncounterScreen) context.client().currentScreen).close();
                                return;
                            }
                        }
                        FRSClient.CLIENT_ENCOUNTERS.get(encounterUUID).refillEncounterEntities(entityImages);
                    }
                }));


        ClientPlayNetworking.registerGlobalReceiver(EncounterEntityListPayloadS2C.ID,
                (payload, context) -> context.client().execute(() -> {

                    ArrayList<EncounterEntityImage> entityImages = (ArrayList<EncounterEntityImage>) payload.entityImages();

                    if (context.client().currentScreen instanceof PlayerPickUpScreen) {
                        ((PlayerPickUpScreen) context.client().currentScreen).fillEntityList(entityImages);
                    }
                }));



        ClientPlayNetworking.registerGlobalReceiver(EncounterStartPayloadS2C.ID,
                (payload, context) -> context.client().execute(() -> {
                    FRSClient.CLIENT_ENCOUNTERS.get(payload.encounterUUID()).setInProgress(true);
                    FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(context.player());
                    attributesContainer.setEncounterInProgress(true);
                    attributesContainer.setEncounter(payload.encounterUUID());
                    PlayerFrsAttributesAccessor.setAttributes(context.player(), attributesContainer);
                }));



        ClientPlayNetworking.registerGlobalReceiver(EncounterEndPayloadS2C.ID,
                (payload, context) -> context.client().execute(() -> {
                    UUID encounterUuid = payload.encounterUUID();
                    FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(context.player());
                    if (attributesContainer.getEncounter() != null) {
                        if (attributesContainer.getEncounter().equals(encounterUuid)) {
                            attributesContainer.setEncounterInProgress(false);
                            attributesContainer.setEncounter(null);
                            PlayerFrsAttributesAccessor.setAttributes(context.player(), attributesContainer);

                            if (context.client().currentScreen instanceof EncounterScreen) {
                                if (((EncounterScreen) context.client().currentScreen).getEncounterClient().getEncounterUUID().equals(encounterUuid)) {
                                    context.client().currentScreen.close();
                                }
                            }
                        }
                    }

                    FRSClient.CLIENT_ENCOUNTERS.get(encounterUuid).endEncounter();
                    if (context.client().currentScreen instanceof EncountersListScreen) {
                        ((EncountersListScreen) context.client().currentScreen).addButtonsToScrollWidget();
                    }
            }));

        ClientPlayNetworking.registerGlobalReceiver(PlayerFRSAttributesPayloadS2C.ID,
                (payload, context) -> context.client().execute(() -> {
                    PlayerFrsAttributesAccessor.setAttributes(context.player(), payload.container());
                }));


        ClientPlayNetworking.registerGlobalReceiver(PlayerRolePayloadS2C.ID,
                (payload, context) -> context.client().execute(() -> {
                    FRSClient.PERMISSION_LEVEL = payload.permissionLevel();
                }));


        ClientPlayNetworking.registerGlobalReceiver(QueueForwardEncounterEntityS2C.ID,
                (payload, context) -> context.client().execute(() -> {
                    EncounterClient encounter = FRSClient.CLIENT_ENCOUNTERS.get(payload.encounterUuid());
                    encounter.queueForward(payload.entityUuid());
                }));


        ClientPlayNetworking.registerGlobalReceiver(QueueForwardEncounterEntityS2C.ID,
                (payload, context) -> context.client().execute(() -> {
                    EncounterClient encounter = FRSClient.CLIENT_ENCOUNTERS.get(payload.encounterUuid());
                    encounter.queueBackward(payload.entityUuid());
                }));
    }
}
