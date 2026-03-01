package ru.toxic_dev.chat;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import ru.toxic_dev.FRS;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolume;
import ru.toxic_dev.ttrpg.Stats;

import java.util.ArrayList;
import java.util.Collection;

public class MessageSender {
    public static void sendMessage(IMessageBuilder messageBuilder, MinecraftServer server, ServerPlayerEntity sender) {
        boolean needRange = true;
        double range = 15.0;

        Collection<ServerPlayerEntity> playerList = new ArrayList<>();
        if (messageBuilder.getChatVolume() == ChatVolume.DIVINE_VOICE) {
            playerList = PlayerLookup.all(server);
            needRange = false;
        } else if (messageBuilder.getChatVolume() == ChatVolume.WORLD) {
            playerList = PlayerLookup.world(sender.getEntityWorld());
            needRange = false;
        } else if (messageBuilder.getChatChannel() == ChatChannels.GM) {
            for (ServerPlayerEntity e : PlayerLookup.all(server)) {
                //if (e.hasPermissionLevel(4)) {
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

            playerList = PlayerLookup.around(sender.getEntityWorld(), sender.getEntityPos(), range);
        }

        sender.sendMessage(messageBuilder.getHandledMessage());

        for (ServerPlayerEntity player : playerList) {
            if (!player.equals(sender)) {
                player.sendMessage(messageBuilder.getHandledMessage());
            }
        }
    }
}
