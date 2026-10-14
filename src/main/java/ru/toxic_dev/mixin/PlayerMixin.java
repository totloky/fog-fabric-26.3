package ru.toxic_dev.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.toxic_dev.FrsMain;
import ru.toxic_dev.items.ModItems;
import ru.toxic_dev.network.common.PacketsS2C;
import ru.toxic_dev.ttrpg.abilities.Ability;
import ru.toxic_dev.ttrpg.attributes.AttributesContainer;
import ru.toxic_dev.utils.accessors.AttributesAccessor;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesManager;
import ru.toxic_dev.utils.accessors.EntityFieldsAccessorUtil;
import ru.toxic_dev.utils.accessors.PlayerFieldsAccessorUtil;
import ru.toxic_dev.ttrpg.encounter.EncounterServer;

import java.util.ArrayList;
import java.util.UUID;

/**
 * Mixin that adds FRS attributes functionality to Player entities.
 * Implements FrsAttributesAccessor interface to provide attribute storage and retrieval.
 */
@Mixin(Player.class)
public abstract class PlayerMixin implements AttributesAccessor {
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

    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void restrictMovementDuringEncounter(final CallbackInfo ci) {
        Player player = (Player) (Object) this;

        if (!player.level().isClientSide() && player instanceof ServerPlayer) {
            AttributesContainer container = PlayerFieldsAccessorUtil.getAttributes(player);

            if (container.getEncounterData().getEncounter() != null && container.getEncounterData().isEncounterInProgress()) {
                EncounterServer encounter = FrsMain.ENCOUNTER_STORAGE.get(container.getEncounterData().getEncounter());
                UUID playerUuid = player.getUUID();

                if (encounter != null && !encounter.getGmUuidList().contains(playerUuid)) {
                    if (!encounter.checkTurn(playerUuid)) {
                        ci.cancel();
                        return;
                    }

                    if (container.getEncounterData().getMovementPoints() <= 0 && container.getEncounterData().getActions() <= 0) {
                        player.teleportTo(
                            player.blockPosition().getX() + 0.5,
                            player.getY(),
                            player.blockPosition().getZ() + 0.5
                        );
                        ci.cancel();
                        return;
                    }
                }

                int currentX = player.blockPosition().getX();
                int currentY = player.blockPosition().getY();
                int currentZ = player.blockPosition().getZ();

                boolean positionChanged = (currentX != container.getEncounterData().getLastX() ||
                                          currentY != container.getEncounterData().getLastY() ||
                                          currentZ != container.getEncounterData().getLastZ());

                if (positionChanged) {
                    container.getEncounterData().setLastCoordinates(currentX, currentY, currentZ);

                    if (container.getEncounterData().getMovementPoints() == 0 && container.getEncounterData().getActions() > 0) {
                        FrsAttributesManager.consumeActionPoint(player, 1.0f);
                        int blocksSpeed = container.getBlocksSpeed();
                        if (blocksSpeed > 0) {
                            FrsAttributesManager.updateMovementPoints(player, blocksSpeed);
                        }
                    }

                    if (container.getEncounterData().getMovementPoints() > 0) {
                        FrsAttributesManager.updateMovementPoints(player, container.getEncounterData().getMovementPoints() - 1);
                    } else {
                        ci.cancel();
                    }
                }
            }
        }
    }

    @Inject(method = "interactOn", at = @At("HEAD"), cancellable = true)
    private void onInteractWithEntity(Entity entity, InteractionHand hand, Vec3 location,
                                      CallbackInfoReturnable<InteractionResult> cir) {
        Player self = (Player) (Object) this;

        if (!self.isCreative()) {
            return;
        }

        if (!(entity instanceof LivingEntity || entity instanceof Player)) {
            return;
        }

        if (self.isPassenger()) {
            return;
        }

        // Check if player is holding GM saddle in either hand
        ItemStack mainHandItem = self.getItemInHand(InteractionHand.MAIN_HAND);
        ItemStack offHandItem = self.getItemInHand(InteractionHand.OFF_HAND);
        boolean hasSaddle = mainHandItem.is(ModItems.GM_SADDLE) || offHandItem.is(ModItems.GM_SADDLE);

        if (!hasSaddle) {
            return;
        }

        if (self.getAbilities().flying) {
            self.getAbilities().flying = false;
            self.onUpdateAbilities();
        }

        self.startRiding(entity);

        // Send entity attributes to client if GM is riding a LivingEntity
        if (!self.level().isClientSide() && entity instanceof LivingEntity livingEntity && self instanceof ServerPlayer serverPlayer) {
            AttributesContainer attributes = EntityFieldsAccessorUtil.getAttributes(livingEntity);
            ArrayList<Ability> abilities = ((AttributesAccessor) livingEntity).frs$getAbilities();
            if (attributes != null) {
                PacketsS2C.sendEntityAttributes(attributes, abilities, livingEntity.getUUID(), serverPlayer);
            }
        }

        // TODO. Add logic to prevent player from riding
        //       mobs that are not allowed to be ridden
        cir.setReturnValue(InteractionResult.SUCCESS);
    }
}