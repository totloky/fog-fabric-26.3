package ru.toxic_dev.ttrpg.encounter;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import ru.toxic_dev.chat.MessageSender;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolumes;
import ru.toxic_dev.chat.message_templates.DamageMessage;
import ru.toxic_dev.chat.message_templates.WeaponMessage;
import ru.toxic_dev.data_components.DataComponents;
import ru.toxic_dev.network.common.PacketsS2C;
import ru.toxic_dev.ttrpg.ActionTypes;
import ru.toxic_dev.ttrpg.DefenseType;
import ru.toxic_dev.ttrpg.abilities.Ability;
import ru.toxic_dev.ttrpg.attributes.StrictStats;
import ru.toxic_dev.utils.DiceResultPairUtil;
import ru.toxic_dev.utils.RollingUtil;
import ru.toxic_dev.ttrpg.attributes.AttributesManager;

import java.util.*;

import static ru.toxic_dev.FrsMain.ENCOUNTER_STORAGE;

/**
 * Server-side implementation of an encounter (combat/event session).
 * Manages participants, turn order, and encounter state for a group of players and entities.
 */
public class EncounterServer implements Encounter {
    public boolean inProgress = false;
    public ArrayList<EncounterEntityImage> encounterImages;
    public ArrayList<ServerPlayer> encounterPlayers;
    public UUID encounterUUID;
    public List<UUID> gmUuidList;
    public MinecraftServer server;
    private List<UUID> pendingAttackTargets;
    private UUID pendingAttackAttacker;
    private ItemStack pendingAttackWeapon;
    private Ability pendingAttackAbility;
    private EncounterState currentState;
    private Set<UUID> pendingRolls;
    private Map<UUID, Integer> initiativeRolls;

    /**
     * Creates a new encounter session with the specified Game Master.
     *
     * @param server the Minecraft server instance
     * @param gm the ServerPlayer acting as the Game Master for this encounter
     */
    public EncounterServer(MinecraftServer server, ServerPlayer gm) {
        this.encounterImages = new ArrayList<>();
        this.gmUuidList = new ArrayList<>();
        this.gmUuidList.add(gm.getUUID());
        this.server = server;
        this.currentState = EncounterState.POPULATING;
        this.pendingRolls = new HashSet<>();
        this.initiativeRolls = new HashMap<>();
    }

    /**
     * Advances to the next turn in the encounter by rotating the entity order.
     * Sends updated encounter content to all recipients.
     */
    public void nextTurn() {
        if (encounterImages.getFirst().entityType.equals(EncounterEntityTypes.PLAYER)) {
            AttributesManager.onEncounterTurnEnd(server.getPlayerList().getPlayer(encounterImages.getFirst().getEntityUuid()));
        }

        EncounterEntityImage entity = this.encounterImages.removeFirst();
        this.encounterImages.addLast(entity);

        if (encounterImages.getFirst().entityType.equals(EncounterEntityTypes.PLAYER)) {
            AttributesManager.onEncounterTurnStart(server.getPlayerList().getPlayer(encounterImages.getFirst().getEntityUuid()));
        }
        PacketsS2C.sendEncounterContent(this, getRecipients());
    }

    /**
     * Starts the encounter, marking it as in progress and updating all participants' attributes.
     */
    public void startEncounter() {
        this.inProgress = true;
        for (ServerPlayer player: getRecipients()) {
            AttributesManager.startPlayerEncounter(player, this.encounterUUID);
        }
    }

    /**
     * Adds entity images to the encounter and refreshes the player list.
     *
     * @param entities the list of EncounterEntityImage objects to add
     */
    public void addImages(List<EncounterEntityImage> entities) {
        this.encounterImages.addAll(entities);
        refillEncounterPlayers();
    }

    /**
     * Removes entity images by their UUIDs and refreshes the player list.
     *
     * @param entitiesUuidList the list of UUIDs identifying which entities to remove
     */
    public void removeImages(List<UUID> entitiesUuidList) {
        List<EncounterEntityImage> foundedImages = encounterImages.stream()
                .filter(entity -> entitiesUuidList.contains(entity.getEntityUuid()))
                .toList();

        this.encounterImages.removeAll(foundedImages);
        refillEncounterPlayers();
    }

