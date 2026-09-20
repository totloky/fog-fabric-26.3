package ru.toxic_dev.chat;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolumes;
import ru.toxic_dev.ttrpg.ActionTypes;

import javax.swing.*;
import java.util.Optional;

public class AbilityMessage implements Message {

    private MutableComponent result;
    private MutableComponent player;
    private Optional<MutableComponent> targetName;
    private ChatVolumes chatVolume;
    private ChatChannels chatChannel;
    private ActionTypes actionType;

    public AbilityMessage(Component player, @Nullable Component targetName, Component abilityName, MutableComponent rollResultMessage, ChatChannels chatChannels, ChatVolumes chatVolume) {
        this.player = player.copy().withStyle(ChatFormatting.GREEN);
        this.targetName = Optional.ofNullable(targetName != null ? targetName.copy().withStyle(ChatFormatting.GREEN) : null);
        this.chatVolume = chatVolume;
        this.chatChannel = chatChannels;
        this.result = this.targetName.map(mTargetName -> Component.translatable("frs.text.roll.ability_targeted_roll_message", this.player, abilityName, mTargetName, rollResultMessage).withStyle(ChatFormatting.GOLD))
                .orElseGet(() -> Component.translatable("frs.text.roll.ability_roll_message", this.player, abilityName, rollResultMessage).withStyle(ChatFormatting.GOLD));
    }

    @Override
    public ChatChannels getChatChannel() {
        return chatChannel;
    }

    @Override
    public ChatVolumes getChatVolume() {
        return chatVolume;
    }

    @Override
    public MutableComponent getHandledMessage() {
        return result;
    }
}
