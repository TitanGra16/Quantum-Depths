package service.impl;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Collectors;

import datamodel.Entity;
import datamodel.Map;
import datamodel.Monster;
import datamodel.Party;
import datamodel.Player;
import datamodel.Room;
import datamodel.ConsumableItem;
import datamodel.Spell;
import datamodel.Turn;
import datamodel.Weapon;
import datamodel.enums.TurnPhase;
import lombok.NonNull;
import service.AbstractEntityService;
import service.DeadEntityException;
import service.utils.InventoryManagementUtility;
import service.utils.PlayerEquipUtility;
import service.utils.PlayerProgressionUtility;
import view.inventory.InventoryView;
import view.player.PlayerAbilityView;
import view.turn.TurnView;
import view.utils.GameInputManager;
import view.utils.ConsoleColors;

/**
 * Service handling turn lifecycle and actions sequencing in combat.
 */
public class TurnService {

    /** Default constructor. */
    public TurnService() {
    }

    /**
     * Initializes the turn order for the game, setting up the entities based on
     * their initiative.
     *
     * @param turn        the current turn object
     * @param party       the party of players
     * @param currentRoom the room where the game is taking place
     */
    public static void initializeTurnOrder(@NonNull Turn turn, @NonNull Party party, @NonNull Room currentRoom) {
        Set<Entity> allEntities = new HashSet<>();

        for (Player p : party.getPlayers()) {
            if (!AbstractEntityService.isDead(p)) {
                try {
                    AbstractEntityService.calculateInitiative(p);
                    allEntities.add(p);
                } catch (DeadEntityException ex) {
                }
            }
        }

        for (Entity e : RoomService.getEntities(currentRoom)) {
            if (!AbstractEntityService.isDead(e) && !(e instanceof Player)) {
                allEntities.add(e);
            }
        }

        SortedSet<Entity> turnOrder = new TreeSet<>((e1, e2) -> {
            int cmp = Integer.compare(e2.getInitiative(), e1.getInitiative());
            return cmp == 0 ? e1.getName().compareTo(e2.getName()) : cmp;
        });

        turnOrder.addAll(allEntities);
        turn.setTurnOrder(turnOrder);
        turn.setCurrentTurnIndex(0);
        turn.setCurrentPhase(TurnPhase.MOVEMENT);
        turn.setActiveEntity(turnOrder.isEmpty() ? null : turnOrder.first());
    }

    /**
     * Gets the current active entity for the turn.
     *
     * @param turn the current turn object
     * @return the active entity for the turn
     */
    public Entity getCurrentTurn(@NonNull Turn turn) {
        return turn.getActiveEntity();
    }

    /**
     * Advances to the next turn in the turn order.
     *
     * @param turn the current turn object
     */
    public static void goNextTurn(@NonNull Turn turn) {
        SortedSet<Entity> order = turn.getTurnOrder();
        if (order.isEmpty()) {
            turn.setActiveEntity(null);
            return;
        }

        int idx = (turn.getCurrentTurnIndex() + 1) % order.size();
        turn.setCurrentTurnIndex(idx);
        Entity next = order.stream().skip(idx).findFirst().orElse(null);
        turn.setActiveEntity(next);
        turn.setCurrentPhase(TurnPhase.MOVEMENT);
    }

    /**
     * Advances the current turn phase to the next one.
     *
     * @param turn the current turn
     */
    public static void advancePhase(@NonNull Turn turn) {
        TurnPhase[] phases = TurnPhase.values();
        int idx = turn.getCurrentPhase().ordinal();
        int nextIdx = (idx + 1) % phases.length;
        turn.setCurrentPhase(phases[nextIdx]);
    }

    /**
     * Manages the turns for the game, including player and monster actions.
     *
     * @param turn        the current turn object
     * @param party       the party of players
     * @param map         the current game map
     * @param currentRoom the room where the game is taking place
     */
    public void manageTurns(@NonNull Turn turn, @NonNull Party party, @NonNull Map map, @NonNull Room currentRoom) {
        boolean gameActive = true;
        int maxTurns = 1000;
        int turnCount = 0;

        while (gameActive && turnCount < maxTurns) {
            turnCount++;
            cleanupDeadEntities(turn);

            Entity active = getCurrentTurn(turn);
            if (active == null || turn.getTurnOrder().isEmpty()) {
                TurnView.showNoActiveEntity();
                break;
            }

            if (AbstractEntityService.isDead(active)) {
                goNextTurn(turn);

                // WARNING: why continue?
                continue;
            }

            boolean inCombat = RoomService.getAliveEntities(currentRoom).stream()
                               .anyMatch(entity -> entity instanceof Monster);

            if (active instanceof Monster monster) {
                TurnView.showMonsterTurnHeader(monster.getName());
                executeFullMonsterTurn(turn, monster, party, map, currentRoom);
                TurnView.pauseShort();
            } else if (active instanceof Player player) {
                TurnView.showPlayerTurnHeader(player.getName());
                TurnView.showCombatHUD(player);
                handleFullPlayerTurn(turn, player, party, map, currentRoom, inCombat);
                TurnView.pauseShort();
            }

            if (checkBattleEnd(turn, party, currentRoom)) {
                gameActive = false;
            }
        }

        if (turnCount >= maxTurns) {
            TurnView.showTurnLimitReached();
        }
    }

