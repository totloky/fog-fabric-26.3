package ru.toxic_dev.utils;

import net.minecraft.world.entity.player.Player;

/**
 * Utility class for checking player roles and permissions.
 * Currently returns true for all role checks (placeholder implementation).
 */
public class RolesUtil {
    /**
     * Checks if the player is a Game Master.
     *
     * @param player the player to check
     * @return true if the player is a Game Master
     */
    public static boolean isPlayerGameMaster(Player player) {
        return true;
    }

    /**
     * Checks if the player is a Grandmaster.
     *
     * @param player the player to check
     * @return true if the player is a Grandmaster
     */
    public static boolean isPlayerGrandmaster(Player player) {
        return true;
    }

    /**
     * Checks if the player is the server owner.
     *
     * @param player the player to check
     * @return true if the player is the owner
     */
    public static boolean isPlayerOwner(Player player) {
        return true;
    }

    /**
     * Checks if the player is a builder.
     *
     * @param player the player to check
     * @return true if the player is a builder
     */
    public static boolean isPlayerBuilder(Player player) {
        return true;
    }

    /**
     * Checks if the player is a regular player.
     *
     * @param player the player to check
     * @return true if the player is a regular player
     */
    public static boolean isPlayerPlayer(Player player) {
        return true;
    }
}
