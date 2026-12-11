package service.impl;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.Chest;
import datamodel.Entrance;
import datamodel.GameState;
import datamodel.Item;
import datamodel.Map;
import datamodel.Monster;
import datamodel.Merchant;
import datamodel.Party;
import datamodel.Player;
import datamodel.Room;
import datamodel.Spell;
import datamodel.Turn;
import datamodel.Weapon;
import datamodel.enums.Direction;
import datamodel.enums.OpenCondition;
import datamodel.enums.GameStatus;
import service.AbstractEntityService;
import service.DeadEntityException;
import service.utils.InventoryManagementUtility;
import view.combat.CombatView;
import view.exploration.ExplorationView;
import view.exploration.MovementView;
import view.game.GameView;
import view.game.MenuView;
import view.inventory.InventoryView;
import view.player.PartyView;
import view.turn.TurnView;
import view.utils.ConsoleColors;
import view.utils.GameInputManager;
import view.ConsoleView;

/**
 * Central game flow coordinator containing the main game loop and loot helpers.
 * Orchestrates exploration, combat, and inventory phases via view/services.
 */
public class GameManager {
    private static final Logger LOGGER = LogManager.getLogger(GameManager.class);

    private GameManager() {
    }

    /**
     * Starts the main game loop and keeps running until the session ends.
     */
    public static void runGameLoop() {
        LOGGER.info("Starting game loop...");

        try {
            GameState currentGameState = GameService.getCurrentGameState();
            if (currentGameState == null) {
                LOGGER.error("No game state available.");
                return;
            }

            Party party = GameStateService.getParty(currentGameState);
            Map gameMap = GameStateService.getCurrentMap(currentGameState);

            if (party == null || gameMap == null) {
                LOGGER.error("Invalid game state: missing party or map.");
                return;
            }

            showGameStart(party, gameMap);

            boolean gameActive = true;
            boolean freePlayMode = false; // after victory, allow continuing without re-triggering victory
            final int maxRooms = gameMap.getXSize() * gameMap.getYSize();

            while (gameActive && currentGameState.isGameRunning()) {
                if (PartyService.isDefeated(party)) {
                    EndAction overAction = showGameOver();
                    if (overAction == EndAction.EXIT) {
                        System.exit(0);
                    }
                    break; // return to main menu
                }

                int roomsExplored = countClearedRooms(gameMap);
                gameActive = handleExplorationTurn(party, gameMap, roomsExplored, maxRooms);

                if (roomsExplored >= maxRooms && !freePlayMode) {
                    EndAction victoryAction = showVictory(party, gameMap);
                    if (victoryAction == EndAction.CONTINUE) {
                        freePlayMode = true; // keep playing without further victory prompts
                        gameActive = true;
                    } else if (victoryAction == EndAction.MENU) {
                        gameActive = false; // return to main menu
                    } else { // EXIT
                        System.exit(0);
                    }
                }

                if (!GameService.updateGameState()) {
                    LOGGER.info("Game ended - win/lose condition met.");
                    var state = GameService.getCurrentGameState();
                    if (state != null && state.getGameStatus() != null) {
                        if (state.getGameStatus() == GameStatus.VICTORY && !freePlayMode) {
                            EndAction victoryAction = showVictory(party, gameMap);
                            if (victoryAction == EndAction.CONTINUE) {
                                freePlayMode = true;
                            } else if (victoryAction == EndAction.EXIT) {
                                System.exit(0);
                            }
                        } else if (state.getGameStatus() == GameStatus.GAME_OVER) {
                            EndAction overAction = showGameOver();
                            if (overAction == EndAction.EXIT) {
                                System.exit(0);
                            }
                        }
                    }
                    break;
                }
            }

            LOGGER.info("Game loop completed.");

        } catch (Exception e) {
            LOGGER.error("Error in game loop: {}", e.getMessage(), e);
            System.err.println("An error occurred during the game: " + e.getMessage());
        }
    }

