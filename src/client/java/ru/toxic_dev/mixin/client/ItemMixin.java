package ru.toxic_dev.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.toxic_dev.ActionUtil;
import ru.toxic_dev.FrsMain;
import ru.toxic_dev.data_components.FrsDataComponents;
import ru.toxic_dev.network.PacketsC2S;
import ru.toxic_dev.ttrpg.ActionTypes;
import ru.toxic_dev.ttrpg.abilities.Ability;
import ru.toxic_dev.ttrpg.abilities.AbilityShape;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesAccessor;

import java.util.Optional;

@Environment(EnvType.CLIENT)
@Mixin(Item.class)
public abstract class ItemMixin implements FrsAttributesAccessor {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private static void weaponUsage(
            final Level level,
            final Player player,
            final InteractionHand hand,
            final CallbackInfoReturnable<Item> cir
    ) {
       if (level.isClientSide()) {
            ItemStack stack = player.getItemInHand(hand);
            /*if (stack.has(FrsDataComponents.ITEM_ABILITY)) {
                Ability ability = stack.get(FrsDataComponents.ITEM_ABILITY).ability();
                if (ability.type().equals(AbilityShape.AREA)) {
                    Optional<HitResult> target = ActionUtil.raycastBlockOrEntity(player, ability.range());
                    if (target.isPresent()) {
                        FrsMain.LOGGER.info(target.toString());
                    } else {
                        FrsMain.LOGGER.info("No target");
                    }
                } else if (ability.type().equals(AbilityShape.DIRECTED)) {
                    Optional<Entity> target = ActionUtil.raycastEntity(player, ability.range());
                    if (target.isPresent()) {
                        PacketsC2S.abilityTargetedInteractionC2S(stack, target.get());
                    } else {
                        player.sendSystemMessage(Component.literal("Wrong target"));
                    }
                }
            } else*/ if (stack.has(FrsDataComponents.WEAPON_DATA)) {
                float rayLength = stack.get(FrsDataComponents.WEAPON_DATA).data().getWeaponRange();
                Optional<Entity> target = ActionUtil.raycastEntity(player, rayLength);
                if (target.isPresent()) {
                    PacketsC2S.weaponTargetedInteractionC2S(stack, ActionTypes.ATTACK, target.get());
                } else {
                    PacketsC2S.weaponInteractionC2S(stack, ActionTypes.ATTACK);
                }
            }
        }
    }
}