    /**
     * Ends the encounter, unmarks all players and cleans up resources.
     */
    public void endEncounter() {
        if (encounterPlayers != null) {
            for (ServerPlayer player: encounterPlayers) {
                unmarkPlayer(player);
            }
        }

        ENCOUNTER_STORAGE.remove(this.encounterUUID);
    }

    public boolean primaryAction(Entity entity) {
        if (checkTurn(entity.getUUID())) {
            return AttributesManager.consumeActionPoint((LivingEntity) entity, 1);
        }
        return false;
    }

    /**
     * Returns a list of all players participating in this encounter, including GMs.
     *
     * @return a List of ServerPlayer recipients
     */
    public List<ServerPlayer> getRecipients() {
        List<ServerPlayer> recipientsList = new ArrayList<>();
        if (encounterPlayers != null) {
            recipientsList.addAll(encounterPlayers);
        }

        if (gmUuidList != null) {
            for (UUID Uuid : gmUuidList) {
                ServerPlayer e = server.getPlayerList().getPlayer(Uuid);
                if (!recipientsList.contains(e)) recipientsList.add(e);
            }
        }
        return recipientsList;
    }

    public UUID getWhoseTurnUuid() {
        return encounterImages.getFirst().getEntityUuid();
    }

    public boolean checkTurn(UUID uuid) {
        return getWhoseTurnUuid().equals(uuid);
    }

    /**
     * Sets the pending attack state for a weapon attack, indicating that an attack is awaiting player response.
     *
     * @param attackerUuid the UUID of the attacking entity
     * @param targetUuids the list of UUIDs of the target entities
     * @param weapon the weapon being used for the attack
     */
    public void setPendingAttack(UUID attackerUuid, List<UUID> targetUuids, ItemStack weapon) {
        this.pendingAttackAttacker = attackerUuid;
        this.pendingAttackTargets = new ArrayList<>(targetUuids);
        this.pendingAttackWeapon = weapon;
        this.pendingAttackAbility = null;
        changeState(EncounterState.WAITING_FOR_ATTACK);
        this.pendingRolls.clear();
        this.pendingRolls.addAll(targetUuids);
    }

    /**
     * Sets the pending attack state for an ability attack, indicating that an attack is awaiting player response.
     *
     * @param attackerUuid the UUID of the attacking entity
     * @param targetUuids the list of UUIDs of the target entities
     * @param ability the ability being used for the attack
     */
    public void setPendingAttack(UUID attackerUuid, List<UUID> targetUuids, Ability ability) {
        this.pendingAttackAttacker = attackerUuid;
        this.pendingAttackTargets = new ArrayList<>(targetUuids);
        this.pendingAttackWeapon = null;
        this.pendingAttackAbility = ability;
        changeState(EncounterState.WAITING_FOR_ATTACK);
        this.pendingRolls.clear();
        this.pendingRolls.addAll(targetUuids);
    }

    /**
     * Clears the pending attack state.
     */
    public void clearPendingAttack() {
        this.pendingAttackAttacker = null;
        this.pendingAttackTargets = null;
        this.pendingAttackWeapon = null;
        this.pendingAttackAbility = null;
        changeState(EncounterState.NORMAL);
        this.pendingRolls.clear();
    }

    /**
     * Returns whether there is a pending attack awaiting response.
     *
     * @return true if an attack is pending, false otherwise
     */
    public boolean hasPendingAttack() {
        return pendingAttackTargets != null && !pendingAttackTargets.isEmpty() && pendingAttackAttacker != null;
    }

    /**
     * Returns the list of UUIDs of the pending attack targets.
     *
     * @return the list of target UUIDs, or null if no pending attack
     */
    public List<UUID> getPendingAttackTargets() {
        return pendingAttackTargets;
    }

    /**
     * Returns the UUID of the pending attack attacker.
     *
     * @return the attacker UUID, or null if no pending attack
     */
    public UUID getPendingAttackAttacker() {
        return pendingAttackAttacker;
    }

    /**
     * Returns the weapon being used in the pending attack.
     *
     * @return the weapon ItemStack, or null if no pending attack or if ability is used
     */
    public ItemStack getPendingAttackWeapon() {
        return pendingAttackWeapon;
    }

    /**
     * Returns the ability being used in the pending attack.
     *
     * @return the Ability, or null if no pending attack or if weapon is used
     */
    public Ability getPendingAttackAbility() {
        return pendingAttackAbility;
    }

