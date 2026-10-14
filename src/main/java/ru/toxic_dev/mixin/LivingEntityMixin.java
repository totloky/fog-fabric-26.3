package ru.toxic_dev.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.toxic_dev.ttrpg.abilities.Ability;
import ru.toxic_dev.utils.accessors.AttributesAccessor;
import ru.toxic_dev.ttrpg.attributes.AttributesContainer;

import java.util.ArrayList;

/**
 * Mixin that adds FRS attributes functionality to LivingEntity entities.
 * Implements FrsAttributesAccessor interface to provide attribute storage and retrieval.
 * This allows stats and abilities to be assigned to any living entity.
 */
@Mixin(LivingEntity.class)
public class LivingEntityMixin implements AttributesAccessor {

    @Unique
    private AttributesContainer frs$attributes = new AttributesContainer();

    @Unique
    private ArrayList<Ability> frs$abilities = new ArrayList<>();

    @Unique
    public AttributesContainer frs$getAttributes() {
        return this.frs$attributes;
    }

    @Unique
    public void frs$setAttributes(AttributesContainer attributes) {
        this.frs$attributes = attributes;
    }

    @Unique
    public ArrayList<Ability> frs$getAbilities() {
        return this.frs$abilities;
    }

    @Unique
    public void frs$setAbilities(ArrayList<Ability> abilities) {
        this.frs$abilities = abilities;
    }

    @Unique
    public void frs$addAbility(Ability ability) {
        this.frs$abilities.add(ability);
    }

    @Inject(method = "getRiddenInput", at = @At("HEAD"), cancellable = true)
    private void frs$getRiddenInput(Player controller, Vec3 selfInput, CallbackInfoReturnable<Vec3> cir) {
        float strafe = controller.xxa * 0.5F;
        float forward = controller.zza;
        if (forward <= 0.0F) forward *= 0.25F;

        double vertical = 0.0;
        if (controller.isJumping()) {
            vertical = 0.5;
        }

        cir.setReturnValue(new Vec3(strafe, vertical, forward));
    }

    @Inject(method = "getRiddenSpeed", at = @At("HEAD"), cancellable = true)
    private void frs$getRiddenSpeed(Player controller, CallbackInfoReturnable<Float> cir) {
        LivingEntity self = (LivingEntity) (Object) this;

        cir.setReturnValue((float) self.getAttributeValue(Attributes.MOVEMENT_SPEED));
    }

    @Inject(method = "tickRidden", at = @At("HEAD"))
    private void frs$tickRidden(Player controller, Vec3 input, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        self.setJumping(controller.isJumping());
        self.setYRot(controller.getYRot());
        self.yRotO = controller.yRotO;
        self.setXRot(controller.getXRot() * 0.5F);
        self.yHeadRot = controller.getYRot();
        self.yHeadRotO = controller.yRotO;
        self.yBodyRot = controller.getYRot();
        self.yBodyRotO = controller.yRotO;
    }
}
