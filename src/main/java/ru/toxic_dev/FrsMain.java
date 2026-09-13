package ru.toxic_dev;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.toxic_dev.commands.FrsCommands;
import ru.toxic_dev.config.DatabaseConnectionConfig;
import ru.toxic_dev.config.ItemsWeightConfig;
import ru.toxic_dev.data_components.FrsDataComponents;
import ru.toxic_dev.effects.Effects;
import ru.toxic_dev.events_sub.EventsSubscription;
import ru.toxic_dev.network.common.PacketsS2C;
import ru.toxic_dev.network.common.ServerPacketHandler;
import ru.toxic_dev.ttrpg.encounter.EncounterServer;

import java.io.File;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class FrsMain implements ModInitializer {
	public static final String MOD_ID = "frs";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static ConcurrentHashMap<UUID, EncounterServer> ENCOUNTER_STORAGE;
	public static DatabaseConnectionConfig DATABASE_CONNECTION_CONFIG = new DatabaseConnectionConfig(new File("config/frs_database.properties"));
	public static ItemsWeightConfig ITEMS_WEIGHT_CONFIG = new ItemsWeightConfig(new File("config/frs_items_weight.properties"));


	@Override
	public void onInitialize() {
		FrsDataComponents.initialize();
		Effects.initialize();
		ITEMS_WEIGHT_CONFIG.fillConfigWithBaseValues();
		ENCOUNTER_STORAGE = new ConcurrentHashMap<>();
		PacketsS2C.registerPayloadsS();
		ServerPacketHandler.registerPacketReceiver();
		FrsCommands.register();
		EventsSubscription.subscribe();
	}
}