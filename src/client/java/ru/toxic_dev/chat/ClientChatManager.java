package ru.toxic_dev.chat;

import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolumes;

public class ClientChatManager {
    ChatChannels chatChannel;
    ChatVolumes chatVolume;

    public ClientChatManager(ChatChannels channel, ChatVolumes volume) {
        this.chatChannel = channel;
        this.chatVolume = volume;
    }

    public void setChatChannel(ChatChannels channel) { this.chatChannel = channel; }

    public void setChatVolume(ChatVolumes volume) { this.chatVolume = volume; }

    public ChatChannels getChatChannel() { return chatChannel; }

    public ChatVolumes getChatVolume() { return chatVolume; }

    public int getChannelIndex() {
        return switch (chatChannel) {
            case GM -> 2;
            case OOC -> 3;
            case ACTION -> 4;
            default -> 1;
        };
    }

    public int getVolumeIndex() {
        return switch (chatVolume) {
            case WHISPER -> 2;
            case QUIET -> 3;
            case IN_A_LOW_VOICE -> 4;
            case LOUD -> 5;
            case YELL -> 6;
            case SHOUT -> 7;
            case WORLD -> 8;
            case DIVINE_VOICE -> 9;
            case CUSTOM -> 10;
            default -> 1;
        };
    }
}
