package ru.toxic_dev.chat;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import ru.toxic_dev.FRS;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolume;
import ru.toxic_dev.ttrpg.Stats;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Handles sending chat messages to players based on volume, channel, and range.
 * Supports different volume levels (WHISPER, SPEECH, YELL, etc.) and special channels (GM, WORLD, DIVINE_VOICE).
 */
public class MessageSender {

    /**
     * Sends a chat message to the appropriate recipients based on volume and channel settings.
     *
     * @param messageBuilder the message builder containing the formatted message and metadata
     * @param server the Minecraft server instance
     * @param sender the player who sent the message
     */
    public static void sendMessage(IMessageBuilder messageBuilder, MinecraftServer server, ServerPlayer sender) {
        boolean needRange = true;
        double range = 15.0;

        Collection<ServerPlayer> playerList = new ArrayList<>();
        if (messageBuilder.getChatVolume() == ChatVolume.DIVINE_VOICE) {
            playerList = PlayerLookup.all(server);
            needRange = false;
        } else if (messageBuilder.getChatVolume() == ChatVolume.WORLD) {
            playerList = PlayerLookup.level(sender.level());
            needRange = false;
        } else if (messageBuilder.getChatChannel() == ChatChannels.GM) {
            for (ServerPlayer e : PlayerLookup.all(server)) {
                //if (e.hasPermissions(Commands.LEVEL_GAMEMASTERS)) {
                playerList.add(e);
                //}
            }
            needRange = false;
        }

        if (needRange) {
            range = switch (messageBuilder.getChatVolume()) {
                case WHISPER -> 1.5;
                case QUIET -> 5.0;
                case IN_A_LOW_VOICE -> 10.0;
                case SPEECH -> 15.0;
                case LOUD -> 30.0;
                case YELL -> 50.0;
                case SHOUT -> 100.0;
                default -> range;
            };

            playerList = PlayerLookup.around(sender.level(), sender.position(), range);
        }

        sender.sendSystemMessage(messageBuilder.getHandledMessage());

        for (ServerPlayer player : playerList) {
            if (!player.equals(sender)) {
                player.sendSystemMessage(messageBuilder.getHandledMessage());
            }
        }
    }
}