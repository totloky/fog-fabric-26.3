package ru.toxic_dev.items;

import net.minecraft.world.item.Item;

/**
 * Saddle item that allows GMs to ride NPCs.
 * When held in hand, enables the interaction to mount LivingEntities.
 */
public class GmSaddleItem extends Item {

    /**
     * Constructs a new GmSaddleItem.
     *
     * @param properties the item properties
     */
    public GmSaddleItem(Properties properties) {
        super(properties);
    }
}
