package ru.toxic_dev.effects;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;

public class Effects {
    public static final Holder<MobEffect> JUMP_REDUCTION;

    private static Holder<MobEffect> register(final Identifier identifier, final MobEffect mobEffect) {
        return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, identifier, mobEffect);
    }

    static {
        JUMP_REDUCTION = register(JumpReductionEffect.JUMP_REDUCTION_IDENTIFIER, (JumpReductionEffect.JUMP_REDUCTION_EFFECT));
    }

    public static void initialize() {}
}
