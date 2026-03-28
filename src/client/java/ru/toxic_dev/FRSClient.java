package ru.toxic_dev;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import org.lwjgl.glfw.GLFW;
import ru.toxic_dev.chat.ClientChatManager;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolume;
import ru.toxic_dev.gui.CharacterSheetScreen;
import ru.toxic_dev.gui.EncounterBarHud;
import ru.toxic_dev.gui.EncounterScreen;
import ru.toxic_dev.gui.EncountersListScreen;
import ru.toxic_dev.network.ClientPacketHandler;
import ru.toxic_dev.ttrpg.EncounterClient;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.PlayerFrsAttributesAccessor;

import java.util.LinkedHashMap;
import java.util.UUID;

public class FRSClient implements ClientModInitializer {

	public static LinkedHashMap<UUID, EncounterClient> CLIENT_ENCOUNTERS;
	public static ClientChatManager CLIENT_CHAT_MANAGER;
	public static int PERMISSION_LEVEL;
	private static KeyBinding keyBindingO;
	private static KeyBinding keyBindingB;

	@Override
	public void onInitializeClient() {
		ClientPacketHandler.registerPacketReceiver();

		CLIENT_ENCOUNTERS = new LinkedHashMap<>();
		CLIENT_CHAT_MANAGER = new ClientChatManager(ChatChannels.COMMON, ChatVolume.SPEECH);
		subscribeWorldJoinEvent();
		subscribeWorldDisconnectEvent();
		registerGui();
		EncounterBarHud.initialize();
    }


	private void subscribeWorldJoinEvent() {
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
		});
	}

	private void subscribeWorldDisconnectEvent() {
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			CLIENT_ENCOUNTERS.clear();
		});
	}


	private void registerGui() {
		keyBindingO = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.frs.characterSheet",
				InputUtil.Type.KEYSYM,
				GLFW.GLFW_KEY_O,
				KeyBinding.Category.GAMEPLAY
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (keyBindingO.wasPressed()) {
				client.setScreen(new CharacterSheetScreen());
			}
		});


		keyBindingB = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.frs.encounter",
				InputUtil.Type.KEYSYM,
				GLFW.GLFW_KEY_B,
				KeyBinding.Category.GAMEPLAY
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (keyBindingB.wasPressed()) {
				PlayerEntity serverPlayer = client.player;
				FrsAttributesContainer container = PlayerFrsAttributesAccessor.getAttributes(serverPlayer);
				if (PERMISSION_LEVEL >= 2) {
					client.setScreen(new EncountersListScreen());
				} else if (container.isEncounterInProgress()) {
					client.setScreen(new EncounterScreen(CLIENT_ENCOUNTERS.get(container.getEncounter())));
				} else {
					System.out.println("aaa");
				}
			}
		});
	}
}