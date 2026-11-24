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
 * Builder class for constructing formatted damage messages.
 * Creates messages for damage dealt with optional target information.
 */
public class DamageMessage implements Message {

    private MutableComponent result;
    private MutableComponent entity;
    private Optional<MutableComponent> targetName;
    private ChatVolumes chatVolume;
    private ChatChannels chatChannel;

    /**
     * Constructs a DamageMessage with the specified parameters.
     *
     * @param entity the entity who dealt the damage
     * @param targetName the target entity name, or null if no target
     * @param itemName the weapon/item name
     * @param message the formatted damage amount
     * @param chatChannels the chat channel for the message
     * @param chatVolume the volume/range of the message
     */
    public DamageMessage(Component entity, @Nullable Component targetName, Component itemName, MutableComponent message, ChatChannels chatChannels, ChatVolumes chatVolume) {
        this.entity = entity.copy().withStyle(ChatFormatting.GREEN);
        this.targetName = Optional.ofNullable(targetName != null ? targetName.copy().withStyle(ChatFormatting.GREEN) : null);
        this.chatVolume = chatVolume;
        this.chatChannel = chatChannels;
        this.result = this.targetName.map(mTargetName -> Component.translatable("frs.text.roll.damage_targeted_roll_message", this.entity, mTargetName, itemName, message).withStyle(ChatFormatting.GOLD))
                .orElseGet(() -> Component.translatable("frs.text.roll.damage_roll_message", this.entity, itemName, message).withStyle(ChatFormatting.GOLD));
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
     * @return the MutableComponent containing the complete damage message
     */
    @Override
    public MutableComponent getHandledMessage() {
        return result;
    }
}
