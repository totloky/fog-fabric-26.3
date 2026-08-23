package ru.toxic_dev.data_components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import ru.toxic_dev.ttrpg.weapons.WeaponData;

import java.util.function.Consumer;

public record WeaponDataComponent(WeaponData data) implements TooltipProvider {
    public static final Codec<WeaponDataComponent> CODEC = RecordCodecBuilder.create(builder -> {
        return builder.group(
                WeaponData.CODEC.fieldOf("weapon_data").forGetter(WeaponDataComponent::data)
        ).apply(builder, WeaponDataComponent::new);
    });

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, DataComponentGetter components) {
        consumer.accept(Component.translatable("item.frs.weapon_data.info", this.data).withStyle(ChatFormatting.GRAY));
    }
}
