package ru.toxic_dev.events_sub;

import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.level.ServerPlayer;
import ru.toxic_dev.FrsMain;
import ru.toxic_dev.network.common.PacketsS2C;
import ru.toxic_dev.ttrpg.encounter.EncounterServer;

/**
 * Listener for player join events specifically for encounter handling.
 * Re-synchronizes encounter data when a player who was in an encounter reconnects.
 */
public class EncounterPlayerJoinListener {
    private EncounterServer encounterServer;

    /**
     * Creates a new EncounterPlayerJoinListener for the specified encounter.
     *
     * @param encounterServer the encounter server instance to manage
     */
    public EncounterPlayerJoinListener(EncounterServer encounterServer) {
        this.encounterServer = encounterServer;
    }

    /**
     * Registers the player join event handler for this encounter.
     */
    public void register() {
        ServerPlayConnectionEvents.JOIN.register(this::onPlayerJoin);
    }

    /**
     * Clears the encounter reference when the encounter ends.
     */
    public void clearEncounterOnClose() {
        this.encounterServer = null;
    }

    /**
     * Handles player join events.
     * If the player was part of this encounter, re-synchronizes their encounter data.
     *
     * @param handler the network handler for the player
     * @param sender the packet sender
     * @param server the Minecraft server instance
     */
    private void onPlayerJoin(ServerGamePacketListenerImpl handler, PacketSender sender, MinecraftServer server) {
        if (encounterServer == null) return;
        if (!FrsMain.ENCOUNTER_STORAGE.containsKey(encounterServer.getEncounterUUID())) return;

        ServerPlayer player = handler.getPlayer();
        boolean isEncounterPlayer = encounterServer.getEncounterEntitiesImages().stream()
                .anyMatch(image -> image.getEntityUuid().equals(player.getUUID()));

        if (isEncounterPlayer) {
            encounterServer.notifyAboutPlayerReconnect(player);
            PacketsS2C.sendEncounterContent(encounterServer, player);
        }
    }
}