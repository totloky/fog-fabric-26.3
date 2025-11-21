package ru.toxic_dev;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.toxic_dev.config.Config;
import ru.toxic_dev.events_sub.EventsSubscription;
import ru.toxic_dev.network.common.PacketsS2C;
import ru.toxic_dev.network.common.ServerPacketHandler;
import ru.toxic_dev.ttrpg.EncounterServer;
import ru.toxic_dev.ttrpg.FRSComponents;

import java.io.File;
import java.util.HashMap;
import java.util.UUID;

import static ru.toxic_dev.commands.CommandRoll.registerRollCommand;

public class FRS implements ModInitializer {
	public static final String MOD_ID = "FRS";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static HashMap<UUID, EncounterServer> ENCOUNTER_STORAGE;
	public static Config CONFIG = new Config(new File("config/frs.properties"));


	@Override
	public void onInitialize() {
		ENCOUNTER_STORAGE = new HashMap<>();
		PacketsS2C.registerPayloadsS();
		ServerPacketHandler.registerPacketReceiver();
		FRSComponents.init();
		registerRollCommand();
		EventsSubscription.subscribe();
	}
}