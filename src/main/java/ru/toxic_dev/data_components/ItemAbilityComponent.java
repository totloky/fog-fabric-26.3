package ru.toxic_dev.data_components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import ru.toxic_dev.ttrpg.abilities.Ability;

import java.util.function.Consumer;

public record ItemAbilityComponent(Ability ability) implements TooltipProvider {
    public static final Codec<ItemAbilityComponent> CODEC = RecordCodecBuilder.create(builder -> {
        return builder.group(
                Ability.CODEC.fieldOf("ability").forGetter(ItemAbilityComponent::ability)
        ).apply(builder, ItemAbilityComponent::new);
    });

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, DataComponentGetter components) {
        consumer.accept(Component.translatable("item.frs.ability.info", this.ability).withStyle(ChatFormatting.GRAY));
    }
}
