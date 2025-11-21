package ru.toxic_dev.chat;

import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolume;

public class RollMessageBuilder implements IMessageBuilder{

    MutableText result;
    String playerName;
    MutableText message;
    ChatVolume chatVolume;
    ChatChannels chatChannel;

    public RollMessageBuilder() {
    }

    public RollMessageBuilder(String playerName, MutableText message, ChatChannels chatChannels, ChatVolume chatVolume) {
        this.playerName = playerName;
        this.message = message;
        this.chatVolume = chatVolume;
        this.chatChannel = chatChannels;
        this.result = Text.empty();
        assembleMessage();
    }

    public void assembleMessage() {
        MutableText prefix = Text.literal("[DICE] ").formatted(Formatting.GOLD);
        MutableText player = Text.literal(playerName).formatted(Formatting.GREEN);
        MutableText content = Text.literal(": ").append(message).formatted(Formatting.GOLD);
        result.append(prefix).append(player).append(content);
    }

    public ChatChannels getChatChannel() {
        return chatChannel;
    }

    public ChatVolume getChatVolume() {
        return chatVolume;
    }

    public MutableText getHandledMessage() {
        return result;
    }
}
