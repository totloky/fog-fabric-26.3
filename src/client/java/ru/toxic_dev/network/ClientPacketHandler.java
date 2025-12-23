package ru.toxic_dev.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.entity.Entity;
import ru.toxic_dev.FRSClient;
import ru.toxic_dev.gui.EncounterScreen;
import ru.toxic_dev.gui.EncountersListScreen;
import ru.toxic_dev.gui.PlayerPickUpScreen;
import ru.toxic_dev.network.common.payloads.server.*;
import ru.toxic_dev.ttrpg.EncounterClient;
import ru.toxic_dev.ttrpg.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.PlayerFrsAttributesAccessor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ClientPacketHandler {
    public static void registerPacketReceiver() {

        ClientPlayNetworking.registerGlobalReceiver(EncounterContentPayloadS2C.ID,
                (payload, context) -> context.client().execute(() -> {
                    ArrayList<Entity> entityList = new ArrayList<>();

                    UUID encounterUUID = payload.encounterUUID();
                    List<Integer> gmIDs = payload.gmIdList();

                    List<Integer> entityIDs = payload.entityIdList();

                    for (int id: entityIDs) {
                        entityList.add(context.client().world.getEntityById(id));
                    }

                    if (!FRSClient.CLIENT_ENCOUNTERS.containsKey(encounterUUID)) {
                        EncounterClient encounter = new EncounterClient(entityList, gmIDs.contains(context.client().player.getId()), encounterUUID);
                        FRSClient.CLIENT_ENCOUNTERS.put(encounterUUID, encounter);

                        if (context.client().currentScreen instanceof EncountersListScreen) {
                            ((EncountersListScreen) context.client().currentScreen).addButtonsToScrollWidget();
                        }
                    } else {
                        if (!entityIDs.contains(context.client().player.getId()) && !gmIDs.contains(context.client().player.getId())) {
                            FRSClient.CLIENT_ENCOUNTERS.get(encounterUUID).endEncounter();
                            FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(context.client().player);
                            attributesContainer.setEncounterActive(false);
                            attributesContainer.setEncounter(null);
                            if (context.client().currentScreen instanceof EncounterScreen) {
                                ((EncounterScreen) context.client().currentScreen).close();
                                return;
                            }
                        }
                        FRSClient.CLIENT_ENCOUNTERS.get(encounterUUID).refillEncounterEntities(entityList);
                        if (context.client().currentScreen instanceof EncounterScreen) {
                            ((EncounterScreen) context.client().currentScreen).addButtonsToScrollWidget();
                        }
                    }
                }));


        ClientPlayNetworking.registerGlobalReceiver(EncounterEntityListPayloadS2C.ID,
                (payload, context) -> context.client().execute(() -> {
                    ArrayList<Entity> entityList = new ArrayList<>();

                    List<Integer> entityIDs = payload.entityIdList();
                    for (int id: entityIDs) {
                        entityList.add(context.client().world.getEntityById(id));
                    }

                    if (context.client().currentScreen instanceof PlayerPickUpScreen) {
                        ((PlayerPickUpScreen) context.client().currentScreen).fillEntityList(entityList);
                    }
                }));



        ClientPlayNetworking.registerGlobalReceiver(EncounterStartPayloadS2C.ID,
                (payload, context) -> context.client().execute(() -> {
                    FRSClient.CLIENT_ENCOUNTERS.get(payload.encounterUUID()).setInProgress(true);
                    FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(context.player());
                    attributesContainer.setEncounterActive(true);
                    PlayerFrsAttributesAccessor.setAttributes(context.player(), attributesContainer);
                }));



        ClientPlayNetworking.registerGlobalReceiver(EncounterEndPayloadS2C.ID,
                (payload, context) -> context.client().execute(() -> {
                if (context.client().currentScreen instanceof EncounterScreen) {
                    context.client().currentScreen.close();
                }

                FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(context.player());
                attributesContainer.setEncounterActive(false);
                attributesContainer.setEncounter(null);
                PlayerFrsAttributesAccessor.setAttributes(context.player(), attributesContainer);

                FRSClient.CLIENT_ENCOUNTERS.get(payload.encounterUUID()).endEncounter();
                if (context.client().currentScreen instanceof EncountersListScreen) {
                    ((EncountersListScreen) context.client().currentScreen).addButtonsToScrollWidget();
                }
            }));

        ClientPlayNetworking.registerGlobalReceiver(PlayerFRSAttributesPayloadS2C.ID,
                (payload, context) -> context.client().execute(() -> {
                    PlayerFrsAttributesAccessor.setAttributes(context.player(), payload.container());
                }));
    }
}
