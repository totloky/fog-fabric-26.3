package ru.toxic_dev.items;


import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import java.util.function.Function;

/**
 * Класс, в котором регистрируются все предметы мода.
 * <p>
 * Каждый предмет создаётся через {@link #register(ResourceKey, Function, Item.Properties)}
 * и добавляется в нужную креативную вкладку.
 */
public final class ModItems {

    private ModItems() {
    }

    public static <T extends Item> T register(ResourceKey<Item> itemKey,
                                              Function<Item.Properties, T> itemFactory,
                                              Item.Properties settings) {
        T item = itemFactory.apply(settings.setId(itemKey));
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        return item;
    }

    public static final ResourceKey<Item> NPC_TUNING_STICK_KEY = ModItemIds.create("npc_tuning_stick");
    public static final Item NPC_TUNING_STICK = register(
            NPC_TUNING_STICK_KEY,
            NpcTuningStickItem::new,
                    new Item.Properties()
            );

    public static final ResourceKey<Item> GM_SADDLE_KEY = ModItemIds.create("gm_saddle");
    public static final Item GM_SADDLE = register(
            GM_SADDLE_KEY,
            GmSaddleItem::new,
                    new Item.Properties()
            );

    public static void initialize() {
    }
}