    /**
     * Returns whether the pending attack uses a weapon (vs ability).
     *
     * @return true if weapon attack, false if ability attack or no pending attack
     */
    public boolean isWeaponAttack() {
        return pendingAttackWeapon != null;
    }

    /**
     * Refreshes the list of encounter players based on current entity images.
     * Unmarks players who are no longer in the encounter and marks new ones.
     */
    private void refillEncounterPlayers() {
        List<ServerPlayer> newEncounterPlayers = encounterImages.stream()
                .filter(e -> e.entityType.equals(EncounterEntityTypes.PLAYER))
                .map(e -> server.getPlayerList().getPlayer(e.getEntityUuid()))
                .filter(Objects::nonNull)
                .toList();

        if (encounterPlayers != null) {
            encounterPlayers.stream()
                    .filter(player -> !newEncounterPlayers.contains(player))
                    .forEach(this::unmarkPlayer);
        }

        newEncounterPlayers.forEach(this::markPlayer);

        this.encounterPlayers = new ArrayList<>(newEncounterPlayers);
    }

    public void processAttackWithDefence(LivingEntity source, LivingEntity target) {
        DefenseType defenseType;
        if (this.isWeaponAttack()) {
            defenseType = this.getPendingAttackWeapon().get(DataComponents.WEAPON_DATA).data().getDefenseType();
        } else {
            defenseType = this.getPendingAttackAbility().defenseType();
        }

        switch (defenseType) {
            case DEFENCE:
                DiceResultPairUtil attackRoll = RollingUtil.rollWeaponAttack(this.getPendingAttackWeapon(), source);
                DiceResultPairUtil defenceRoll = RollingUtil.rollWeaponAttack(target.getActiveItem(), target);
                WeaponMessage weaponAttackMessage  = new WeaponMessage(
                        source.getDisplayName(),
                        target.getDisplayName(),
                        pendingAttackWeapon.getStyledHoverName(),
                        attackRoll.getTextResult(),
                        ActionTypes.ATTACK,
                        ChatChannels.ROLL,
                        ChatVolumes.SPEECH
                );
                WeaponMessage weaponDefenceMessage = new WeaponMessage(
                        source.getDisplayName(),
                        target.getDisplayName(),
                        pendingAttackWeapon.getStyledHoverName(),
                        defenceRoll.getTextResult(),
                        ActionTypes.DEFENCE,
                        ChatChannels.ROLL,
                        ChatVolumes.SPEECH
                );
                MessageSender.sendMessage(weaponAttackMessage, server, source);
                MessageSender.sendMessage(weaponDefenceMessage, server, target);
                if (attackRoll.getResultNumber() > defenceRoll.getResultNumber()) {
                    DiceResultPairUtil damageRoll = RollingUtil.rollWeaponDamage(pendingAttackWeapon, source);
                    DamageMessage message = new DamageMessage(
                            source.getDisplayName(),
                            target.getDisplayName(),
                            pendingAttackWeapon.getStyledHoverName(),
                            damageRoll.getTextResult(),
                            ChatChannels.ROLL,
                            ChatVolumes.SPEECH
                    );
                    MessageSender.sendMessage(message, server, source);
                }
                break;
            case SAVING_THROW:
                int stresult = RollingUtil.rollStat(StrictStats.FLAIR, target).getResultNumber();
                break;
            case ABILITY_CHECK:
                int acresult = RollingUtil.rollStat(StrictStats.MIND, target).getResultNumber();
                break;
        }

    }

    public void processAttackWithoutDefence(LivingEntity source, LivingEntity target) {
        DefenseType defenseType;
        if (this.isWeaponAttack()) {
            defenseType = this.getPendingAttackWeapon().get(DataComponents.WEAPON_DATA).data().getDefenseType();
        } else {
            defenseType = this.getPendingAttackAbility().defenseType();
        }

        DiceResultPairUtil damageRoll;

        switch (defenseType) {
            case DEFENCE:
                damageRoll = RollingUtil.rollWeaponDamage(this.getPendingAttackWeapon(), source);
                break;
            case SAVING_THROW:
                damageRoll = RollingUtil.rollAbility(this.getPendingAttackWeapon(), source);
                break;
            case ABILITY_CHECK:

                break;
        }



    }