    private static void showGameStart(Party party, Map gameMap) {
        ExplorationView.showGameStartBanner(gameMap.getXSize() * gameMap.getYSize());
        PartyView.displayQuickPartyStatus(party);
        // Show main quest at start if present
        var state = GameService.getCurrentGameState();
        var quest = state != null ? state.getMissionObjective() : gameMap.getQuest();
        if (quest != null && quest.getObjective() != null) {
            System.out.println(ConsoleColors.CYAN_BOLD + "\n=== MAIN QUEST ===" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.CYAN + quest.getName() + ": " + quest.getObjective().getDescription()
                               + ConsoleColors.RESET);
        }
        ExplorationView.promptBeginExploration();
    }

    private static boolean handleExplorationTurn(Party party, Map gameMap, int roomsExplored, int maxRooms) {
        // Clean screen for better readability each turn
        try {
            GameView.clearPrint();
        } catch (Exception ignored) {
        }
        ExplorationView.showExplorationHeader(roomsExplored, maxRooms);
        // Delegate all options to the per-player turn flow to avoid duplicate menus
        return handlePlayerTurns(party, gameMap);
    }

    private static boolean handlePlayerTurns(Party party, Map gameMap) {
        var alivePlayers = PartyService.getAlivePlayersList(party);

        if (alivePlayers.isEmpty()) {
            System.out.println(ConsoleColors.RED + "No alive players to take turns!" + ConsoleColors.RESET);
            return true;
        }

        for (int i = 0; i < alivePlayers.size(); i++) {
            var player = alivePlayers.get(i);

            // Determine the specific room for this player by position
            Room currentRoom = getCurrentRoom(gameMap, party);
            Room playerRoom = null;
            if (player.getPosition() != null) {
                var pos = player.getPosition();
                if (pos.x >= 0 && pos.x < gameMap.getXSize() && pos.y >= 0 && pos.y < gameMap.getYSize()) {
                    playerRoom = gameMap.getWorldGrid()[pos.x][pos.y];
                }
            }
            if (playerRoom == null)
                playerRoom = currentRoom;

            if (playerRoom != null) {
                autoCreateMissingDoors(gameMap, playerRoom, player.getPosition());
            }

            // If monsters are already present, combat takes priority
            if (playerRoom != null) {
                boolean hasMonstersNow = RoomService.getAliveEntities(playerRoom).stream()
                                         .anyMatch(e -> e instanceof Monster);
                if (hasMonstersNow) {
                    ExplorationView.showMonstersDetected();
                    handleCombatEncounter(party, gameMap, playerRoom);
                    // After combat, proceed to next player
                    continue;
                }
            }

            // Check if a merchant is present in the player's current room
            boolean hasMerchant = false;
            if (playerRoom != null && playerRoom.getEntities() != null) {
                hasMerchant = playerRoom.getEntities().stream()
                              .anyMatch(e -> e instanceof Merchant);
            }

            // Show the exploration menu for this player's turn (with contextual merchant
            // option)
            MenuView.setTurnOwner(player.getName());
            int choice = MenuView.showExplorationMenu(hasMerchant);
            switch (choice) {
            case 1 -> {
                    MovementView.handleMovement(gameMap, playerRoom, player);
                    Room movedRoom = getRoomFromPosition(gameMap, player.getPosition());
                    boolean monstersAfterMove = movedRoom != null
                    && RoomService.getAliveEntities(movedRoom).stream().anyMatch(e -> e instanceof Monster);
                    if (monstersAfterMove) {
                        ExplorationView.showMonstersDetected();
                        handleCombatEncounter(party, gameMap, movedRoom);
                    } else {
                        // Pause so the player can read the room contents after moving
                        ConsoleView.pressEnterToContinue();
                    }
                }
            case 2 -> {
                    Room room = playerRoom;
                    boolean hasMonsters = RoomService.getAliveEntities(room).stream()
                    .anyMatch(e -> e instanceof Monster);
                    if (hasMonsters) {
                        ExplorationView.showMonstersDetected();
                        handleCombatEncounter(party, gameMap, room);
                    } else {
                        handleRoomExploration(party, gameMap);
                        ConsoleView.pressEnterToContinue();
                    }
                }
            case 3 -> {
                    handleInventoryManagement(party);
                    ConsoleView.pressEnterToContinue();
                }
            case 4 -> {
                    PartyView.displayPartyOverview(party);
                    ConsoleView.pressEnterToContinue();
                }
            case 5 -> {
                    PartyView.displayPartyStatistics(party);
                    ConsoleView.pressEnterToContinue();
                }
            case 6 -> {
                    handlePartyRest(party);
                    ConsoleView.pressEnterToContinue();
                }
            case 7 -> {
                    System.out.println(ConsoleColors.CYAN_BOLD + "\n=== SAVE GAME ===" + ConsoleColors.RESET);
                    TurnView.showActionAnimation("PREPARING", 3, 120);
                    System.out.println(ConsoleColors.WHITE + "Enter save name (or press Enter for auto-generated name):"
                                       + ConsoleColors.RESET);
                    String saveName = GameInputManager.readLine().trim();
                    if (saveName.isEmpty()) {
                        saveName = "save_"
                        + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
                    }
                    try {
                        TurnView.showActionAnimation("SAVING", 3, 150);
                        boolean success = GameService.saveGame(saveName);
                        if (success)
                            System.out.println(ConsoleColors.GREEN + "Game saved as '" + saveName + "' successfully!"
                                               + ConsoleColors.RESET);
                        else
                            System.out.println(ConsoleColors.RED + "Failed to save game." + ConsoleColors.RESET);
                    } catch (Exception e) {
                        LOGGER.error("Save error: {}", e.getMessage());
                        System.out.println(
                            ConsoleColors.RED + "Save failed. Game continues normally." + ConsoleColors.RESET);
                    }
                    ConsoleView.pressEnterToContinue();
                }
            case 8 -> {
                    System.out.println(ConsoleColors.YELLOW + "Returning to main menu..." + ConsoleColors.RESET);
                    return false;
                }
            case 9 -> {
                    // Interact with merchant if present
                    if (!hasMerchant) {
                        System.out.println(ConsoleColors.THEME_WARNING + "No merchant here." + ConsoleColors.RESET);
                        break;
                    }
                    var merchantOpt = playerRoom.getEntities().stream()
                    .filter(e -> e instanceof Merchant)
                    .map(e -> (Merchant) e)
                    .findFirst();
                    if (merchantOpt.isPresent()) {
                        var merchant = merchantOpt.get();
                        // Simple interaction hub: dialogue and trading
                        System.out.println(ConsoleColors.THEME_INFO + "\nYou approach " + merchant.getName() + "."
                                           + ConsoleColors.RESET);
                        boolean stay = true;
                        while (stay) {
                            System.out
                            .println(ConsoleColors.THEME_SUBTITLE + "\n=== MERCHANT ===" + ConsoleColors.RESET);
                            System.out.println(ConsoleColors.THEME_TEXT + " 1. Talk" + ConsoleColors.RESET);
                            System.out.println(ConsoleColors.THEME_TEXT + " 2. Trade" + ConsoleColors.RESET);
                            System.out.println(ConsoleColors.THEME_TEXT + " 3. Leave" + ConsoleColors.RESET);
                            int mChoice = GameInputManager.readInt("-> Choose: ", 1, 3);
                            switch (mChoice) {
                            case 1 -> {
                                    view.dialogue.DialogueView.showDialogueMenu(player, merchant);
                                }
                            case 2 -> {
                                    view.inventory.TradingView.showTradingMenu(player, merchant);
                                }
                            case 3 -> {
                                    stay = false;
                                }
                            }
                        }
                    } else {
                        System.out
                        .println(ConsoleColors.THEME_WARNING + "Merchant not available." + ConsoleColors.RESET);
                    }
                    ConsoleView.pressEnterToContinue();
                }
            }
        }

        return true;
    }

