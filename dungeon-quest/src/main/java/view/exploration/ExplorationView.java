package view.exploration;

import java.util.List;

import datamodel.Chest;
import datamodel.Merchant;
import datamodel.Item;
import datamodel.Party;
import datamodel.Player;
import datamodel.Room;
import datamodel.GameState;
import datamodel.Map;
import datamodel.Quest;
import datamodel.enums.Rarity;
import service.impl.GameService;
import service.FullInventoryException;
import service.impl.InventoryService;
import service.impl.RandomizerService;
import service.impl.QuestService;
import service.impl.RoomService;
import view.utils.ConsoleColors;
import view.utils.GameInputManager;

/**
 * View class for handling room exploration and searching.
 * Provides user interface for searching rooms and finding items.
 */
public class ExplorationView {

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private ExplorationView() {
        // Utility class
    }

    /**
     * Shows a banner when the game starts, indicating total areas.
     * 
     * @param totalAreas number of areas in the map
     */
    public static void showGameStartBanner(int totalAreas) {
        System.out.println();
        System.out.println(ConsoleColors.CYAN_BOLD + "=".repeat(50) + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.YELLOW_BOLD + "     YOUR ADVENTURE IN QUANTUM DEPTHS BEGINS!" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.CYAN_BOLD + "=".repeat(50) + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN + "You are now in the starting chamber..." + ConsoleColors.RESET);
        System.out.println(ConsoleColors.WHITE + "Total areas to explore: " + totalAreas + ConsoleColors.RESET);
    }

    /** Prompts the user to begin exploration (waits for Enter). */
    public static void promptBeginExploration() {
        System.out.println(
                "\n" + ConsoleColors.YELLOW + "Press Enter to begin your exploration..." + ConsoleColors.RESET);
        GameInputManager.readLine();
    }

