package ru.toxic_dev.chat;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolume;

/**
 * Builder class for constructing formatted dice roll messages.
 * Creates messages with a [DICE] prefix, player name, and roll result.
 */
public class RollMessageBuilder implements IMessageBuilder {

    MutableComponent result;
    String playerName;
    MutableComponent message;
    ChatVolume chatVolume;
    ChatChannels chatChannel;

    /**
     * Default constructor for RollMessageBuilder.
     */
    public RollMessageBuilder() {
    }

    /**
     * Constructs a RollMessageBuilder with the specified parameters.
     *
     * @param playerName the name of the player who made the roll
     * @param message the formatted dice roll result
     * @param chatChannels the chat channel for the message
     * @param chatVolume the volume/range of the message
     */
    public RollMessageBuilder(String playerName, MutableComponent message, ChatChannels chatChannels, ChatVolume chatVolume) {
        this.playerName = playerName;
        this.message = message;
        this.chatVolume = chatVolume;
        this.chatChannel = chatChannels;
        this.result = Component.empty();
        assembleMessage();
    }

    /**
     * Assembles the complete message by combining prefix, player name, and roll result.
     */
    public void assembleMessage() {
        MutableComponent prefix = Component.literal("[DICE] ").withStyle(ChatFormatting.GOLD);
        MutableComponent player = Component.literal(playerName).withStyle(ChatFormatting.GREEN);
        MutableComponent content = Component.literal(": ").append(message).withStyle(ChatFormatting.GOLD);
        result.append(prefix).append(player).append(content);
    }

    /**
     * Returns the chat channel for this message.
     *
     * @return the ChatChannels enum value
     */
    public ChatChannels getChatChannel() {
        return chatChannel;
    }

    /**
     * Returns the chat volume for this message.
     *
     * @return the ChatVolume enum value
     */
    public ChatVolume getChatVolume() {
        return chatVolume;
    }

    /**
     * Returns the fully assembled formatted message.
     *
     * @return the MutableComponent containing the complete roll message
     */
    public MutableComponent getHandledMessage() {
        return result;
    }
}