    // Removed per-player peaceful exploration helpers; using party-level room
    // exploration instead.

    private static void handleRoomExploration(Party party, Map gameMap) {
        Room currentRoom = getCurrentRoom(gameMap, party);
        if (currentRoom == null) {
            LOGGER.error("Could not determine current room.");
            return;
        }

        var firstPlayer = party.getPlayers().iterator().next();
        var pos = firstPlayer.getPosition();
        ExplorationView.showExploringCurrentArea(pos.x, pos.y);

        boolean hasMonsters = RoomService.getAliveEntities(currentRoom).stream()
                              .anyMatch(entity -> entity instanceof Monster);

        if (hasMonsters) {
            handleCombatEncounter(party, gameMap, currentRoom);
            return;
        }

        handlePeacefulRoom(currentRoom);
        ExplorationView.handleRoomSearch(currentRoom, party);
    }

    private static void handleCombatEncounter(Party party, Map gameMap, Room currentRoom) {
        // Delegate display to CombatView
        CombatView.showCombatEncounterWarning();

        var monsters = RoomService.getAliveEntities(currentRoom).stream()
                       .filter(entity -> entity instanceof Monster)
                       .map(entity -> (Monster) entity)
                       .collect(Collectors.toList());

        var alivePlayers = PartyService.getAlivePlayersList(party);

        // Unified preview now handled by TurnView
        TurnView.showEnhancedCombatPreview(alivePlayers, monsters);
        TurnView.pauseShort();

        CombatView.showCombatPreparation();
        GameInputManager.readLine();

        CombatView.showCombatInitialization();
        TurnView.pauseShort();
        TurnService turnService = new TurnService();
        Turn turn = new Turn();

        // Capture initial experience per player to compute XP gains at the end
        HashMap<String, Integer> initialXp = new HashMap<>();
        party.getPlayers().forEach(p -> initialXp.put(p.getName(), p.getExperience() == null ? 0 : p.getExperience()));

        TurnService.initializeTurnOrder(turn, party, currentRoom);

        // Unified turn order display
        TurnView.showEnhancedTurnOrder(turn);
        TurnView.pauseShort();

        CombatView.showCombatBegins();
        TurnView.pauseShort();

        turnService.manageTurns(turn, party, gameMap, currentRoom);

        // Compute XP gains per player (order shown will follow party list)
        HashMap<String, Integer> xpGains = new HashMap<>();
        party.getPlayers().forEach(p -> {
            int after = p.getExperience() == null ? 0 : p.getExperience();
            int before = initialXp.getOrDefault(p.getName(), 0);
            xpGains.put(p.getName(), Math.max(0, after - before));
        });

        handlePostCombat(party, currentRoom, xpGains);
    }

