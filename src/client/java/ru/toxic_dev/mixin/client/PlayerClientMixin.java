package ru.toxic_dev.mixin.client;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.toxic_dev.FrsClient;
import ru.toxic_dev.ttrpg.EncounterClient;
import ru.toxic_dev.ttrpg.attributes.AttributesContainer;
import ru.toxic_dev.utils.accessors.PlayerFieldsAccessorUtil;

import static ru.toxic_dev.FrsMain.LOGGER;

/**
 * Client-side mixin for Player movement restriction during encounters.
 * Provides immediate feedback and prevents desync by blocking movement on client side.
 */
@Mixin(Player.class)
public class PlayerClientMixin {
    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void restrictMovementDuringEncounter(final CallbackInfo ci) {
        Player player = (Player) (Object) this;

        // Only apply on client side for local player
        if (player.level().isClientSide() && player instanceof LocalPlayer localPlayer) {
            AttributesContainer container = PlayerFieldsAccessorUtil.getAttributes(player);

            if (container.getEncounterData().getEncounter() != null && container.getEncounterData().isEncounterInProgress()) {
                EncounterClient encounterClient = FrsClient.CLIENT_ENCOUNTERS.get(container.getEncounterData().getEncounter());

                if (encounterClient != null && !encounterClient.isPlayerGM()) {
                    if (!encounterClient.whoseTurnItIs().equals(player.getUUID())) {
                        ci.cancel();
                        return;
                    }

                    if (container.getEncounterData().getMovementPoints() <= 0 && container.getEncounterData().getActions() <= 0) {
                        LOGGER.info("No movement points or actions left");
                        ci.cancel();
                    }
                }
            }
        }
    }
}
