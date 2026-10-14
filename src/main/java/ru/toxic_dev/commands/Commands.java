package ru.toxic_dev.commands;

/**
 * Central command registration class.
 * Registers all mod commands including roll, weapon, and listen commands.
 */
public class Commands {
    /**
     * Registers all mod commands.
     */
    public static void register() {
        CommandRoll.registerRollCommand();
        CommandWeapon.registerWeaponCommand();
        CommandListen.registerListenCommand();
    }
}