    private static void handlePostCombat(Party party, Room currentRoom, HashMap<String, Integer> xpGains) {
        boolean stillHasMonsters = RoomService.getAliveEntities(currentRoom).stream()
                                   .anyMatch(entity -> entity instanceof Monster && entity.getHealth() != null && entity.getHealth() > 0);

        if (!stillHasMonsters) {
            CombatView.showCombatVictory();
            currentRoom.setCleared(true);
            // quest: exploring a room contributes
            QuestService.onRoomExplored(currentRoom);

            var defeatedEnemies = RoomService.getEntities(currentRoom).stream()
                                  .filter(entity -> entity instanceof Monster && entity.getHealth() != null
                                          && entity.getHealth() <= 0)
                                  .collect(Collectors.toList());

            boolean lootAvailable = !defeatedEnemies.isEmpty();

            // Show concise victory summary: XP gains and loot availability
            CombatView.showVictorySummary(party, xpGains, lootAvailable);

            if (lootAvailable) {
                InventoryView.showDefeatedEnemiesLootBanner();
                distributeLootRoundRobin(party, currentRoom);
            }

            CombatView.showPostCombatStatus();
            PartyView.displayQuickPartyStatus(party);
            ConsoleView.pressEnterToContinue();
            // quest: find-item progress may be satisfied by new loot
            QuestService.checkFindItemProgressAcrossParty(party);

        } else {
            CombatView.showCombatContinues();
        }
    }

