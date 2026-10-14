package ru.toxic_dev.utils.accessors;

import net.minecraft.server.level.ServerPlayer;

public class ServerPlayerFieldsAccessorUtil {
    public static void invertListener(ServerPlayer player) {
        ((ServerPlayerFieldsAccessor) player).frs$invertListener();
    }

    public static boolean isListener(ServerPlayer player) {
        return ((ServerPlayerFieldsAccessor) player).frs$isListener();
    }
}