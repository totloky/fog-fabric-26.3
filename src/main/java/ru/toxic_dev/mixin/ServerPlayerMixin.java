package ru.toxic_dev.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import ru.toxic_dev.utils.accessors.ServerPlayerFieldsAccessor;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin implements ServerPlayerFieldsAccessor {
    @Unique
    private boolean frs$chatListener = false;

    @Unique
    public boolean frs$isListener() {
        return frs$chatListener;
    }

    @Unique
    public void frs$invertListener() {
        this.frs$chatListener = !frs$chatListener;
    }
}