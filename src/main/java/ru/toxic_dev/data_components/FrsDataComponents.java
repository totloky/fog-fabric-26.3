package ru.toxic_dev.data_components;

import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import ru.toxic_dev.FrsMain;

public class FrsDataComponents {
    public static final DataComponentType<ItemWeightComponent> ITEM_WEIGHT = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(FrsMain.MOD_ID, "item_weight"),
            DataComponentType.<ItemWeightComponent>builder().persistent(ItemWeightComponent.CODEC).build()
    );

    public static final DataComponentType<WeaponDataComponent> WEAPON_DATA = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(FrsMain.MOD_ID, "weapon_data"),
            DataComponentType.<WeaponDataComponent>builder().persistent(WeaponDataComponent.CODEC).build()
    );

    public static final DataComponentType<ItemAbilityComponent> ITEM_ABILITY = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(FrsMain.MOD_ID, "item_ability"),
            DataComponentType.<ItemAbilityComponent>builder().persistent(ItemAbilityComponent.CODEC).build()
    );

    public static void initialize() {
        ItemComponentTooltipProviderRegistry.addAfter(DataComponents.DAMAGE, ITEM_WEIGHT);
    }
}
