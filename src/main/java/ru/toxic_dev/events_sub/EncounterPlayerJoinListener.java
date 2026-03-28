package ru.toxic_dev.events_sub;

import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import ru.toxic_dev.FRS;
import ru.toxic_dev.network.common.PacketsS2C;
import ru.toxic_dev.ttrpg.encounter.EncounterServer;

public class EncounterPlayerJoinListener {
    private EncounterServer encounterServer;

    public EncounterPlayerJoinListener(EncounterServer encounterServer) {
        this.encounterServer = encounterServer;
    }

    public void register() {
        ServerPlayConnectionEvents.JOIN.register(this::onPlayerJoin);
    }

    public void clearEncounterOnClose() {
        this.encounterServer = null;
    }

    private void onPlayerJoin(ServerPlayNetworkHandler handler, PacketSender sender, MinecraftServer server) {
        if (encounterServer == null) return;
        if (!FRS.ENCOUNTER_STORAGE.containsKey(encounterServer.getEncounterUUID())) return;
        ServerPlayerEntity player = handler.getPlayer();
        boolean isEncounterPlayer = encounterServer.getEncounterEntitiesImages().stream()
                .anyMatch(image -> image.getEntityUuid().equals(player.getUuid()));

        if (isEncounterPlayer) {
            encounterServer.notifyAboutPlayerReconnect(player);
            PacketsS2C.sendEncounterContent(encounterServer, player);
        }
    }
}
