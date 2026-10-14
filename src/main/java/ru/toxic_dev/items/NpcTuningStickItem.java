package ru.toxic_dev.items;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import ru.toxic_dev.items.bridges.NpcTuningClient;

/**
 * Item that allows GMs to configure NPC attributes when used.
 * Opens a GUI screen for assigning stats to entities when right-clicked.
 */
public class NpcTuningStickItem extends Item {

    /**
     * Constructs a new NpcTuningStickItem.
     *
     * @param properties the item properties
     */
    public NpcTuningStickItem(Properties properties) {
        super(properties);
    }

    /**
     * Called when the item is used by a player.
     * Opens the NPC tuning screen on the client side.
     *
     * @param level the level
     * @param user the player using the item
     * @param hand the hand used
     * @return SUCCESS if the interaction was handled
     */
    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        if (level.isClientSide()) {
            return NpcTuningClient.get().openScreen(user, hand);
        }
        return InteractionResult.SUCCESS;
    }
}