    /**
     * Executes the full turn for a monster, including movement, action, and end
     * turn phases.
     *
     * @param turn        the current turn object
     * @param monster     the monster whose turn is being executed
     * @param party       the party of players
     * @param map         the current game map
     * @param currentRoom the room where the monster is located
     */
    private void executeFullMonsterTurn(@NonNull Turn turn, @NonNull Monster monster, @NonNull Party party,
                                        @NonNull Map map, @NonNull Room currentRoom) {

        turn.setCurrentPhase(TurnPhase.MOVEMENT);
        turn.setCurrentPhase(TurnPhase.EXPLORATION);
        turn.setCurrentPhase(TurnPhase.ACTION);
        handleMonsterAction(monster, party);
        turn.setCurrentPhase(TurnPhase.END_TURN);
        TurnView.showMonsterEndTurn(monster.getName());
        TurnView.pauseShort();
        goNextTurn(turn);
    }

    /**
     * Handles the full turn for a player, including combat and exploration actions.
     *
     * @param turn        the current turn object
     * @param player      the player whose turn is being handled
     * @param party       the party the player belongs to
     * @param map         the current game map
     * @param currentRoom the room the player is currently in
     * @param inCombat    true if the player is in combat, false if exploring
     */
    private void handleFullPlayerTurn(Turn turn, Player player, Party party, Map map, Room currentRoom,
                                      boolean inCombat) {
        boolean turnActive = true;
        if (!inCombat) {
            // Provide outside-combat inventory management before ending turn
            InventoryManagementUtility.manageInteractive(player);
            goNextTurn(turn);
            return;
        }
        while (turnActive) {
            int choice = TurnView.showCombatTurnMenu(player);
            switch (choice) {
            case 1 -> {
                    executeAttack(player, currentRoom);
                    turnActive = false;
                }
            case 2 -> {
                    executeSpell(player, currentRoom);
                    turnActive = false;
                }
            case 3 -> handleInventoryItemUsage(player, party, currentRoom);
            case 4 -> {
                    executeSpecialAbility(player);
                    turnActive = false;
                }
            case 5 -> {
                    executeUltimateAbility(player);
                    turnActive = false;
                }
            case 6 -> {
                    TurnView.showFleeAttempt(player.getName());
                    if (PlayerServiceImpl.attemptFlee(player, currentRoom)) {
                        TurnView.showFleeResult(player.getName(), true);
                    } else {
                        TurnView.showFleeResult(player.getName(), false);
                    }
                    turnActive = false;
                }
                default -> TurnView.showErrorMessage("Invalid choice!");
            }
            if (AbstractEntityService.isDead(player)) {
                TurnView.showEntityDeath(player.getName());
                turnActive = false;
            }
        }
        // Tick down ability cooldowns at end of player's turn
        PlayerProgressionUtility.tickAbilityCooldowns(player);
        goNextTurn(turn);
        TurnView.showInfoMessage(player.getName() + " ends their turn.");
        // Show quick ability readiness hint
        boolean specReady = PlayerProgressionUtility.canUseSpecialAbility(player);
        boolean ultReady = PlayerProgressionUtility.canUseUltimateAbility(player);
        String spec = (specReady ? ConsoleColors.GREEN + "READY" : ConsoleColors.GREY + "on CD") + ConsoleColors.RESET;
        String ult = (ultReady ? ConsoleColors.GREEN + "READY" : ConsoleColors.GREY + "on CD") + ConsoleColors.RESET;
        TurnView.showInfoMessage("Abilities -> Special: " + spec + ", Ultimate: " + ult);
        TurnView.pauseShort();
    }

    /**
     * Handles the monster's action during its turn.
     *
     * @param monster the monster taking action
     * @param party   the party of players
     */
    private void handleMonsterAction(@NonNull Monster monster, @NonNull Party party) {
        List<Player> targets = party.getPlayers().stream()
                               .filter(p -> !AbstractEntityService.isDead(p))
                               .collect(Collectors.toList());
        if (!targets.isEmpty()) {
            Player target = targets.get((int) (Math.random() * targets.size()));
            try {
                MonsterServiceImpl.getInstance().attack(target, monster);
                TurnView.showMonsterAttackResult(monster.getName(), target.getName(), target.getHealth());
            } catch (Exception ex) {
                TurnView.showMonsterAttackFailed(monster.getName(), ex.getMessage());
            }
        } else {
            TurnView.showInfoMessage("No valid targets to attack");
        }
    }

