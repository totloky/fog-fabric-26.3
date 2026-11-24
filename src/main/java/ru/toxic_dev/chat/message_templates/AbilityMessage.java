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
 * Builder class for constructing formatted ability use messages.
 * Creates messages for ability rolls with optional target information.
 */
public class AbilityMessage implements Message {

    private MutableComponent result;
    private MutableComponent player;
    private Optional<MutableComponent> targetName;
    private ChatVolumes chatVolume;
    private ChatChannels chatChannel;
    private ActionTypes actionType;

    /**
     * Constructs an AbilityMessage with the specified parameters.
     *
     * @param player the player who used the ability
     * @param targetName the target entity name, or null if no target
     * @param abilityName the ability name
     * @param rollResultMessage the formatted roll result
     * @param chatChannels the chat channel for the message
     * @param chatVolume the volume/range of the message
     */
    public AbilityMessage(Component player, @Nullable Component targetName, Component abilityName, MutableComponent rollResultMessage, ChatChannels chatChannels, ChatVolumes chatVolume) {
        this.player = player.copy().withStyle(ChatFormatting.GREEN);
        this.targetName = Optional.ofNullable(targetName != null ? targetName.copy().withStyle(ChatFormatting.GREEN) : null);
        this.chatVolume = chatVolume;
        this.chatChannel = chatChannels;
        this.result = this.targetName.map(mTargetName -> Component.translatable("frs.text.roll.ability_targeted_roll_message", this.player, abilityName, mTargetName, rollResultMessage).withStyle(ChatFormatting.GOLD))
                .orElseGet(() -> Component.translatable("frs.text.roll.ability_roll_message", this.player, abilityName, rollResultMessage).withStyle(ChatFormatting.GOLD));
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
     * @return the MutableComponent containing the complete ability message
     */
    @Override
    public MutableComponent getHandledMessage() {
        return result;
    }
}
