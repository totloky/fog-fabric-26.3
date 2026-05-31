package ru.toxic_dev;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;
import ru.toxic_dev.chat.ClientChatManager;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolumes;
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
	private static KeyMapping keyBindingO;
	private static KeyMapping keyBindingB;

	@Override
	public void onInitializeClient() {
		ClientPacketHandler.registerPacketReceiver();

		CLIENT_ENCOUNTERS = new LinkedHashMap<>();
		CLIENT_CHAT_MANAGER = new ClientChatManager(ChatChannels.COMMON, ChatVolumes.SPEECH);
		subscribeWorldJoinEvent();
		subscribeWorldDisconnectEvent();
		registerGui();
		EncounterBarHud.onInitialize();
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

	/**
	 * Registers keybindings and their corresponding GUI screens.
	 * - O key: Opens the character sheet
	 * - B key: Opens encounter screen (for GMs) or encounter status (for players)
	 */
	private void registerGui() {
		keyBindingO = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.frs.characterSheet",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_O,
				KeyMapping.Category.GAMEPLAY
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (keyBindingO.consumeClick()) {
				if (client.player != null) {
					client.setScreen(new CharacterSheetScreen());
				}
			}
		});

		keyBindingB = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.frs.encounter",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_B,
				KeyMapping.Category.GAMEPLAY
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (keyBindingB.consumeClick()) {
				Player serverPlayer = client.player;
				if (serverPlayer == null) return;

				FrsAttributesContainer container = PlayerFrsAttributesAccessor.getAttributes(serverPlayer);
				if (PERMISSION_LEVEL >= 2) {
					client.setScreen(new EncountersListScreen());
				} else if (container.isEncounterInProgress()) {
					client.setScreen(new EncounterScreen(CLIENT_ENCOUNTERS.get(container.getEncounter())));
				} else {
					System.out.println("aaa"); // TODO: Replace with user feedback
				}
			}
		});
	}
}