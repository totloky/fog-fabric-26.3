package ru.toxic_dev.chat;

import net.minecraft.network.chat.*;
import net.minecraft.ChatFormatting;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolumes;
import ru.toxic_dev.utils.ChatPairUtil;

/**
 * Builder class for constructing formatted chat messages.
 * Supports volume prefixes (!, !!, !!!, =, ==, ===) and channel prefixes (_, -, #).
 * Handles different formatting for OOC, GM, ACTION, and regular chat messages.
 */
public class ChatMessageBuilder implements MessageBuilder {

    private MutableComponent result;
    private String playerName;
    private String message;
    private ChatVolumes chatVolume;
    private ChatChannels chatChannel;

    /**
     * Default constructor for ChatMessageBuilder.
     */
    public ChatMessageBuilder() {
    }

    /**
     * Constructs a ChatMessageBuilder with the specified parameters.
     *
     * @param playerName the name of the player sending the message
     * @param message the message content
     * @param chatChannels the chat channel for the message
     * @param chatVolume the volume/range of the message
     */
    public ChatMessageBuilder(String playerName, String message, ChatChannels chatChannels, ChatVolumes chatVolume) {
        this.playerName = playerName;
        this.message = message;
        this.chatVolume = chatVolume;
        this.chatChannel = chatChannels;
        this.result = Component.empty();

        assembleMessage();
    }

    /**
     * Assembles the complete message by applying volume and channel prefixes,
     * then formatting according to channel type.
     */
    public void assembleMessage() {
        ChatPairUtil<ChatVolumes> chatPairVolume = volumeByPrefix(chatVolume, message);
        message = chatPairVolume.getMessage();
        chatVolume = chatPairVolume.getParam();
        ChatPairUtil<ChatChannels> chatPairChannel = channelByPrefix(chatChannel, message);
        message = chatPairChannel.getMessage();
        chatChannel = chatPairChannel.getParam();

        if (chatChannel == ChatChannels.OOC) {
            MutableComponent prefix = Component.literal("[OOC] ").withStyle(ChatFormatting.GRAY);
            MutableComponent player = Component.literal(playerName).withStyle(ChatFormatting.GRAY);
            MutableComponent content = Component.literal(": " + message).withStyle(ChatFormatting.GRAY);
            result.append(prefix).append(player).append(content);
        } else if (chatChannel == ChatChannels.GM) {
            MutableComponent prefix = Component.literal("[GM] ").withStyle(ChatFormatting.GOLD);
            MutableComponent player = Component.literal(playerName).withStyle(ChatFormatting.GOLD);
            MutableComponent content = Component.literal(": " + message).withStyle(ChatFormatting.GOLD);
            result.append(prefix).append(player).append(content);
        } else if (chatChannel == ChatChannels.ACTION) {
            MutableComponent content = Component.literal("### " + message + " ###").withStyle(ChatFormatting.DARK_AQUA);
            result.append(content);
        } else {
            MutableComponent playerNameComponent = Component.literal(this.playerName).withStyle(ChatFormatting.GREEN);
            result.append(playerNameComponent);

            if (chatVolume != ChatVolumes.SPEECH) {
                MutableComponent prefix = Component.literal("");
                prefix = switch (chatVolume) {
                    case SHOUT -> Component.translatable("frs.text.chat_prefix_shout").withStyle(ChatFormatting.RED);
                    case YELL -> Component.translatable("frs.text.chat_prefix_yell").withStyle(ChatFormatting.LIGHT_PURPLE);
                    case LOUD -> Component.translatable("frs.text.chat_prefix_loud").withStyle(ChatFormatting.YELLOW);
                    case IN_A_LOW_VOICE -> Component.translatable("frs.text.chat_prefix_in_a_low_voice").withStyle(ChatFormatting.DARK_GREEN);
                    case QUIET -> Component.translatable("frs.text.chat_prefix_quit").withStyle(ChatFormatting.GRAY);
                    case WHISPER -> Component.translatable("frs.text.chat_prefix_whisper").withStyle(ChatFormatting.DARK_GRAY);
                    default -> prefix;
                };
                result.append(prefix);
            }

            MutableComponent content = Component.literal(": " + message);
            result.append(content);
        }
    }

    /**
     * Determines the chat volume based on message prefixes.
     * !!! = SHOUT, !! = YELL, ! = LOUD, === = WHISPER, == = QUIET, = = IN_A_LOW_VOICE
     *
     * @param volume the default volume
     * @param message the message to check for prefixes
     * @return a ChatPairUtil containing the detected volume and cleaned message
     */
    public static ChatPairUtil<ChatVolumes> volumeByPrefix(ChatVolumes volume, String message) {
        String messageResult = message;
        if (message.indexOf("!!!") == 0) {
            volume = ChatVolumes.SHOUT;
            messageResult = message.replaceFirst("!!!", "");
        } else if (message.indexOf("!!") == 0) {
            volume = ChatVolumes.YELL;
            messageResult = message.replaceFirst("!!", "");
        } else if (message.indexOf("!") == 0) {
            volume = ChatVolumes.LOUD;
            messageResult = message.replaceFirst("!", "");
        } else if (message.indexOf("===") == 0) {
            volume = ChatVolumes.WHISPER;
            messageResult = message.replaceFirst("===", "");
        } else if (message.indexOf("==") == 0) {
            volume = ChatVolumes.QUIET;
            messageResult = message.replaceFirst("==", "");
        } else if (message.indexOf("=") == 0) {
            volume = ChatVolumes.IN_A_LOW_VOICE;
            messageResult = message.replaceFirst("=", "");
        }

        return new ChatPairUtil<>(volume, messageResult);
    }

    /**
     * Determines the chat channel based on message prefixes.
     * _ = OOC, - = GM, # = ACTION
     *
     * @param channel the default channel
     * @param message the message to check for prefixes
     * @return a ChatPairUtil containing the detected channel and cleaned message
     */
    public static ChatPairUtil<ChatChannels> channelByPrefix(ChatChannels channel, String message) {
        String messageResult = message;
        switch (message.charAt(0)) {
            case '_':
                channel = ChatChannels.OOC;
                messageResult = message.replaceFirst("_", "");
                break;
            case '-':
                channel = ChatChannels.GM;
                messageResult = message.replaceFirst("-", "");
                break;
            case '#':
                channel = ChatChannels.ACTION;
                messageResult = message.replaceFirst("#", "");
                break;
        }
        return new ChatPairUtil<>(channel, messageResult);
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
     * @return the MutableComponent containing the complete chat message
     */
    public MutableComponent getHandledMessage() {
        return result;
    }
}