    /**
     * Marks a player as participating in this encounter by updating their attributes.
     *
     * @param player the ServerPlayer to mark
     */
    public void markPlayer(ServerPlayer player) {
        AttributesManager.placePlayerInEncounter(player, this.encounterUUID);
        if (this.inProgress) {
            AttributesManager.startPlayerEncounter(player, this.encounterUUID);
        }
    }

    /**
     * Unmarks a player, removing encounter-related flags from their attributes.
     *
     * @param player the ServerPlayer to unmark
     */
    public void unmarkPlayer(ServerPlayer player) {
        AttributesManager.removePlayerFromEncounter(player, this.encounterUUID);
    }

    /**
     * Unmarks multiple players at once.
     *
     * @param players the list of ServerPlayer objects to unmark
     */
    public void unmarkPlayers(List<ServerPlayer> players) {
        if (encounterPlayers != null) {
            for (ServerPlayer player: players) {
                AttributesManager.removePlayerFromEncounter(player, this.encounterUUID);
            }
        }
    }

    /**
     * Notifies the encounter that a player has disconnected.
     *
     * @param player the disconnected ServerPlayer
     */
    public void notifyAboutPlayerDisconnect(ServerPlayer player) {
        this.encounterPlayers.remove(player);
    }

    /**
     * Notifies the encounter that a player has reconnected.
     *
     * @param player the reconnected ServerPlayer
     */
    public void notifyAboutPlayerReconnect(ServerPlayer player) {
        this.encounterPlayers.add(player);
        markPlayer(player);
    }

    /**
     * Sets the unique identifier for this encounter.
     *
     * @param uuid the UUID to assign
     */
    public void setEncounterUUID(UUID uuid) {
        this.encounterUUID = uuid;
    }

    /**
     * Returns the unique identifier for this encounter.
     *
     * @return the encounter UUID
     */
    public UUID getEncounterUUID() {
        return this.encounterUUID;
    }

    /**
     * Refills the encounter with a new list of entity images and refreshes players.
     *
     * @param encounterEntities the list of ServerEncounterEntityImage objects
     */
    public void refillEncounterEntities(List<ServerEncounterEntityImage> encounterEntities) {
        this.encounterImages.clear();
        this.encounterImages.addAll(encounterEntities);
        refillEncounterPlayers();
    }

    /**
     * Returns the list of entity images in this encounter.
     *
     * @return an ArrayList of EncounterEntityImage objects
     */
    public ArrayList<EncounterEntityImage> getEncounterEntitiesImages() {
        return this.encounterImages;
    }

    /**
     * Returns the list of players currently in this encounter.
     *
     * @return a List of ServerPlayer objects
     */
    public List<ServerPlayer> getEncounterPlayers() {
        return this.encounterPlayers;
    }

    /**
     * Sets whether this encounter is in progress.
     *
     * @param inProgress true if the encounter is active, false otherwise
     */
    public void setInProgress(boolean inProgress) {
        this.inProgress = inProgress;
    }

    /**
     * Returns the list of Game Master UUIDs for this encounter.
     *
     * @return a List of UUIDs
     */
    public List<UUID> getGmUuidList() {
        return this.gmUuidList;
    }

    /**
     * Returns the current state of the encounter.
     *
     * @return the current EncounterState
     */
    public EncounterState getCurrentState() {
        return this.currentState;
    }

    /**
     * Sets the encounter to wait for initiative rolls from the specified players.
     *
     * @param playerUuids the list of player UUIDs who need to roll initiative
     */
    public void waitForInitiative(List<UUID> playerUuids) {
        changeState(EncounterState.WAITING_FOR_INITIATIVE);
        this.pendingRolls.clear();
        this.pendingRolls.addAll(playerUuids);
    }

    /**
     * Sets the encounter to wait for saving throws from the specified players.
     *
     * @param playerUuids the list of player UUIDs who need to make saving throws
     */
    public void waitForSavingThrow(List<UUID> playerUuids) {
        changeState(EncounterState.WAITING_FOR_SAVING_THROW);
        this.pendingRolls.clear();
        this.pendingRolls.addAll(playerUuids);
    }

