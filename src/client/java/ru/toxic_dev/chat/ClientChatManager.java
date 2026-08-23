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
}
