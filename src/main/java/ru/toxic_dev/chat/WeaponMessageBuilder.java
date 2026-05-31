package ru.toxic_dev.chat;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolumes;
import ru.toxic_dev.ttrpg.WeaponActionTypes;

public class WeaponMessageBuilder implements MessageBuilder {

    private MutableComponent result;
    private MutableComponent player;
    private MutableComponent targetName;
    private MutableComponent message;
    private ChatVolumes chatVolume;
    private ChatChannels chatChannel;
    private Component itemName;
    private WeaponActionTypes actionType;

    public WeaponMessageBuilder(Component player, Component targetName, Component itemName, MutableComponent message, WeaponActionTypes actionType, ChatChannels chatChannels, ChatVolumes chatVolume) {
        this.player = player.copy().withStyle(ChatFormatting.GREEN);
        this.targetName = targetName != null ? targetName.copy().withStyle(ChatFormatting.GREEN) : null;
        this.actionType = actionType;
        this.message = message;
        this.chatVolume = chatVolume;
        this.chatChannel = chatChannels;
        this.result = Component.empty();
        this.itemName = itemName;
        assembleMessage();
    }

    @Override
    public void assembleMessage() {
        MutableComponent prefix = Component.literal("[WEAPON] ").withStyle(ChatFormatting.GOLD);
        MutableComponent content = Component.literal(" ").append(action(this.actionType)).append(" ");
        if (targetName != null) {
            content.append(targetName).append(" ");
        }
        content.append(Component.translatable("frs.text.action.use")).append(" ").append(itemName).append(" ").append(message).withStyle(ChatFormatting.GOLD);
        result.append(prefix).append(player).append(content);
    }

    private MutableComponent action(WeaponActionTypes actionType) {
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
