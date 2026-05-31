package ru.toxic_dev.data_components;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import ru.toxic_dev.FRS;

public class FrsDataComponents {
    public static final DataComponentType<ItemWeightComponent> ITEM_WEIGHT = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(FRS.MOD_ID, "item_weight"),
            DataComponentType.<ItemWeightComponent>builder().persistent(ItemWeightComponent.CODEC).build()
    );

    public static final DataComponentType<String> WEAPON_FORMULA = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(FRS.MOD_ID, "weapon_formula"),
            DataComponentType.<String>builder().persistent(Codec.STRING).build()
    );

    public static final DataComponentType<Float> WEAPON_RANGE = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(FRS.MOD_ID, "weapon_range"),
            DataComponentType.<Float>builder().persistent(Codec.FLOAT).build()
    );

    public static void initialize() {
        ItemComponentTooltipProviderRegistry.addAfter(DataComponents.DAMAGE, ITEM_WEIGHT);
    }
}
