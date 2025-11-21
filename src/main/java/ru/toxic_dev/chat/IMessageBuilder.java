package ru.toxic_dev.chat;

import net.minecraft.text.MutableText;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolume;

public interface IMessageBuilder {

    void assembleMessage();
    ChatChannels getChatChannel();
    ChatVolume getChatVolume();
    MutableText getHandledMessage();
}
