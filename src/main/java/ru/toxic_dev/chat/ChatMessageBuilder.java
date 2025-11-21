package ru.toxic_dev.chat;

import net.minecraft.text.*;
import net.minecraft.util.Formatting;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolume;
import ru.toxic_dev.utils.ChatPairUtil;

public class ChatMessageBuilder implements IMessageBuilder {

    MutableText result;
    String playerName;
    String message;
    ChatVolume chatVolume;
    ChatChannels chatChannel;

    public ChatMessageBuilder() {
    }

    public ChatMessageBuilder(String playerName, String message, ChatChannels chatChannels, ChatVolume chatVolume) {
        this.playerName = playerName;
        this.message = message;
        this.chatVolume = chatVolume;
        this.chatChannel = chatChannels;
        this.result = Text.empty();

        assembleMessage();
    }

    public void assembleMessage() {
        ChatPairUtil<ChatVolume> chatPairVolume = volumeByPrefix(chatVolume, message);
        message = chatPairVolume.getMessage();
        chatVolume = chatPairVolume.getParam();
        ChatPairUtil<ChatChannels> chatPairChannel = channelByPrefix(chatChannel, message);
        message = chatPairChannel.getMessage();
        chatChannel = chatPairChannel.getParam();

        if (chatChannel == ChatChannels.OOC) {
            MutableText prefix = Text.literal("[OOC] ").formatted(Formatting.GRAY);
            MutableText player = Text.literal(playerName).formatted(Formatting.GRAY);
            MutableText content = Text.literal(": " + message).formatted(Formatting.GRAY);
            result.append(prefix).append(player).append(content);
        } else if (chatChannel == ChatChannels.GM) {
            MutableText prefix = Text.literal("[GM] ").formatted(Formatting.GOLD);
            MutableText player = Text.literal(playerName).formatted(Formatting.GOLD);
            MutableText content = Text.literal(": " + message).formatted(Formatting.GOLD);
            result.append(prefix).append(player).append(content);
        } else if (chatChannel == ChatChannels.ACTION) {
            MutableText content = Text.literal("### " + message + " ###").formatted(Formatting.DARK_AQUA);
            result.append(content);
        } else {
            MutableText playerName = Text.literal(this.playerName).formatted(Formatting.GREEN);
            result.append(playerName);

            if (chatVolume != ChatVolume.SPEECH) {
                MutableText prefix = Text.literal("");
                prefix = switch (chatVolume) {
                    case SHOUT -> Text.translatable("frs.text.chat_prefix_shout").formatted(Formatting.RED);
                    case YELL -> Text.translatable("frs.text.chat_prefix_yell").formatted(Formatting.LIGHT_PURPLE);
                    case LOUD -> Text.translatable("frs.text.chat_prefix_loud").formatted(Formatting.YELLOW);
                    case IN_A_LOW_VOICE -> Text.translatable("frs.text.chat_prefix_in_a_low_voice").formatted(Formatting.DARK_GREEN);
                    case QUIET -> Text.translatable("frs.text.chat_prefix_quit").formatted(Formatting.GRAY);
                    case WHISPER -> Text.translatable("frs.text.chat_prefix_whisper").formatted(Formatting.DARK_GRAY);
                    default -> prefix;
                };
                result.append(prefix);
            }

            MutableText content = Text.literal(": " + message);
            result.append(content);
        }
    }

    public static ChatPairUtil<ChatVolume> volumeByPrefix(ChatVolume volume, String message) {
        String messageResult = message;
        if (message.indexOf("!!!") == 0) {
            volume = ChatVolume.SHOUT;
            messageResult = message.replaceFirst("!!!", "");
        } else if (message.indexOf("!!") == 0) {
            volume = ChatVolume.YELL;
            messageResult = message.replaceFirst("!!", "");
        } else if (message.indexOf("!") == 0) {
            volume = ChatVolume.LOUD;
            messageResult = message.replaceFirst("!", "");
        } else if (message.indexOf("===") == 0) {
            volume = ChatVolume.WHISPER;
            messageResult = message.replaceFirst("===", "");
        } else if (message.indexOf("==") == 0) {
            volume = ChatVolume.QUIET;
            messageResult = message.replaceFirst("==", "");
        } else if (message.indexOf("=") == 0) {
            volume = ChatVolume.IN_A_LOW_VOICE;
            messageResult = message.replaceFirst("=", "");
        }

        return new ChatPairUtil<>(volume, messageResult);
    }

    public static ChatPairUtil<ChatChannels> channelByPrefix(ChatChannels channel, String message) {
        String messageResult = message;
        switch (message.charAt(0)) {
            case '_': channel = ChatChannels.OOC;
                messageResult = message.replaceFirst("_","");
            break;
            case '-': channel = ChatChannels.GM;
                messageResult = message.replaceFirst("-","");
            break;
            case '#': channel = ChatChannels.ACTION;
                messageResult = message.replaceFirst("#","");
            break;
        };

        return new ChatPairUtil<>(channel, messageResult);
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