    /**
     * Shows a compact exploration progress header.
     * 
     * @param explored number of explored areas
     * @param max      total areas
     */
    public static void showExplorationHeader(int explored, int max) {
        System.out.println("\n" + ConsoleColors.BLUE_BOLD + "=== EXPLORATION MODE ===" + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.WHITE + "Progress: " + explored + "/" + max + " areas explored" + ConsoleColors.RESET);
        // Show mission objective quick info if available
        try {
            GameState state = GameService.getCurrentGameState();
            Quest quest = state != null ? state.getMissionObjective() : null;
            if (quest == null) {
                Map map = GameService.getCurrentMap();
                if (map != null)
                    quest = map.getQuest();
            }
            if (quest != null && quest.getObjective() != null) {
                var obj = quest.getObjective();
                Integer curr = obj.getCurrentAmount() == null ? 0 : obj.getCurrentAmount();
                Integer target = obj.getTargetAmount() == null ? 1 : obj.getTargetAmount();
                String status = quest.isCompleted() ? ConsoleColors.GREEN + "COMPLETED" + ConsoleColors.RESET
                        : ConsoleColors.YELLOW + curr + "/" + target + ConsoleColors.RESET;
                System.out.println(ConsoleColors.CYAN + "Mission: " + quest.getName() + ConsoleColors.RESET);
                System.out.println(ConsoleColors.CYAN + "Objective: " + obj.getDescription() + ConsoleColors.RESET);
                System.out.println(ConsoleColors.CYAN + "Progress: " + status);
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Lists the per-player exploration options.
     * 
     * @param name player name
     */
    public static void showPerPlayerExplorationOptions(String name) {
        System.out.println(ConsoleColors.YELLOW + "\n" + name + ", what would you like to do?" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.WHITE + "1. Explore this room" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.WHITE + "2. Skip exploration and end turn" + ConsoleColors.RESET);
    }

    /** Shows a message that monsters were detected. */
    public static void showMonstersDetected() {
        System.out.println(ConsoleColors.RED_BOLD + "\n*** MONSTERS DETECTED! ***" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.RED + "Combat takes priority! Preparing for battle..." + ConsoleColors.RESET);
    }

    /**
     * Prints a skip exploration message for a player.
     * 
     * @param name player name
     */
    public static void showSkipExploration(String name) {
        System.out.println(ConsoleColors.CYAN + name + " skips exploration and ends their turn." + ConsoleColors.RESET);
    }

    /**
     * Shows the current area coordinates in exploration.
     * 
     * @param x x coordinate
     * @param y y coordinate
     */
    public static void showExploringCurrentArea(int x, int y) {
        System.out.println("\n" + ConsoleColors.PURPLE_BOLD + "=== EXPLORING CURRENT AREA ===" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.CYAN + "Location: [" + x + "," + y + "]" + ConsoleColors.RESET);
    }

    /** Prints a message for a peaceful area. */
    public static void showAreaPeaceful() {
        System.out.println(ConsoleColors.GREEN + "This area is peaceful and safe..." + ConsoleColors.RESET);
    }

    /** Prints a message that the area is already cleared. */
    public static void showAreaCleared() {
        System.out.println(ConsoleColors.YELLOW + "You have thoroughly explored this area." + ConsoleColors.RESET);
    }

    /** Prints a message that the party rests. */
    public static void showPartyRest() {
        System.out.println(ConsoleColors.GREEN + "Your party rests and recovers some health!" + ConsoleColors.RESET);
    }

    /**
     * Performs a generic room search, possibly finding items or chests.
     * 
     * @param room  current room
     * @param party active party
     */
    public static void handleRoomSearch(Room room, Party party) {
        System.out.println(ConsoleColors.BLUE + "Searching the room..." + ConsoleColors.RESET);
        System.out.println(ConsoleColors.CYAN + "The party carefully examines every corner..." + ConsoleColors.RESET);

        // Simulate search time
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Simple search implementation with randomized results using RandomizerService
        int searchResult = (int) (Math.random() * 100); // Simple random for search outcome

        if (searchResult < 30) {
            // Found healing item using RandomizerService
            System.out.println(ConsoleColors.GREEN_BOLD + "Discovery!" + ConsoleColors.RESET);
            System.out.println(
                    ConsoleColors.GREEN + "You found a healing potion hidden in a crevice!" + ConsoleColors.RESET);

            // Generate a random consumable item using RandomizerService
            if (!party.getPlayers().isEmpty()) {
                Player firstPlayer = party.getPlayers().iterator().next();
                try {
                    Item healingItem = RandomizerService.randomizeItem(Rarity.COMMON, Rarity.UNCOMMON);
                    InventoryService.addItem(firstPlayer.getInventory(), healingItem);
                    System.out.println(ConsoleColors.YELLOW + "The " + healingItem.getName() + " has been added to " +
                            firstPlayer.getName() + "'s inventory." + ConsoleColors.RESET);
                    // quest: potential find-item progress
                    QuestService.onItemObtained(healingItem);
                } catch (FullInventoryException e) {
                    System.out.println(
                            ConsoleColors.RED + "Inventory is full! The item was left behind." + ConsoleColors.RESET);
                }
            }

        } else if (searchResult < 50) {
            // Found gold using balanced amounts
            System.out.println(ConsoleColors.YELLOW_BOLD + "Treasure!" + ConsoleColors.RESET);
            int goldFound = 5 + (int) (Math.random() * 26); // 5-30 gold (balanced for search)
            System.out.println(ConsoleColors.YELLOW + "You found " + goldFound + " gold coins scattered on the floor!"
                    + ConsoleColors.RESET);

            // Add gold to party's collective purse (first player for simplicity)
            if (!party.getPlayers().isEmpty()) {
                Player firstPlayer = party.getPlayers().iterator().next();
                int currentGold = firstPlayer.getInventory().getCoins();
                firstPlayer.getInventory().setCoins(currentGold + goldFound);
                System.out.println(ConsoleColors.CYAN + "Total party gold: " + firstPlayer.getInventory().getCoins()
                        + ConsoleColors.RESET);
                // no quest update for coins
            }

        } else if (searchResult < 65) {
            // Found useful information
            System.out.println(ConsoleColors.BLUE_BOLD + "Information!" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.BLUE
                    + "You discover ancient markings on the wall that reveal clues about this dungeon..."
                    + ConsoleColors.RESET);
            System.out.println(
                    ConsoleColors.CYAN + "The party gains valuable knowledge about the area!" + ConsoleColors.RESET);

        } else if (searchResult < 80) {
            // Found minor item or supply
            System.out.println(ConsoleColors.WHITE_BOLD + "Supplies!" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.WHITE + "You found some useful supplies: rope, torches, and rations."
                    + ConsoleColors.RESET);
            System.out.println(ConsoleColors.CYAN + "These might come in handy later!" + ConsoleColors.RESET);

        } else {
            // Found nothing
            System.out.println(ConsoleColors.WHITE + "After a thorough search, you found nothing of immediate interest."
                    + ConsoleColors.RESET);
            System.out.println(
                    ConsoleColors.YELLOW + "Sometimes the journey itself is the reward..." + ConsoleColors.RESET);
        }

        // Check if room has chests that can be searched
        if (room.getChests() != null && !room.getChests().isEmpty()) {
            System.out.println(
                    ConsoleColors.PURPLE + "\nYou notice there are chests in this room!" + ConsoleColors.RESET);
            handleChestInteraction(room, party);
        }
        // Return to caller; the caller decides if/when to pause
    }

    /**
     * Displays detailed information about the current room.
     *
     * @param room the room to examine
     */
    /**
     * Prints a compact room examination.
     * 
     * @param room room to examine
     */
    public static void examineRoom(Room room) {
        System.out.println(ConsoleColors.CYAN_BOLD + "\n=== ROOM EXAMINATION ===" + ConsoleColors.RESET);
        // Reuse compact summary
        RoomView.renderCompactSummary(room);
    }

    /**
     * Handles interaction with chests in the room.
     * Allows players to open and loot chests found during exploration.
     *
     * @param room  the room containing chests
     * @param party the party interacting with chests
     */
    private static void handleChestInteraction(Room room, Party party) {
        List<Chest> chests = room.getChests();
        if (chests == null || chests.isEmpty()) {
            return;
        }

        System.out.println(ConsoleColors.PURPLE_BOLD + "=== CHEST INTERACTION ===" + ConsoleColors.RESET);

        for (int i = 0; i < chests.size(); i++) {
            Chest chest = chests.get(i);
            System.out.println(ConsoleColors.PURPLE + "\nChest " + (i + 1) + " found!" + ConsoleColors.RESET);

            if (chest.isLocked()) {
                System.out.println(ConsoleColors.RED + "This chest is locked!" + ConsoleColors.RESET);
                System.out.println(
                        ConsoleColors.YELLOW + "Do you want to try to pick the lock? (y/n): " + ConsoleColors.RESET);

                String choice = GameInputManager.readLine().toLowerCase().trim();
                if (choice.equals("y") || choice.equals("yes")) {
                    // Simple lock picking attempt
                    boolean lockPickSuccess = Math.random() < 0.7; // 70% success rate

                    if (lockPickSuccess) {
                        System.out.println(ConsoleColors.GREEN + "Successfully picked the lock!" + ConsoleColors.RESET);
                        chest.setLocked(false);
                    } else {
                        System.out.println(ConsoleColors.RED + "Failed to pick the lock. The chest remains locked."
                                + ConsoleColors.RESET);
                        continue;
                    }
                } else {
                    System.out.println(
                            ConsoleColors.YELLOW + "You decided to leave the chest alone." + ConsoleColors.RESET);
                    continue;
                }
            }

            // Open the chest and loot contents
            System.out.println(ConsoleColors.GREEN + "Opening the chest..." + ConsoleColors.RESET);

            if (chest.getContent() != null) {
                // Transfer coins
                if (chest.getContent().getCoins() > 0 && !party.getPlayers().isEmpty()) {
                    Player firstPlayer = party.getPlayers().iterator().next();
                    int chestCoins = chest.getContent().getCoins();
                    firstPlayer.getInventory().setCoins(firstPlayer.getInventory().getCoins() + chestCoins);
                    System.out.println(ConsoleColors.YELLOW + "Found " + chestCoins + " coins!" + ConsoleColors.RESET);
                    chest.getContent().setCoins(0);
                }

                // Transfer items
                if (chest.getContent().getItems() != null && !chest.getContent().getItems().isEmpty()) {
                    List<Item> chestItems = chest.getContent().getItems();
                    System.out.println(
                            ConsoleColors.CYAN + "Found " + chestItems.size() + " items:" + ConsoleColors.RESET);

                    for (Item item : chestItems) {
                        System.out.println(ConsoleColors.WHITE + "- " + item.getName() + " (" + item.getRarity() + ")"
                                + ConsoleColors.RESET);

                        if (!party.getPlayers().isEmpty()) {
                            Player firstPlayer = party.getPlayers().iterator().next();
                            try {
                                InventoryService.addItem(firstPlayer.getInventory(), item);
                                System.out.println(ConsoleColors.GREEN + "  Added to " + firstPlayer.getName()
                                        + "'s inventory" + ConsoleColors.RESET);
                                // quest: check find-item progress
                                QuestService.onItemObtained(item);
                            } catch (FullInventoryException e) {
                                System.out.println(ConsoleColors.RED + "  Inventory full! Item left in chest."
                                        + ConsoleColors.RESET);
                            }
                        }
                    }

                    // Clear items that were successfully taken
                    if (!party.getPlayers().isEmpty()) {
                        Player firstPlayer = party.getPlayers().iterator().next();
                        chestItems.removeIf(item -> {
                            try {
                                InventoryService.getItemByName(firstPlayer.getInventory(), item.getName());
                                return true; // Item was successfully added, remove from chest
                            } catch (Exception e) {
                                return false; // Item wasn't added, keep in chest
                            }
                        });
                    }
                } else {
                    System.out.println(ConsoleColors.WHITE + "The chest is empty..." + ConsoleColors.RESET);
                }
            }
        }

        System.out.println(ConsoleColors.PURPLE + "\nFinished examining all chests." + ConsoleColors.RESET);
    }

    /**
     * Displays peaceful exploration interface when no monsters are present.
     * Shows what the player finds and allows saving items to inventory.
     *
     * @param player the exploring player
     * @param room   the current room
     * @return the user's choice (1-3)
     */
    public static int showPeacefulExplorationMenu(Player player, Room room) {
        System.out.println(ConsoleColors.CYAN_BOLD + "\n=== EXPLORATION PHASE ===" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.WHITE + "Player: " + player.getName() + ConsoleColors.RESET);

    RoomView.showRoomExplorationContext(room);

        System.out.println(ConsoleColors.WHITE + "\nWhat would you like to do?" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.WHITE + "1. Search for traps" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.WHITE + "2. Open chests" + ConsoleColors.RESET);
    long merchants = room.getEntities().stream()
        .filter(e -> e instanceof Merchant)
        .count();
        boolean hasMerchant = merchants > 0;
        if (hasMerchant) {
            System.out.println(ConsoleColors.WHITE + "3. Talk to merchant" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.WHITE + "4. Trade with merchant" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.WHITE + "5. Leave area" + ConsoleColors.RESET);
            return GameInputManager.readInt("-> Choose action (1-5): ", 1, 5);
        } else {
            System.out.println(ConsoleColors.WHITE + "3. Leave area" + ConsoleColors.RESET);
            return GameInputManager.readInt("-> Choose action (1-3): ", 1, 3);
        }
    }

    /**
     * Shows trap search results and returns the player's choice.
     * 
     * @param player searching player
     * @param room   room being searched
     * @return selection between 0 and 2
     */
    public static int showTrapSearchResults(Player player, Room room) {
        var trap = room.getTrap();

        if (trap == null) {
            System.out.println(ConsoleColors.GREEN + "You search carefully but find no traps." + ConsoleColors.RESET);
            return 0;
        }

        if (trap.isTriggered()) {
            System.out.println(
                    ConsoleColors.GREY + "You find the remains of an already triggered trap." + ConsoleColors.RESET);
            return 0;
        }

        System.out.println(ConsoleColors.YELLOW + "You found a " + trap.getName() + "!" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.WHITE + "Description: " + trap.getDescription() + ConsoleColors.RESET);

        System.out.println(ConsoleColors.WHITE + "\nWhat would you like to do?" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.WHITE + "1. Try to disarm it" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.WHITE + "2. Leave it alone" + ConsoleColors.RESET);

        return GameInputManager.readInt("-> Choose action (1-2): ", 1, 2);
    }

    /**
     * Prints a success message for trap disarming.
     * 
     * @param player player who disarmed
     */
    public static void showTrapDisarmSuccess(Player player) {
        System.out.println(
                ConsoleColors.CYAN + player.getName() + " attempts to disarm the trap..." + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN + "Trap successfully disarmed!" + ConsoleColors.RESET);
    }

    /**
     * Prints a message for avoiding a trap.
     * 
     * @param player player who avoided
     */
    public static void showTrapAvoidance(Player player) {
        System.out.println(
                ConsoleColors.YELLOW + player.getName() + " decides to leave the trap alone." + ConsoleColors.RESET);
    }

    /**
     * Guides the player through chest exploration in the room.
     * 
     * @param player active player
     * @param room   current room
     */
    public static void showChestExploration(Player player, Room room) {
        System.out.println(ConsoleColors.GREEN_BOLD + "\n=== CHEST EXPLORATION ===" + ConsoleColors.RESET);

        var chests = RoomService.getChests(room);

        if (chests.isEmpty()) {
            System.out.println(ConsoleColors.YELLOW + "No chests found in this area." + ConsoleColors.RESET);
            return;
        }

        for (int i = 0; i < chests.size(); i++) {
            var chest = chests.get(i);
            System.out.println(ConsoleColors.WHITE + "\nChest " + (i + 1) + ":" + ConsoleColors.RESET);

            if (chest.isLocked()) {
                System.out.println(ConsoleColors.RED + "This chest is locked." + ConsoleColors.RESET);
                continue;
            }

            if (chest.getContent().getItems().isEmpty() && chest.getContent().getCoins() == 0) {
                System.out.println(ConsoleColors.GREY + "This chest is empty." + ConsoleColors.RESET);
                continue;
            }

            showChestContents(chest);

            System.out.println(ConsoleColors.WHITE + "\nWould you like to take these items?" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.WHITE + "1. Take all" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.WHITE + "2. Leave everything" + ConsoleColors.RESET);

            int choice = GameInputManager.readInt("-> Choose action (1-2): ", 1, 2);

            if (choice == 1) {
                handleChestLooting(player, chest);
            } else {
                System.out.println(
                        ConsoleColors.YELLOW + "You leave the chest contents untouched." + ConsoleColors.RESET);
            }
        }
    }

    /**
     * Shows the contents of a chest.
     *
     * @param chest the chest to display contents for
     */
    private static void showChestContents(Chest chest) {
        System.out.println(ConsoleColors.YELLOW + "Contents found:" + ConsoleColors.RESET);

        if (chest.getContent().getCoins() > 0) {
            System.out.println(
                    ConsoleColors.YELLOW + "- " + chest.getContent().getCoins() + " gold coins" + ConsoleColors.RESET);
        }

        for (var item : chest.getContent().getItems()) {
            System.out.println(ConsoleColors.WHITE + "- " + item.getName() + " (" + item.getDescription() + ")"
                    + ConsoleColors.RESET);
        }
    }

    /**
     * Handles the looting of chest contents.
     *
     * @param player the player looting the chest
     * @param chest  the chest being looted
     */
    private static void handleChestLooting(Player player, Chest chest) {
        // Add coins
        if (chest.getContent().getCoins() > 0) {
            int currentCoins = player.getInventory().getCoins();
            player.getInventory().setCoins(currentCoins + chest.getContent().getCoins());
            System.out.println(ConsoleColors.GREEN + "Added " + chest.getContent().getCoins()
                    + " coins to your inventory." + ConsoleColors.RESET);
            chest.getContent().setCoins(0);
        }

        // Add items using InventoryService
        for (var item : chest.getContent().getItems()) {
            if (player.getInventory().getItems().size() < 20) { // Assuming max 20 items
                try {
                    InventoryService.addItem(player.getInventory(), item);
                    System.out.println(ConsoleColors.GREEN + "Added " + item.getName() + " to your inventory."
                            + ConsoleColors.RESET);
                    // quest: check find-item progress
                    QuestService.onItemObtained(item);
                } catch (service.FullInventoryException e) {
                    System.out.println(ConsoleColors.RED + "Inventory full! Cannot take " + item.getName() + "."
                            + ConsoleColors.RESET);
                }
            } else {
                System.out.println(ConsoleColors.RED + "Inventory full! Cannot take " + item.getName() + "."
                        + ConsoleColors.RESET);
            }
        }
        chest.getContent().getItems().clear();

        System.out.println(ConsoleColors.CYAN + "Current inventory space: " +
                player.getInventory().getItems().size() + "/20" + ConsoleColors.RESET);
    }
}
