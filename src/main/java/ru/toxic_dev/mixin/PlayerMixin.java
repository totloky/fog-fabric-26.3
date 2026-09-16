package ru.toxic_dev.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.toxic_dev.FrsMain;
import ru.toxic_dev.ttrpg.abilities.Ability;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesAccessor;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesManager;
import ru.toxic_dev.ttrpg.attributes.PlayerFrsFieldsAccessor;
import ru.toxic_dev.ttrpg.encounter.EncounterServer;

import java.util.ArrayList;
import java.util.UUID;

/**
 * Mixin that adds FRS attributes functionality to Player entities.
 * Implements FrsAttributesAccessor interface to provide attribute storage and retrieval.
 */
@Mixin(Player.class)
public abstract class PlayerMixin implements FrsAttributesAccessor {

    @Unique
    private FrsAttributesContainer frs$attributes = new FrsAttributesContainer();

    @Unique
    private ArrayList<Ability> frs$abilities = new ArrayList<>();


    @Unique
    public FrsAttributesContainer frs$getAttributes() {
        return this.frs$attributes;
    }


    @Unique
    public void frs$setAttributes(FrsAttributesContainer attributes) {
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
            FrsAttributesContainer container = PlayerFrsFieldsAccessor.getAttributes(player);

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
}