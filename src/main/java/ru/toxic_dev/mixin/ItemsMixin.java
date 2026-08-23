package ru.toxic_dev.mixin;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.toxic_dev.FrsMain;
import ru.toxic_dev.data_components.ItemWeightComponent;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesAccessor;
import ru.toxic_dev.data_components.FrsDataComponents;

import java.util.function.Function;

@Mixin(Items.class)
public abstract class ItemsMixin implements FrsAttributesAccessor {
    @Inject(method = "registerItem(Lnet/minecraft/resources/ResourceKey;Ljava/util/function/Function;Lnet/minecraft/world/item/Item$Properties;)Lnet/minecraft/world/item/Item;", at = @At("HEAD"), cancellable = true)
    private static void addWeightToItem(
            final ResourceKey<Item> key,
            final Function<Item.Properties, Item> itemFactory,
            final Item.Properties properties,
            final CallbackInfoReturnable<Item> cir
    ) {
        float weight = FrsMain.ITEMS_WEIGHT_CONFIG.getWeight(key.identifier());
        properties.component(FrsDataComponents.ITEM_WEIGHT, new ItemWeightComponent(weight));
    }
}
