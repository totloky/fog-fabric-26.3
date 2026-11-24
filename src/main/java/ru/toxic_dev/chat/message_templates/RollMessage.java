package ru.toxic_dev.chat.message_templates;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import ru.toxic_dev.chat.Message;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolumes;

/**
 * Builder class for constructing formatted dice roll messages.
 * Creates messages with a [DICE] prefix, player name, and roll result.
 */
public class RollMessage implements Message {

    private MutableComponent result;
    private MutableComponent player;
    private ChatVolumes chatVolume;
    private ChatChannels chatChannel;

    /**
     * Constructs a RollMessageBuilder with the specified parameters.
     *
     * @param player the name of the player who made the roll
     * @param message the formatted dice roll result
     * @param chatChannels the chat channel for the message
     * @param chatVolume the volume/range of the message
     */
    public RollMessage(Component player, MutableComponent message, ChatChannels chatChannels, ChatVolumes chatVolume) {
        this.player = player.copy().withStyle(ChatFormatting.GREEN);
        this.chatVolume = chatVolume;
        this.chatChannel = chatChannels;
        this.result = Component.translatable("frs.text.roll.roll_message", this.player, message).withStyle(ChatFormatting.GOLD);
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
    public ChatVolumes getChatVolume() {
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