    /**
     * Sets the encounter to wait for ability checks from the specified players.
     *
     * @param playerUuids the list of player UUIDs who need to make ability checks
     */
    public void waitForAbilityCheck(List<UUID> playerUuids) {
        changeState(EncounterState.WAITING_FOR_ABILITY_CHECK);
        this.pendingRolls.clear();
        this.pendingRolls.addAll(playerUuids);
    }

    /**
     * Sets the encounter to wait for attack rolls from the specified players.
     *
     * @param playerUuids the list of player UUIDs who need to make attack rolls
     */
    public void waitForAttack(List<UUID> playerUuids) {
        changeState(EncounterState.WAITING_FOR_ATTACK);
        this.pendingRolls.clear();
        this.pendingRolls.addAll(playerUuids);
    }

    /**
     * Resets the encounter to normal state, clearing all pending rolls.
     */
    public void resetToNormal() {
        changeState(EncounterState.NORMAL);
        this.pendingRolls.clear();
    }

    /**
     * Marks a player's roll as completed.
     *
     * @param playerUuid the UUID of the player who completed their roll
     * @return true if all pending rolls are now complete, false otherwise
     */
    public boolean completeRoll(UUID playerUuid) {
        this.pendingRolls.remove(playerUuid);
        return this.pendingRolls.isEmpty();
    }

    /**
     * Returns whether the specified player has a pending roll.
     *
     * @param playerUuid the UUID of the player to check
     * @return true if the player has a pending roll, false otherwise
     */
    public boolean hasPendingRoll(UUID playerUuid) {
        return this.pendingRolls.contains(playerUuid);
    }

    /**
     * Returns whether all pending rolls have been completed.
     *
     * @return true if no rolls are pending, false otherwise
     */
    public boolean allRollsComplete() {
        return this.pendingRolls.isEmpty();
    }

    /**
     * Returns the list of players with pending rolls.
     *
     * @return a Set of UUIDs for players who still need to roll
     */
    public Set<UUID> getPendingRolls() {
        return new HashSet<>(this.pendingRolls);
    }

    /**
     * Adds an entity to the set of pending rolls.
     *
     * @param entityUuid the UUID of the entity that needs to complete a roll
     */
    public void addPendingRoll(UUID entityUuid) {
        this.pendingRolls.add(entityUuid);
    }

    /**
     * Starts the initiative roll phase for this encounter.
     * Sets the state to WAITING_FOR_INITIATIVE and adds all entity UUIDs to pending rolls.
     */
    public void startInitiativePhase() {
        changeState(EncounterState.WAITING_FOR_INITIATIVE);
        this.pendingRolls.clear();
        this.initiativeRolls.clear();
        for (EncounterEntityImage image : encounterImages) {
            this.pendingRolls.add(image.getEntityUuid());
        }
    }

    /**
     * Records an initiative roll for a specific entity.
     *
     * @param entityUuid the UUID of the entity
     * @param initiativeValue the initiative roll result
     */
    public void recordInitiativeRoll(UUID entityUuid, int initiativeValue) {
        this.initiativeRolls.put(entityUuid, initiativeValue);
        this.pendingRolls.remove(entityUuid);
        if (allInitiativeRollsComplete()) {
            changeState(EncounterState.WAITING_FOR_START);
        }
    }

    /**
     * Changes the current state of the encounter.
     *
     * @param state the new state to set
     */
    public void changeState(EncounterState state) {
        this.currentState = state;
        PacketsS2C.sendEncounterState(this.getRecipients(), this.getEncounterUUID(), this.getCurrentState());
    }

    /**
     * Returns whether all initiative rolls have been completed.
     *
     * @return true if all rolls are complete, false otherwise
     */
    public boolean allInitiativeRollsComplete() {
        return this.pendingRolls.isEmpty();
    }

    /**
     * Returns the map of initiative rolls.
     *
     * @return a Map of entity UUIDs to their initiative values
     */
    public Map<UUID, Integer> getInitiativeRolls() {
        return new HashMap<>(this.initiativeRolls);
    }

    /**
     * Sorts the encounter images by initiative in descending order (highest first).
     */
    public void sortByInitiative() {
        encounterImages.sort((a, b) -> {
            int initiativeA = initiativeRolls.getOrDefault(a.getEntityUuid(), 0);
            int initiativeB = initiativeRolls.getOrDefault(b.getEntityUuid(), 0);
            return Integer.compare(initiativeB, initiativeA);
        });
    }
}