package ru.toxic_dev.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.toxic_dev.ActionUtil;
import ru.toxic_dev.data_components.FrsDataComponents;
import ru.toxic_dev.network.PacketsC2S;
import ru.toxic_dev.ttrpg.WeaponActionTypes;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesAccessor;

import java.util.Optional;

@Environment(EnvType.CLIENT)
@Mixin(Item.class)
public abstract class ItemMixin implements FrsAttributesAccessor {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private static void addWeightToItem(
            final Level level,
            final Player player,
            final InteractionHand hand,
            final CallbackInfoReturnable<Item> cir
    ) {
        if (level.isClientSide()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.has(FrsDataComponents.WEAPON_FORMULA)) {
                Optional<Entity> target = ActionUtil.raycastEntity(player, 20);
                if (target.isPresent()) {
                    PacketsC2S.weaponTargetedInteractionC2S(stack, WeaponActionTypes.ATTACK, target.get());
                } else {
                    PacketsC2S.weaponInteractionC2S(stack, WeaponActionTypes.ATTACK);
                }
            }
        }
    }
}