    /**
     * Distributes loot among players in round-robin order for the given room.
     *
     * @param party       active party
     * @param currentRoom the room being looted
     */
    public static void distributeLootRoundRobin(Party party, Room currentRoom) {
        var alivePlayers = PartyService.getAlivePlayersList(party);
        if (alivePlayers.isEmpty()) {
            System.out.println(ConsoleColors.RED + "No alive players available for looting!" + ConsoleColors.RESET);
            return;
        }
        var deadMonsters = RoomService.getEntities(currentRoom).stream()
                           .filter(e -> e instanceof Monster m && m.getHealth() <= 0)
                           .map(e -> (Monster) e).toList();
        if (deadMonsters.isEmpty()) {
            InventoryView.showNoDefeatedEnemies();
            return;
        }
        HashMap<String, List<String>> lootSummary = new HashMap<>();
        HashMap<String, Integer> coinsSummary = new HashMap<>();
        int totalCoins = 0;
        for (int i = 0; i < deadMonsters.size(); i++) {
            var monster = deadMonsters.get(i);
            var receiver = alivePlayers.get(i % alivePlayers.size());
            int beforeCoins = receiver.getInventory().getCoins();
            try {
                AbstractEntityService.lootAllFrom(monster, receiver);
            } catch (DeadEntityException ignored) {
                continue;
            }
            int gained = receiver.getInventory().getCoins() - beforeCoins;
            totalCoins += gained;
            coinsSummary.put(receiver.getName(), coinsSummary.getOrDefault(receiver.getName(), 0) + gained);
            lootSummary.computeIfAbsent(receiver.getName(), k -> new ArrayList<>());
            InventoryView.showSuccessfulLoot(receiver.getName(), monster.getName(), gained);
        }
        InventoryView.showEnhancedLootSummary(totalCoins, lootSummary, coinsSummary);
    }

    private static void handlePeacefulRoom(Room currentRoom) {
        ExplorationView.showAreaPeaceful();
        if (!currentRoom.isCleared()) {
            currentRoom.setCleared(true);
            ExplorationView.showAreaCleared();
            // quest: exploring a room contributes
            QuestService.onRoomExplored(currentRoom);
        }
    }

    private static void handlePartyRest(Party party) {
        TurnView.showActionAnimation("RESTING", 3, 200);
        PartyService.restParty(party);
        ExplorationView.showPartyRest();
        PartyView.displayQuickPartyStatus(party);
    }

    private static void handleInventoryManagement(Party party) {
        var alivePlayers = PartyService.getAlivePlayersList(party);

        if (alivePlayers.isEmpty()) {
            System.out.println(ConsoleColors.RED + "No alive players to manage inventory!" + ConsoleColors.RESET);
            return;
        }

        int totalItems = alivePlayers.stream().mapToInt(p -> p.getInventory().getItems().size()).sum();
        int totalCoins = alivePlayers.stream().mapToInt(p -> p.getInventory().getCoins()).sum();
        int maxInventorySize = 20;
        int totalCapacity = alivePlayers.size() * maxInventorySize;
        double inventoryUsage = (double) totalItems / totalCapacity * 100;

        // Delegate display to InventoryView
        InventoryView.showPartyInventoryOverview(alivePlayers, totalItems, totalCoins, totalCapacity, inventoryUsage);
        InventoryView.showIndividualInventories(alivePlayers, maxInventorySize);

        if (inventoryUsage > 80) {
            InventoryView.showInventoryWarning();
        }

        InventoryView.showInventoryManagementHeader();

        if (alivePlayers.size() == 1) {
            var player = alivePlayers.get(0);
            InventoryView.showOpeningSingleInventory(player.getName());
            manageSinglePlayerInventory(player);
        } else {
            InventoryView.showChooseInventoryAction();

            for (int i = 0; i < alivePlayers.size(); i++) {
                var player = alivePlayers.get(i);
                System.out.println(ConsoleColors.WHITE + (i + 1) + ". Manage " + player.getName() +
                                   "'s inventory (Items: " + player.getInventory().getItems().size() +
                                   ", Coins: " + player.getInventory().getCoins() + ")" + ConsoleColors.RESET);
            }

            System.out.println(ConsoleColors.CYAN + (alivePlayers.size() + 1) + ". Party Inventory Overview (detailed)"
                               + ConsoleColors.RESET);
            System.out.println(
                ConsoleColors.WHITE + (alivePlayers.size() + 2) + ". Return to exploration" + ConsoleColors.RESET);

            int maxChoice = alivePlayers.size() + 2;
            int choice = GameInputManager.readInt("-> Choose action (1-" + maxChoice + "): ", 1, maxChoice);

            if (choice <= alivePlayers.size()) {
                var selectedPlayer = alivePlayers.get(choice - 1);
                InventoryView.showManagingInventory(selectedPlayer.getName());
                manageSinglePlayerInventory(selectedPlayer);
            } else if (choice == alivePlayers.size() + 1) {
                showDetailedPartyInventory(alivePlayers);
            }
        }
    }

