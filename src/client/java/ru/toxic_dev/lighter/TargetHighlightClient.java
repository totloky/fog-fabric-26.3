package ru.toxic_dev.lighter;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import ru.toxic_dev.ActionUtil;
import ru.toxic_dev.data_components.FrsDataComponents;
import ru.toxic_dev.ttrpg.weapons.WeaponData;

import java.util.Objects;
import java.util.UUID;

public class TargetHighlightClient {
    public static final int HIGHLIGHT_COLOR = 0xFF0000FF;
    private static UUID currentHighlightedTarget = null;

    public static void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
            clearHighlight();
            return;
        }

        WeaponData weaponData = getPlayerWeapon(client.player);
        if (weaponData == null) {
            clearHighlight();
            return;
        }

        Entity target = findTargetInRange(client, weaponData);
        updateHighlight(target);
    }

    public static boolean isHighlightTarget(UUID uuid) {
        return currentHighlightedTarget != null && currentHighlightedTarget.equals(uuid);
    }

    public static int getHighlightColor() {
        return HIGHLIGHT_COLOR;
    }


    private static Entity findTargetInRange(Minecraft client, WeaponData weaponData) {
        if (client.player == null || client.level == null) {
            return null;
        }

        float weaponRange = weaponData.getWeaponRange();
        return ActionUtil.raycastEntity(client.player, weaponRange).orElse(null);
    }

    private static void updateHighlight(Entity target) {
        UUID targetId = (target != null) ? target.getUUID() : null;

        if (!Objects.equals(currentHighlightedTarget, targetId)) {
            currentHighlightedTarget = targetId;
        }
    }

    private static void clearHighlight() {
        currentHighlightedTarget = null;
    }

    private static WeaponData getPlayerWeapon(Player player) {
        ItemStack stack = player.getMainHandItem();
        if (stack.has(FrsDataComponents.WEAPON_DATA)) {
            return stack.get(FrsDataComponents.WEAPON_DATA).data();
        }
        return null;
    }
}
