package ru.toxic_dev.chat;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolumes;
import ru.toxic_dev.ttrpg.ActionTypes;

import java.util.Optional;

public class WeaponMessage implements Message {

    private MutableComponent result;
    private MutableComponent player;
    private Optional<MutableComponent> targetName;
    private ChatVolumes chatVolume;
    private ChatChannels chatChannel;
    private ActionTypes actionType;

    public WeaponMessage(Component player, @Nullable Component targetName, Component itemName, MutableComponent message, ActionTypes actionType, ChatChannels chatChannels, ChatVolumes chatVolume) {
        this.player = player.copy().withStyle(ChatFormatting.GREEN);
        this.targetName = Optional.ofNullable(targetName != null ? targetName.copy().withStyle(ChatFormatting.GREEN) : null);
        this.actionType = actionType;
        this.chatVolume = chatVolume;
        this.chatChannel = chatChannels;
        this.result = this.targetName.map(mTargetName -> Component.translatable("frs.text.roll.weapon_targeted_roll_message", this.player, action(this.actionType), mTargetName, itemName, message).withStyle(ChatFormatting.GOLD))
                .orElseGet(() -> Component.translatable("frs.text.roll.weapon_roll_message", this.player, action(this.actionType), itemName, message).withStyle(ChatFormatting.GOLD));
    }

    private MutableComponent action(ActionTypes actionType) {
        return switch (actionType) {
            case ATTACK -> Component.translatable("frs.text.action.attack");
            case HEAL -> Component.translatable("frs.text.action.heal");
        };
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