    private static void showDetailedPartyInventory(List<Player> alivePlayers) {
        InventoryView.showDetailedPartyInventoryHeader();

        for (var player : alivePlayers) {
            InventoryView.showDetailedInventoryPlayerHeader(player.getName(), player.getInventory().getCoins());

            var items = player.getInventory().getItems();
            if (items.isEmpty()) {
                System.out.println(ConsoleColors.WHITE + "No items" + ConsoleColors.RESET);
            } else {
                InventoryView.showDetailedItemsList(items);
            }
        }
    }

    private static int countClearedRooms(Map gameMap) {
        int count = 0;
        for (int x = 0; x < gameMap.getXSize(); x++) {
            for (int y = 0; y < gameMap.getYSize(); y++) {
                Room room = gameMap.getWorldGrid()[x][y];
                if (room != null && room.isCleared()) {
                    count++;
                }
            }
        }
        return count;
    }

    private static Room getCurrentRoom(Map gameMap, Party party) {
        if (party.getPlayers().isEmpty()) {
            return null;
        }

        var firstPlayer = party.getPlayers().iterator().next();
        var pos = firstPlayer.getPosition();

        if (pos.x >= 0 && pos.x < gameMap.getXSize() &&
                pos.y >= 0 && pos.y < gameMap.getYSize()) {
            return gameMap.getWorldGrid()[pos.x][pos.y];
        }

        return gameMap.getWorldGrid()[0][0];
    }

    private static Room getRoomFromPosition(Map gameMap, Point pos) {
        if (pos == null)
            return null;
        if (pos.x >= 0 && pos.x < gameMap.getXSize() && pos.y >= 0 && pos.y < gameMap.getYSize()) {
            return gameMap.getWorldGrid()[pos.x][pos.y];
        }
        return null;
    }

    /**
     * End-of-game action options.
     */
    private enum EndAction {
        CONTINUE, MENU, EXIT
    }

    /**
     * Shows an improved Game Over interface and returns user's choice.
     *
     * @return EndAction (MENU or EXIT)
     */
    private static EndAction showGameOver() {
        GameView.clearPrint();
        ConsoleView.boxedTitle("GAME OVER", ConsoleColors.THEME_ERROR);
        System.out.println(ConsoleColors.THEME_TEXT + "Your adventure ends here." + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_MUTED + "Tip: try a different party composition or a lower difficulty."
                           + ConsoleColors.RESET);
        System.out.println();
        System.out.println(ConsoleColors.THEME_SUBTITLE + "What do you want to do next?" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + " 1. Return to main menu" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + " 2. Exit game" + ConsoleColors.RESET);
        int choice = GameInputManager.readInt("-> Choose: ", 1, 2);
        return (choice == 1) ? EndAction.MENU : EndAction.EXIT;
    }

