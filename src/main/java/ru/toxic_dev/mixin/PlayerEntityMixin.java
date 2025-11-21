package ru.toxic_dev.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.toxic_dev.ttrpg.FRSAttributes;
import ru.toxic_dev.ttrpg.FRSAttributesAccessor;
import ru.toxic_dev.ttrpg.FRSAttributesContainer;


@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin implements FRSAttributesAccessor {
    @Unique
    private FRSAttributesContainer frs$attributes = new FRSAttributesContainer();

/*    @Inject(method = "readCustomData", at = @At("TAIL"))
    private void frs$readCustomData(ReadView view, CallbackInfo ci) {
        frs$attributes.fromNbt((NbtCompound)view.read("frsAttributes", NbtCompound.CODEC).orElseGet(NbtCompound::new));
    }

    @Inject(method = "writeCustomData", at = @At("TAIL"))
    private void frs$writeCustomData(WriteView view, CallbackInfo ci) {
        view.put("frsAttributes", NbtCompound.CODEC, frs$attributes.toNbt());
    }*/

    @Unique
    public FRSAttributesContainer frs$getAttributes() {
        return this.frs$attributes;
    }

    @Unique
    public void frs$setAttributes(FRSAttributesContainer attributes) {
        this.frs$attributes = attributes;
    }
}
