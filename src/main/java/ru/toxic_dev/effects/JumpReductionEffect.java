package ru.toxic_dev.effects;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import ru.toxic_dev.FRS;

public class JumpReductionEffect extends MobEffect {
    public static final MobEffect JUMP_REDUCTION_EFFECT = new JumpReductionEffect();
    public static final Identifier JUMP_REDUCTION_IDENTIFIER = Identifier.fromNamespaceAndPath(FRS.MOD_ID, "jump_reduction");

    public JumpReductionEffect() {
        super(MobEffectCategory.HARMFUL, 0x884400);
    }


    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }


    @Override
    public boolean applyEffectTick(net.minecraft.server.level.ServerLevel level, LivingEntity entity, int amplifier) {
        applyJumpReduction(entity, amplifier);
        return super.applyEffectTick(level, entity, amplifier);
    }


    private void applyJumpReduction(LivingEntity entity, int amplifier) {
        var jumpAttribute = entity.getAttribute(Attributes.JUMP_STRENGTH);

        if (jumpAttribute != null) {
            jumpAttribute.removeModifier(JUMP_REDUCTION_IDENTIFIER);
            double reduction = calculateReduction(amplifier);
            AttributeModifier modifier = new AttributeModifier(JUMP_REDUCTION_IDENTIFIER, reduction, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            jumpAttribute.addTransientModifier(modifier);
        }
    }

    @Override
    public void removeAttributeModifiers(AttributeMap attributes) {
        super.removeAttributeModifiers(attributes);
        AttributeInstance jumpAttribute = attributes.getInstance(Attributes.JUMP_STRENGTH);
        if (jumpAttribute != null) {
            jumpAttribute.removeModifier(JUMP_REDUCTION_IDENTIFIER);
        }
    }


    private double calculateReduction(int amplifier) {
        return switch (amplifier) {
            case 0 -> -0.3;  // -30%
            case 1 -> -0.5;  // -50%
            case 2 -> -0.7;  // -70%
            case 3 -> -0.9;  // -90%
            default -> -1.0; // -95% IV...
        };
    }


    public static void register() {
        Registry.register(
                BuiltInRegistries.MOB_EFFECT,
                Identifier.fromNamespaceAndPath(FRS.MOD_ID, "jump_reduction"),
                JUMP_REDUCTION_EFFECT
        );
    }
}