    /**
     * Shows an improved Victory interface and returns user's choice.
     *
     * @param party   current party
     * @param gameMap current map
     * @return EndAction (CONTINUE, MENU, EXIT)
     */
    private static EndAction showVictory(Party party, Map gameMap) {
        GameView.clearPrint();
        ConsoleView.boxedTitle("CONGRATULATIONS! VICTORY", ConsoleColors.THEME_SUCCESS);
        int totalRooms = gameMap.getXSize() * gameMap.getYSize();
        int explored = countClearedRooms(gameMap);
        System.out.println(
            ConsoleColors.THEME_TEXT + "Rooms explored: " + explored + "/" + totalRooms + ConsoleColors.RESET);
        // quick party highlight
        System.out.println(ConsoleColors.THEME_INFO + "Party status (summary):" + ConsoleColors.RESET);
        party.getPlayers().forEach(p -> System.out.println(
                                       ConsoleColors.THEME_TEXT + " - " + p.getName() + ": HP " + p.getHealth() + ", Mana " + p.getMana()
                                       + ConsoleColors.RESET));
        System.out.println();
        System.out.println(ConsoleColors.THEME_SUBTITLE + "What do you want to do next?" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + " 1. Keep playing (free mode)" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + " 2. Return to main menu" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + " 3. Exit game" + ConsoleColors.RESET);
        int choice = GameInputManager.readInt("-> Choose: ", 1, 3);
        return switch (choice) {
        case 1 -> EndAction.CONTINUE;
        case 2 -> EndAction.MENU;
            default -> EndAction.EXIT;
        };
    }

    private static void autoCreateMissingDoors(Map gameMap, Room currentRoom, Point currentPosition) {
        if (currentRoom.getDoors() == null) {
            currentRoom.setDoors(new HashMap<>());
        }

        int x = currentPosition.x;
        int y = currentPosition.y;

        if (y > 0 && gameMap.getWorldGrid()[x][y - 1] != null) {
            if (!currentRoom.getDoors().containsKey(Direction.NORTH)) {
                Entrance northDoor = new Entrance("Door North", true, Direction.NORTH, OpenCondition.MANUAL);
                currentRoom.getDoors().put(Direction.NORTH, northDoor);
            }
        }

        if (y < gameMap.getYSize() - 1 && gameMap.getWorldGrid()[x][y + 1] != null) {
            if (!currentRoom.getDoors().containsKey(Direction.SOUTH)) {
                Entrance southDoor = new Entrance("Door South", true, Direction.SOUTH, OpenCondition.MANUAL);
                currentRoom.getDoors().put(Direction.SOUTH, southDoor);
            }
        }

        if (x < gameMap.getXSize() - 1 && gameMap.getWorldGrid()[x + 1][y] != null) {
            if (!currentRoom.getDoors().containsKey(Direction.EAST)) {
                Entrance eastDoor = new Entrance("Door East", true, Direction.EAST, OpenCondition.MANUAL);
                currentRoom.getDoors().put(Direction.EAST, eastDoor);
            }
        }

        if (x > 0 && gameMap.getWorldGrid()[x - 1][y] != null) {
            if (!currentRoom.getDoors().containsKey(Direction.WEST)) {
                Entrance westDoor = new Entrance("Door West", true, Direction.WEST, OpenCondition.MANUAL);
                currentRoom.getDoors().put(Direction.WEST, westDoor);
            }
        }
    }

    /**
     * Selects a monster from the list and returns its index.
     * Used by view classes to get user choice without handling display.
     *
     * @param monsters list of available monsters
     * @return index of selected monster (0-based), or -1 if cancelled
     */
    public static int getMonsterChoice(List<Monster> monsters) {
        if (monsters.isEmpty()) {
            return -1;
        }

        int choice = GameInputManager.readInt("Select target (1-" + monsters.size() + ", 0=Cancel): ", 0,
                                              monsters.size());
        if (choice == 0) {
            return -1;
        }
        return choice - 1;
    }

