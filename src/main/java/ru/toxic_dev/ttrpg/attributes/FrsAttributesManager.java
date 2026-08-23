package ru.toxic_dev.ttrpg.attributes;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import ru.toxic_dev.network.common.PacketsS2C;

import java.util.UUID;

public class FrsAttributesManager {
    public static boolean placePlayerInEncounter(Player player, UUID encounterUuid) {
        FrsAttributesContainer container = PlayerFrsFieldsAccessor.getAttributes(player);
        if (container.getEncounter() == null) {
            container.setEncounter(encounterUuid);
            return true;
        }
        return false;
    }

    public static boolean removePlayerFromEncounter(Player player, UUID encounterUuid) {
        FrsAttributesContainer container = PlayerFrsFieldsAccessor.getAttributes(player);
        if (container.getEncounter() != null) {
            container.setEncounter(null);
            container.setEncounterInProgress(false);
            if (!player.level().isClientSide()) PacketsS2C.sendEncounterEnd((ServerPlayer) player, encounterUuid);
            return true;
        } else if (container.isEncounterInProgress()) {
            container.setEncounterInProgress(false);
            if (!player.level().isClientSide()) PacketsS2C.sendEncounterEnd((ServerPlayer) player, encounterUuid);
            return true;
        }
        return false;
    }

    public static boolean startPlayerEncounter(Player player, UUID encounterUuid) {
        FrsAttributesContainer container = PlayerFrsFieldsAccessor.getAttributes(player);
        if (container.getEncounter() != null && !container.isEncounterInProgress()) {
            container.setEncounterInProgress(true);
            if (!player.level().isClientSide()) PacketsS2C.sendEncounterStart((ServerPlayer) player, encounterUuid);
            return true;
        }
        return false;
    }

    public static void restoreActionPoints(Player player) {
        FrsAttributesContainer container = PlayerFrsFieldsAccessor.getAttributes(player);
        container.setPrimaryActions(4.0F);
        //container.setSecondaryActions(1.0F);
        if (!player.level().isClientSide()) PacketsS2C.sendBoundedStat(container, (ServerPlayer) player, BoundedStats.ACTIONS_PRIMARY);
        if (!player.level().isClientSide()) PacketsS2C.sendBoundedStat(container, (ServerPlayer) player, BoundedStats.ACTIONS_SECONDARY);
    }

    public static void restoreSecondaryActionPoints(Player player) {
        FrsAttributesContainer container = PlayerFrsFieldsAccessor.getAttributes(player);
        container.setSecondaryActions(1.0F);
        if (!player.level().isClientSide()) PacketsS2C.sendBoundedStat(container, (ServerPlayer) player, BoundedStats.ACTIONS_SECONDARY);
    }

    public static void restorePrimaryPoints(Player player) {
        FrsAttributesContainer container = PlayerFrsFieldsAccessor.getAttributes(player);
        container.setSecondaryActions(1.0F);
        if (!player.level().isClientSide()) PacketsS2C.sendBoundedStat(container, (ServerPlayer) player, BoundedStats.ACTIONS_PRIMARY);
    }

    public static boolean consumePrimaryPoint(Player player, float count) {
        FrsAttributesContainer container = PlayerFrsFieldsAccessor.getAttributes(player);
        float points = container.getPrimaryActions();
        if (points >= count) {
            container.setPrimaryActions(points - count);
            if (!player.level().isClientSide()) PacketsS2C.sendBoundedStat(container, (ServerPlayer) player, BoundedStats.ACTIONS_PRIMARY);
            return true;
        }
        return false;
    }

    public static boolean consumeSecondaryPoint(Player player, float count) {
        FrsAttributesContainer container = PlayerFrsFieldsAccessor.getAttributes(player);
        float points = container.getSecondaryActions();
        if (points >= count) {
            container.setSecondaryActions(points - count);
            if (!player.level().isClientSide()) PacketsS2C.sendBoundedStat(container, (ServerPlayer) player, BoundedStats.ACTIONS_SECONDARY);
            return true;
        }
        return false;
    }

    /*public static boolean consumeMana(Player player, float count) {
        FrsAttributesContainer container = PlayerFrsFieldsAccessor.getAttributes(player);
        float mana = container.getMana();
        if (mana >= count) {
            container.setSecondaryActions(mana - count);
            if (!player.level().isClientSide()) PacketsS2C.sendBoundedStat(container, (ServerPlayer) player, BoundedStats.ACTIONS_SECONDARY);
            return true;
        }
        return false;
    }*/

    public static void updateStrictStat(Player player, StrictStats stat, int value) {
        FrsAttributesContainer container = PlayerFrsFieldsAccessor.getAttributes(player);
        container.setStrictStatValue(stat, value);
        if (!player.level().isClientSide()) PacketsS2C.sendStrictStat(container, (ServerPlayer) player, stat);
    }

    public static void updateBoundedStat(Player player, BoundedStats stat, float value) {
        FrsAttributesContainer container = PlayerFrsFieldsAccessor.getAttributes(player);
        container.setBoundedStatValue(stat, value);
        if (!player.level().isClientSide()) PacketsS2C.sendBoundedStat(container, (ServerPlayer) player, stat);
    }
}
