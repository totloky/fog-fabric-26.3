package ru.toxic_dev.ttrpg.weight;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import ru.toxic_dev.data_components.FrsDataComponents;
import ru.toxic_dev.data_components.ItemWeightComponent;
import ru.toxic_dev.effects.Effects;
import ru.toxic_dev.ttrpg.attributes.BoundedStats;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesManager;
import ru.toxic_dev.ttrpg.attributes.PlayerFrsFieldsAccessor;

public class ServerWeightManager {
    public static void handleWeight(Player player, Inventory inventory) {
        float weight = calculateInventoryWeight(inventory);
        FrsAttributesManager.updateBoundedStat(player, BoundedStats.WEIGHT, (int) weight);
    }


    public static float calculateInventoryWeight(Inventory inventory) {
        float total = 0.0f;

        for (int i = 0; i <= inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty()) {
                ItemWeightComponent component = stack.get(FrsDataComponents.ITEM_WEIGHT);
                Float weight = component.weight();
                if (weight != null) {
                    total += weight * stack.getCount();
                }
            }
        }
        return total;
    }


    public static void assignWeightEffect(Player player) {
        FrsAttributesContainer container = PlayerFrsFieldsAccessor.getAttributes(player);
        float weight = calculateInventoryWeight(player.getInventory());
        assignWeightEffect(player, weight, container.getMaxWeight());
    }


    public static void assignWeightEffect(Player player, float weight, float maxWeight) {
        if (weight/maxWeight > 2) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 255, 10));
            player.addEffect(new MobEffectInstance(Effects.JUMP_REDUCTION, 255, 10));
        } else if (weight/maxWeight > 1.5) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 255, 3));
            player.addEffect(new MobEffectInstance(Effects.JUMP_REDUCTION, 255, 3));
        } else if (weight/maxWeight > 1.25) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 255, 2));
            player.addEffect(new MobEffectInstance(Effects.JUMP_REDUCTION, 255, 2));
        } else if (weight/maxWeight > 1.1) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 255, 1));
            player.addEffect(new MobEffectInstance(Effects.JUMP_REDUCTION, 255, 1));
        }
    }
}