    /**
     * Selects a spell known by the player.
     *
     * @param player the player selecting the spell
     * @return selected Spell or null if cancelled / none / insufficient mana
     */
    public static Spell getSpellChoice(Player player) {
        Set<Spell> spellsSet = player.getKnownSpells();
        if (spellsSet.isEmpty()) {
            return null;
        }

        List<Spell> spells = spellsSet.stream().toList();
        int choice = GameInputManager.readInt("Select spell (1-" + spells.size() + ", 0=Cancel): ", 0, spells.size());
        if (choice == 0) {
            return null;
        }
        Spell selected = spells.get(choice - 1);
        if (player.getMana() < selected.getManaRequired()) {
            System.out.println(ConsoleColors.RED + "Not enough mana for that spell." + ConsoleColors.RESET);
            return null;
        }
        return selected;
    }

    /**
     * Selects an item from player's inventory and returns it.
     * Used by view classes to get user choice without handling display.
     *
     * @param player the player selecting the item
     * @return selected item, or null if cancelled or no items available
     */
    public static Item getItemChoice(Player player) {
        List<Item> items = player.getInventory().getItems();

        if (items.isEmpty()) {
            return null;
        }

        int choice = GameInputManager.readInt("Select item (1-" + items.size() + ", 0=Cancel): ", 0, items.size());

        if (choice == 0) {
            return null;
        }

        return items.get(choice - 1);
    }

    /**
     * Selects an item from a generic list and returns its index.
     * Used by view classes to get user choice without handling display.
     *
     * @param items list of available items
     * @return index of selected item (0-based), or -1 if cancelled
     */
    public static int getItemFromListChoice(List<Item> items) {
        if (items.isEmpty()) {
            return -1;
        }

        int choice = GameInputManager.readInt("-> Select item: ", 0, items.size());

        if (choice == 0 || choice > items.size()) {
            return -1;
        }

        return choice - 1;
    }

    /**
     * Selects a weapon from the list and returns its index.
     * Used by view classes to get user choice without handling display.
     *
     * @param weapons list of available weapons
     * @return index of selected weapon (0-based), or -1 if cancelled
     */
    public static int getWeaponChoice(List<Weapon> weapons) {
        if (weapons.isEmpty()) {
            return -1;
        }

        int choice = GameInputManager.readInt("-> Select weapon: ", 0, weapons.size());

        if (choice == 0 || choice > weapons.size()) {
            return -1;
        }

        return choice - 1;
    }

    /**
     * Selects a chest from the list and returns its index.
     * Used by view classes to get user choice without handling display.
     *
     * @param chests list of available chests
     * @return index of selected chest (0-based), or -1 if cancelled
     */
    public static int getChestChoice(List<Chest> chests) {
        if (chests.isEmpty()) {
            return -1;
        }

        int choice = GameInputManager.readInt("Select chest (1-" + chests.size() + ", 0=Cancel): ", 0, chests.size());
        return choice - 1;
    }

    /**
     * Gets user confirmation for dropping an item.
     * Used by view classes to get user choice without handling display.
     *
     * @param item the item to drop
     * @return true if user confirms, false otherwise
     */
    public static boolean getDropConfirmation(Item item) {
        int choice = GameInputManager.readInt("-> Your choice: ", 1, 2);
        return choice == 1;
    }

    /**
     * Gets user confirmation with custom prompt.
     * Used by view classes to get user choice without handling display.
     *
     * @return true if user confirms, false otherwise
     */
    public static boolean getConfirmation() {
        int choice = GameInputManager.readInt("-> Your choice: ", 1, 2);
        return choice == 1;
    }

    /**
     * Gets combat action choice from user.
     * Used by view classes to get user choice without handling display.
     *
     * @return selected action (1-5)
     */
    public static int getCombatAction() {
        return GameInputManager.readInt("-> Choose action (1-5): ", 1, 5);
    }

    private static void manageSinglePlayerInventory(Player player) {
        InventoryManagementUtility.manageInteractive(player);
    }

    /**
     * Gets user input choice within specified range.
     *
     * @param min minimum valid choice
     * @param max maximum valid choice
     * @return user's choice within range
     */
    public static int getUserChoice(int min, int max) {
        return GameInputManager.readInt("-> Enter your choice (" + min + "-" + max + "): ", min, max);
    }

}
