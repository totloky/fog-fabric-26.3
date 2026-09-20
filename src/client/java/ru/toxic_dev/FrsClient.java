package ru.toxic_dev;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import ru.toxic_dev.chat.ClientChatManager;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolumes;
import ru.toxic_dev.gui.*;
import ru.toxic_dev.lighter.TargetHighlightClient;
import ru.toxic_dev.network.ClientPacketHandler;
import ru.toxic_dev.network.PacketsC2S;
import ru.toxic_dev.ttrpg.EncounterClient;
import ru.toxic_dev.ttrpg.abilities.Ability;
import ru.toxic_dev.ttrpg.abilities.AbilityShape;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.PlayerFrsFieldsAccessor;

import java.util.LinkedHashMap;
import java.util.UUID;

public class FrsClient implements ClientModInitializer {
	public static LinkedHashMap<UUID, EncounterClient> CLIENT_ENCOUNTERS;
	public static ClientChatManager CLIENT_CHAT_MANAGER;
	public static int PERMISSION_LEVEL;
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
			Identifier.fromNamespaceAndPath(FrsMain.MOD_ID, "keyboard")
	);
	private static KeyMapping keyBindingB;
	private static KeyMapping keyBindingO;
	private static KeyMapping keyBindingC;

	public static Ability SELECTED_ABILITY;

	@Override
	public void onInitializeClient() {
		ClientPacketHandler.registerPacketReceiver();

		CLIENT_ENCOUNTERS = new LinkedHashMap<>();
		CLIENT_CHAT_MANAGER = new ClientChatManager(ChatChannels.COMMON, ChatVolumes.SPEECH);
		subscribeWorldJoinEvent();
		subscribeWorldDisconnectEvent();
		registerTargetHighlight();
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

	private void registerTargetHighlight() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player != null) {
				TargetHighlightClient.tick(client);
			}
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
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_O,
				CATEGORY
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (keyBindingO.consumeClick()) {
				if (client.player != null) {
					client.setScreenAndShow(new CharacterSheetScreen());
				}
			}
		});

		keyBindingC = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.frs.useAbility",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_C,
				CATEGORY
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (keyBindingC.consumeClick()) {
				if (client.player != null) {
					if (SELECTED_ABILITY == null) {
						return;
					}

					if (SELECTED_ABILITY.abilityTarget().equals(AbilityShape.DIRECTED)) {
						Entity target = ActionUtil.raycastEntity(client.player, SELECTED_ABILITY.range()).orElse(null);
						if (target != null) {
							PacketsC2S.abilityTargetedInteractionC2S(
									SELECTED_ABILITY,
									target
							);
						} else {
							// TODO: Replace with user feedback
						}
					} else {
						PacketsC2S.abilityInteractionC2S(SELECTED_ABILITY);
					}
				}
			}
		});

		keyBindingB = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.frs.encounter",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_B,
				CATEGORY
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (keyBindingB.consumeClick()) {
				Player serverPlayer = client.player;
				if (serverPlayer == null) return;

				FrsAttributesContainer container = PlayerFrsFieldsAccessor.getAttributes(serverPlayer);
				if (PERMISSION_LEVEL >= 2) {
					client.setScreenAndShow(new EncountersListScreen());
				} else if (container.getEncounterData().isEncounterInProgress()) {
					client.setScreenAndShow(new EncounterScreen(CLIENT_ENCOUNTERS.get(container.getEncounterData().getEncounter())));
				} else {
					// TODO: Replace with user feedback
				}
			}
		});
	}
}