package ru.toxic_dev.chat;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import ru.toxic_dev.utils.RolesUtil;
import ru.toxic_dev.utils.accessors.ServerPlayerFieldsAccessorUtil;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Process-wide cache of online players who are both game masters and have the
 * {@code listener} flag enabled.
 * <p>
 * The check combines two potentially non-trivial lookups ({@link RolesUtil#isPlayerGameMaster(ServerPlayer)}
 * and {@link ServerPlayerFieldsAccessorUtil#isListener(ServerPlayer)}) and would otherwise run
 * for every connected player on every chat message. The cache is lazily rebuilt on the first
 * read after invalidation.
 * <p>
 * Thread-safety: safe for concurrent readers and writers. Reads are lock-free thanks to the
 * {@code volatile} field; a rebuild happens under a class-level monitor with double-checked locking.
 * <p>
 * <b>Invalidation is manual.</b> Call {@link #invalidate()} whenever any of the following changes:
 * <ul>
 *     <li>a player joins or leaves the server;</li>
 *     <li>a player's {@code listener} flag is toggled;</li>
 *     <li>a player's game-master status changes (permission reload, etc.).</li>
 * </ul>
 */
public final class ListenerCache {

    private static volatile Set<ServerPlayer> cache = null;

    private ListenerCache() {
    }

    /**
     * Drops the current cache. The next call to {@link #get(MinecraftServer)} will rebuild it
     * from scratch.
     * <p>
     * Cheap to call — it only nulls a reference. Safe to invoke from any thread.
     */
    public static void invalidate() {
        cache = null;
    }

    /**
     * Returns the current set of online listener game masters.
     * <p>
     * The returned set is immutable and must not be modified. It reflects the server state as of
     * the last rebuild (see {@link #invalidate()} for the invalidation contract).
     *
     * @param server the Minecraft server instance used to enumerate online players
     * @return an unmodifiable set of online players who are both game masters and listeners
     */
    public static Set<ServerPlayer> get(MinecraftServer server) {
        Set<ServerPlayer> local = cache;
        if (local != null) {
            return local;
        }
        synchronized (ListenerCache.class) {
            if (cache == null) {
                Set<ServerPlayer> fresh = new HashSet<>();
                for (ServerPlayer player : PlayerLookup.all(server)) {
                    if (RolesUtil.isPlayerGameMaster(player)
                            && ServerPlayerFieldsAccessorUtil.isListener(player)) {
                        fresh.add(player);
                    }
                }
                cache = Collections.unmodifiableSet(fresh);
            }
            return cache;
        }
    }
}