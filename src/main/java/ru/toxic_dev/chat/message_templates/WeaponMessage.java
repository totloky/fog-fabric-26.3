package ru.toxic_dev.chat.message_templates;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;
import ru.toxic_dev.chat.Message;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolumes;
import ru.toxic_dev.ttrpg.ActionTypes;

import java.util.Optional;

/**
 * Builder class for constructing formatted weapon attack messages.
 * Creates messages for weapon rolls with optional target information.
 */
public class WeaponMessage implements Message {

    private MutableComponent result;
    private MutableComponent entity;
    private Optional<MutableComponent> targetName;
    private ChatVolumes chatVolume;
    private ChatChannels chatChannel;
    private ActionTypes actionType;

    /**
     * Constructs a WeaponMessage with the specified parameters.
     *
     * @param entity the entity who made the attack
     * @param targetName the target entity name, or null if no target
     * @param itemName the weapon item name
     * @param message the formatted roll result
     * @param actionType the action type (ATTACK or HEAL)
     * @param chatChannels the chat channel for the message
     * @param chatVolume the volume/range of the message
     */
    public WeaponMessage(Component entity, @Nullable Component targetName, Component itemName, MutableComponent message, ActionTypes actionType, ChatChannels chatChannels, ChatVolumes chatVolume) {
        this.entity = entity.copy().withStyle(ChatFormatting.GREEN);
        this.targetName = Optional.ofNullable(targetName != null ? targetName.copy().withStyle(ChatFormatting.GREEN) : null);
        this.actionType = actionType;
        this.chatVolume = chatVolume;
        this.chatChannel = chatChannels;
        this.result = this.targetName.map(mTargetName -> Component.translatable("frs.text.roll.weapon_targeted_roll_message", this.entity, action(this.actionType), mTargetName, itemName, message).withStyle(ChatFormatting.GOLD))
                .orElseGet(() -> Component.translatable("frs.text.roll.weapon_roll_message", this.entity, action(this.actionType), itemName, message).withStyle(ChatFormatting.GOLD));
    }

    /**
     * Returns the localized action type text.
     *
     * @param actionType the action type
     * @return the localized component
     */
    private MutableComponent action(ActionTypes actionType) {
        return switch (actionType) {
            case ATTACK -> Component.translatable("frs.text.action.attack");
            case DEFENCE -> Component.literal("");
            case HEAL -> Component.translatable("frs.text.action.heal");
        };
    }

    /**
     * Returns the chat channel for this message.
     *
     * @return the ChatChannels enum value
     */
    @Override
    public ChatChannels getChatChannel() {
        return chatChannel;
    }

    /**
     * Returns the chat volume for this message.
     *
     * @return the ChatVolume enum value
     */
    @Override
    public ChatVolumes getChatVolume() {
        return chatVolume;
    }

    /**
     * Returns the fully assembled formatted message.
     *
     * @return the MutableComponent containing the complete weapon message
     */
    @Override
    public MutableComponent getHandledMessage() {
        return result;
    }
}