    /**
     * Executes an attack action for the player against a target monster.
     *
     * @param player      the player executing the attack
     * @param currentRoom the room where the attack is taking place
     */
    private void executeAttack(@NonNull Player player, @NonNull Room currentRoom) {
        List<Monster> targets = RoomService.getAliveEntities(currentRoom).stream()
                                .filter(e -> e instanceof Monster)
                                .map(e -> (Monster) e)
                                .collect(Collectors.toList());
        if (targets.isEmpty()) {
            TurnView.showNoMonstersToAttack();
            return;
        }
        TurnView.showSelectTargetHeader();
        TurnView.showTargetList(targets); // delegated list rendering
        int targetIdx = GameInputManager.readInt("Select target (1-" + targets.size() + ", 0=Cancel): ", 0,
                        targets.size());
        if (targetIdx > 0 && targetIdx <= targets.size()) {
            try {
                Monster target = targets.get(targetIdx - 1);
                int oldHp = target.getHealth();
                PlayerServiceImpl.getInstance().attack(target, player);
                int damage = oldHp - target.getHealth();
                TurnView.showPlayerAttackResult(player.getName(), target.getName(), damage, target.getHealth());
                if (target.getHealth() <= 0) {
                    QuestService.onMonsterDefeated(target);
                }
            } catch (Exception ex) {
                TurnView.showErrorMessage("Attack failed: " + ex.getMessage());
            }
        } else {
            TurnView.showAttackCancelled();
        }
    }

    /**
     * Executes a spell action for the player against a target monster.
     *
     * @param player      the player executing the spell
     * @param currentRoom the room where the spell is being cast
     */
    private void executeSpell(@NonNull Player player, @NonNull Room currentRoom) {
        Spell spell = TurnView.selectSpell(player);
        if (spell == null || player.getMana() < spell.getManaRequired()) {
            TurnView.showErrorMessage("Cannot cast spell.");
            return;
        }

        List<Monster> targets = RoomService.getAliveEntities(currentRoom).stream()
                                .filter(e -> e instanceof Monster)
                                .map(e -> (Monster) e)
                                .collect(Collectors.toList());

        if (targets.isEmpty()) {
            TurnView.showErrorMessage("No targets.");
            return;
        }

        int targetIdx = TurnView.selectTargetMonster(targets);
        if (targetIdx >= 0 && targetIdx < targets.size()) {
            try {
                if (spell.getSpellEffect() == null) {
                    TurnView.showErrorMessage("Spell has no effect defined (null).");
                    return;
                }
                boolean success = spell.getSpellEffect().cast(player, targets.get(targetIdx));
                if (success) {
                    player.setMana(player.getMana() - spell.getManaRequired());
                    TurnView.showSuccessMessage("Spell cast successfully!");
                    Monster t = targets.get(targetIdx);
                    if (t.getHealth() <= 0) {
                        QuestService.onMonsterDefeated(t);
                    }
                }
            } catch (Exception ex) {
                TurnView.showErrorMessage("Spell failed: " + ex.getMessage());
            }
        }
    }

    /**
     * Executes the special ability action for a player.
     * Shows the ability selection menu and handles the ability usage.
     *
     * @param player the player using the special ability
     */
    private void executeSpecialAbility(@NonNull Player player) {
        if (!PlayerProgressionUtility.canUseSpecialAbility(player)) {
            TurnView.showErrorMessage("Special ability is on cooldown!");
            return;
        }

        // Show ability details and confirm usage
        PlayerAbilityView.displaySpecialAbility(player);
        String abilityName = PlayerAbilityView.getSpecialAbilityName(player.getPlayerClass());
        boolean confirmed = PlayerAbilityView.confirmAbilityUsage(abilityName);

        if (confirmed) {
            try {
                PlayerServiceImpl.useSpecialAbility(player);
                TurnView.showSuccessMessage("Special ability used successfully!");
            } catch (Exception ex) {
                TurnView.showErrorMessage("Special ability failed: " + ex.getMessage());
            }
        }
    }

