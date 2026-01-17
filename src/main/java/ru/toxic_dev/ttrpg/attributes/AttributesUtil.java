package ru.toxic_dev.ttrpg.attributes;

import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.MathHelper;

public class AttributesUtil {
    public static double getAttribute(PlayerEntity player, RegistryEntry<EntityAttribute> attribute) {
        return player.getAttributeValue(attribute);
    }

    public static void setSafeAttribute(PlayerEntity player, double value, EntityAttribute maxAttribute, EntityAttribute currentAttribute) {
        EntityAttributeInstance attr = player.getAttributeInstance(Registries.ATTRIBUTE.getEntry(currentAttribute));
        if (attr != null) {
            attr.setBaseValue(MathHelper.clamp(value, 0, getAttribute(player, Registries.ATTRIBUTE.getEntry(maxAttribute))));
        }
    }

    public static boolean decreaseAttribute(PlayerEntity player, double amount, EntityAttribute maxAttribute, EntityAttribute currentAttribute) {
        double current = getAttribute(player, Registries.ATTRIBUTE.getEntry(currentAttribute));
        if (current >= amount) {
            //setSafeAttribute(player, current - amount, maxAttribute, currentAttribute);
            return true;
        }
        return false;
    }
}
