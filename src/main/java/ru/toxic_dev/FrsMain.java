package ru.toxic_dev;

import net.fabricmc.api.ModInitializer;

import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.toxic_dev.commands.Commands;
import ru.toxic_dev.config.DatabaseConnectionConfig;
import ru.toxic_dev.config.ItemsWeightConfig;
import ru.toxic_dev.data_components.DataComponents;
import ru.toxic_dev.effects.Effects;
import ru.toxic_dev.events_sub.EventsSubscription;
import ru.toxic_dev.items.ModCreativeTabs;
import ru.toxic_dev.items.ModItems;
import ru.toxic_dev.network.common.PacketsS2C;
import ru.toxic_dev.network.common.ServerPacketHandler;
import ru.toxic_dev.ttrpg.encounter.EncounterServer;

import java.io.File;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Main mod class for the FRS (Tabletop RPG System) mod.
 * Initializes all mod components including items, effects, commands, and network handlers.
 */
public class FrsMain implements ModInitializer {
	public static final String MOD_ID = "frs";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static ConcurrentHashMap<UUID, EncounterServer> ENCOUNTER_STORAGE;
	public static DatabaseConnectionConfig DATABASE_CONNECTION_CONFIG = new DatabaseConnectionConfig(new File("config/frs_database.properties"));
	public static ItemsWeightConfig ITEMS_WEIGHT_CONFIG = new ItemsWeightConfig(new File("config/frs_items_weight.properties"));


    /**
     * Initializes the mod on server startup.
     * Registers data components, effects, items, commands, and event handlers.
     */
	@Override
	public void onInitialize() {
		DataComponents.initialize();
		Effects.initialize();
		ITEMS_WEIGHT_CONFIG.fillConfigWithBaseValues();
		ModItems.initialize();
		ModCreativeTabs.register();
		ENCOUNTER_STORAGE = new ConcurrentHashMap<>();
		PacketsS2C.registerPayloadsS();
		ServerPacketHandler.registerPacketReceiver();
		Commands.register();
		EventsSubscription.subscribe();
	}
}