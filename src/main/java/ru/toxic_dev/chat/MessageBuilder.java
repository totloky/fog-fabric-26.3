package ru.toxic_dev.chat;

import net.minecraft.network.chat.MutableComponent;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolumes;

/**
 * Interface for building chat messages with different formatting, channels, and volumes.
 * Implementations should handle specific message types like regular chat, rolls, or actions.
 */
public interface MessageBuilder {

    /**
     * Assembles the complete message by combining all components.
     */
    void assembleMessage();

    /**
     * Returns the chat channel for this message (COMMON, GM, OOC, ACTION, ROLL).
     *
     * @return the ChatChannels enum value
     */
    ChatChannels getChatChannel();

    /**
     * Returns the chat volume/range for this message (WHISPER, SPEECH, YELL, etc.).
     *
     * @return the ChatVolume enum value
     */
    ChatVolumes getChatVolume();

    /**
     * Returns the fully assembled formatted message.
     *
     * @return the MutableComponent containing the complete message
     */
    MutableComponent getHandledMessage();
}