    /**
     * Executes the ultimate ability action for a player.
     * Shows the ability selection menu and handles the ability usage.
     *
     * @param player the player using the ultimate ability
     */
    private void executeUltimateAbility(@NonNull Player player) {
        if (player.getPlayerClass().getLevel() < 10) {
            TurnView.showErrorMessage("Ultimate ability unlocked at level 10!");
            return;
        }

        if (!PlayerProgressionUtility.canUseUltimateAbility(player)) {
            TurnView.showErrorMessage("Ultimate ability is on cooldown!");
            return;
        }

        // Show ability details and confirm usage
        PlayerAbilityView.displayUltimateAbility(player);
        String abilityName = PlayerAbilityView.getUltimateAbilityName(player.getPlayerClass());
        boolean confirmed = PlayerAbilityView.confirmAbilityUsage(abilityName);

        if (confirmed) {
            try {
                PlayerServiceImpl.useUltimateAbility(player);
                TurnView.showSuccessMessage("Ultimate ability used successfully!");
            } catch (Exception ex) {
                TurnView.showErrorMessage("Ultimate ability failed: " + ex.getMessage());
            }
        }
    }

    /**
     * Cleans up dead entities from the turn order and updates the active entity.
     *
     * @param turn the current turn object
     */
    private void cleanupDeadEntities(@NonNull Turn turn) {
        SortedSet<Entity> living = turn.getTurnOrder().stream()
                                   .filter(e -> !AbstractEntityService.isDead(e))
        .collect(Collectors.toCollection(() -> new TreeSet<>((e1, e2) -> {
            int cmp = Integer.compare(e2.getInitiative(), e1.getInitiative());
            return cmp == 0 ? e1.getName().compareTo(e2.getName()) : cmp;
        })));

        if (living.size() != turn.getTurnOrder().size()) {
            turn.setTurnOrder(living);
            if (turn.getCurrentTurnIndex() >= living.size()) {
                turn.setCurrentTurnIndex(0);
            }
            turn.setActiveEntity(living.isEmpty() ? null
                                 : living.stream().skip(turn.getCurrentTurnIndex()).findFirst().orElse(null));
        }
    }

    /**
     * Checks if the battle has ended based on the current phase and the state of
     * players and monsters.
     *
     * @param turn        the current turn object
     * @param party       the party of players
     * @param currentRoom the room where the battle is taking place
     * @return true if the battle has ended, false otherwise
     */
    private boolean checkBattleEnd(@NonNull Turn turn, @NonNull Party party, @NonNull Room currentRoom) {
        if (turn.getCurrentPhase() == TurnPhase.MOVEMENT) {
            boolean playersAlive = party.getPlayers().stream().anyMatch(p -> p.getHealth() > 0);
            boolean monstersAlive = RoomService.getAliveEntities(currentRoom).stream()
                                    .anyMatch(e -> e instanceof Monster);

            if (!playersAlive) {
                TurnView.showGameOverMessage("All players dead. GAME OVER.");
                return true;
            } else if (!monstersAlive) {
                return true;
            }
        }
        return false;
    }

    /**
     * Handles item usage during combat using existing services.
     *
     * @param player      the player using the item
     * @param party       the party of players
     * @param currentRoom the current room
     */
    private void handleInventoryItemUsage(Player player, Party party, Room currentRoom) {
        try {
            InventoryView.showUseItemHeader();
            if (player.getInventory().getItems().isEmpty()) {
                InventoryView.showEmptyInventoryMessage();
                return;
            }
            var items = player.getInventory().getItems();
            InventoryView.showCombatItemList(player);
            int choice = GameInputManager.readInt("-> Select item number (1-" + items.size() + ", 0=Cancel): ", 0,
                                                  items.size());
            if (choice == 0) {
                InventoryView.showItemUsageCancelled();
                return;
            }
            var item = items.get(choice - 1);
            boolean success = false;
            if (item instanceof Weapon weapon) {
                success = PlayerEquipUtility.equipWeapon(weapon, player);
                InventoryView.showItemEquipResult(weapon.getName(), success);
                if (success)
                    TurnView.showActionAnimation("EQUIP", 2, 120);
            } else {
                int beforeUses = (item instanceof ConsumableItem c && c.getRemainingUses() != null)
                                 ? c.getRemainingUses()
                                 : -1;
                success = PlayerServiceImpl.useItem(item, player);
                int afterUses = (item instanceof ConsumableItem c && c.getRemainingUses() != null)
                                ? c.getRemainingUses()
                                : -1;
                InventoryView.showConsumableUseResult(item.getName(), success);
                if (success) {
                    TurnView.showActionAnimation("USE", 3, 100);
                    if (afterUses >= 0 && afterUses > 0 && afterUses != beforeUses) {
                        InventoryView.showRemainingUses(afterUses);
                    } else if (afterUses <= 0) {
                        InventoryView.showItemDepleted();
                    }
                }
            }
        } catch (IndexOutOfBoundsException e) {
            InventoryView.showInvalidItemSelection();
        } catch (Exception e) {
            TurnView.showErrorMessage("Error using item: " + e.getMessage());
        }
    }

}
