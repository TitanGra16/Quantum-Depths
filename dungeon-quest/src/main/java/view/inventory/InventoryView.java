package view.inventory;

import java.util.List;
import java.util.HashMap;

import view.utils.GameInputManager;

import datamodel.Item;
import datamodel.Player;
import datamodel.RangedWeapon;
import datamodel.Weapon;
import service.ItemService;
import view.utils.ConsoleColors;

/**
 * View class for handling inventory management and display.
 * Provides user interface for viewing, using, and organizing items.
 */
public class InventoryView {

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private InventoryView() {
        // Utility class
    }

    /** Shows banner message for defeated enemies loot phase. */
    public static void showDefeatedEnemiesLootBanner() {
        System.out.println(ConsoleColors.THEME_WARNING + "Defeated enemies detected. Initiating enhanced auto-loot..."
                           + ConsoleColors.RESET);
    }

    /** Shows header for inventory management options. */
    public static void showInventoryManagementHeader() {
        System.out
        .println(ConsoleColors.THEME_SUBTITLE + "\n=== INVENTORY MANAGEMENT OPTIONS ===" + ConsoleColors.RESET);
    }

    /**
     * Shows a message when opening a specific player's inventory.
     *
     * @param playerName the player's name
     */
    public static void showOpeningSingleInventory(String playerName) {
        System.out
        .println(ConsoleColors.THEME_INFO + "Opening " + playerName + "'s inventory..." + ConsoleColors.RESET);
    }

    /** Shows the prompt to choose an inventory action. */
    public static void showChooseInventoryAction() {
        System.out.println(ConsoleColors.THEME_INFO + "Choose inventory management action:" + ConsoleColors.RESET);
    }

    /**
     * Shows a message indicating the inventory being managed.
     *
     * @param playerName the player's name
     */
    public static void showManagingInventory(String playerName) {
        System.out
        .println(ConsoleColors.THEME_INFO + "Managing " + playerName + "'s inventory..." + ConsoleColors.RESET);
    }


    /** Shows header for detailed party inventory section. */
    public static void showDetailedPartyInventoryHeader() {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== DETAILED PARTY INVENTORY ===" + ConsoleColors.RESET);
    }

    /**
     * Shows header for a player's detailed inventory.
     *
     * @param name  player name
     * @param coins coin amount
     */
    public static void showDetailedInventoryPlayerHeader(String name, int coins) {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n--- " + name + " ---" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_HIGHLIGHT + "Coins: " + coins + ConsoleColors.RESET);
    }

    /**
     * Shows a detailed list of items with value.
     *
     * @param items items to list
     */
    public static void showDetailedItemsList(List<Item> items) {
        System.out.println(ConsoleColors.THEME_TEXT + "Items (" + items.size() + "):" + ConsoleColors.RESET);
        items.forEach(item -> System.out.println(ConsoleColors.THEME_TEXT + "  - " + item.getName() + " (Value: "
                      + item.getValue() + " coins)" + ConsoleColors.RESET));
    }

    /**
     * Displays the complete inventory of a player.
     *
     * @param player the player whose inventory to display
     */
    public static void displayInventory(Player player) {
        System.out.println(
            ConsoleColors.THEME_SUBTITLE + "\n=== " + player.getName() + "'s INVENTORY ===" + ConsoleColors.RESET);
        System.out.println(
            ConsoleColors.THEME_HIGHLIGHT + "Gold: " + player.getInventory().getCoins() + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "Inventory items: " +
                           player.getInventory().getItems().size() + ConsoleColors.RESET);
        System.out.println();

        if (player.getInventory().getItems().isEmpty()) {
            System.out.println(ConsoleColors.THEME_WARNING + "Inventory is empty." + ConsoleColors.RESET);
            return;
        }

        System.out.println(ConsoleColors.THEME_SUBTITLE + "ITEMS:" + ConsoleColors.RESET);
        List<Item> items = player.getInventory().getItems();
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            String itemType = getItemTypeString(item);
            System.out.println(ConsoleColors.THEME_TEXT + (i + 1) + ". " + item.getName() +
                               " " + itemType + " - " + item.getDescription() + ConsoleColors.RESET);
        }
    }

    /**
     * Displays a detailed view of a specific item.
     *
     * @param item the item to display details for
     */
    public static void displayItemDetails(Item item) {
        // Delegate to ItemView for consistent item information display
        ItemView.displayItemInfo(item);
    }


    /**
     * Helper method to get a string representation of item type.
     *
     * @param item the item to get type for
     * @return string representation of the item type
     */
    public static String getItemTypeString(Item item) {
        if (item instanceof Weapon) {
            return ConsoleColors.THEME_INFO + "[WEAPON]" + ConsoleColors.RESET;
        } else {
            return ConsoleColors.THEME_HIGHLIGHT + "[ITEM]" + ConsoleColors.RESET;
        }
    }


    /**
     * Shows no defeated enemies message.
     */
    public static void showNoDefeatedEnemies() {
        System.out.println(ConsoleColors.THEME_WARNING + "No defeated enemies to loot." + ConsoleColors.RESET);
    }


    /**
     * Shows successful loot message.
     *
     * @param playerName  the player who looted
     * @param monsterName the monster that was looted
     * @param coinsGained amount of coins gained
     */
    public static void showSuccessfulLoot(String playerName, String monsterName, int coinsGained) {
        System.out.println(ConsoleColors.THEME_SUCCESS + playerName + " looted " +
                           monsterName + " (+" + coinsGained + " coins)" + ConsoleColors.RESET);
    }


    /**
     * Shows enhanced loot summary.
     *
     * @param totalLootValue total value of loot
     * @param lootSummary    summary of who looted what
     * @param coinsSummary   summary of coins gained
     */
    public static void showEnhancedLootSummary(int totalLootValue,
            HashMap<String, List<String>> lootSummary,
            HashMap<String, Integer> coinsSummary) {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== ENHANCED LOOT SUMMARY ===" + ConsoleColors.RESET);
        System.out.println(
            ConsoleColors.THEME_INFO + "Total loot value: " + totalLootValue + " coins" + ConsoleColors.RESET);

        if (!lootSummary.isEmpty()) {
            lootSummary.forEach((playerName, monsters) -> {
                int playerCoins = coinsSummary.getOrDefault(playerName, 0);
                System.out.println(ConsoleColors.THEME_TEXT + playerName + " looted: " +
                                   String.join(", ", monsters) + " (+" + playerCoins + " coins)" + ConsoleColors.RESET);
            });
        }

        System.out.println(ConsoleColors.THEME_SUCCESS + "Enhanced looting completed!" + ConsoleColors.RESET);
    }

    /**
     * Shows party inventory overview with usage statistics.
     *
     * @param alivePlayers   list of alive players
     * @param totalItems     total items across party
     * @param totalCoins     total coins across party
     * @param totalCapacity  total inventory capacity
     * @param inventoryUsage usage percentage
     */
    public static void showPartyInventoryOverview(List<Player> alivePlayers,
            int totalItems, int totalCoins, int totalCapacity, double inventoryUsage) {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "=== PARTY INVENTORY OVERVIEW ===" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "Total Items: " + totalItems + "/" + totalCapacity +
                           " (" + String.format("%.1f", inventoryUsage) + "% full)" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_HIGHLIGHT + "Total Coins: " + totalCoins + ConsoleColors.RESET);
    }

    /**
     * Shows individual player inventory status.
     *
     * @param alivePlayers     list of alive players
     * @param maxInventorySize maximum inventory size per player
     */
    public static void showIndividualInventories(List<Player> alivePlayers,
            int maxInventorySize) {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== INDIVIDUAL INVENTORIES ===" + ConsoleColors.RESET);
        for (var player : alivePlayers) {
            int playerItems = player.getInventory().getItems().size();
            int playerCoins = player.getInventory().getCoins();
            String fullnessStatus = playerItems >= maxInventorySize ? ConsoleColors.THEME_ERROR + " (FULL)"
                                    : playerItems >= maxInventorySize * 0.8 ? ConsoleColors.THEME_WARNING + " (Nearly Full)"
                                    : ConsoleColors.THEME_SUCCESS + " (Available Space)";

            System.out.println(ConsoleColors.THEME_TEXT + "- " + player.getName() + ": " +
                               playerItems + "/" + maxInventorySize + " items, " + playerCoins + " coins" +
                               fullnessStatus + ConsoleColors.RESET);
        }
    }

    /**
     * Shows inventory warning for high usage.
     */
    public static void showInventoryWarning() {
        System.out.println(ConsoleColors.THEME_WARNING + "\n*** INVENTORY WARNING: Party inventory is getting full! ***"
                           + ConsoleColors.RESET);
        System.out.println(
            ConsoleColors.THEME_WARNING + "Consider selling items or using consumables." + ConsoleColors.RESET);
    }

    /**
     * Displays the player's current gold amount with clear formatting.
     *
     * @param player the player whose gold to display
     */
    /**
     * Displays the player's current gold amount with clear formatting.
     *
     * @param player the player whose gold to display
     */
    public static void showPlayerGold(Player player) {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== YOUR GOLD ===" + ConsoleColors.RESET);
        System.out.println(
            ConsoleColors.THEME_HIGHLIGHT + "Current gold: " + player.getInventory().getCoins()
            + ConsoleColors.RESET);
    }

    /**
     * Shows the item usage interface for combat.
     */
    public static void showUseItemHeader() {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== USE ITEM (COMBAT) ===" + ConsoleColors.RESET);
    }

    /**
     * Shows a message when the inventory is empty.
     */
    public static void showEmptyInventoryMessage() {
        System.out.println(ConsoleColors.THEME_ERROR + "Your inventory is empty!" + ConsoleColors.RESET);
    }

    /**
     * Displays the list of combat items available for the player.
     *
     * @param player the player whose combat items to display
     */
    public static void showCombatItemList(Player player) {
        var items = player.getInventory().getItems();
        System.out.println(ConsoleColors.THEME_INFO + "Available items:" + ConsoleColors.RESET);
        for (int i = 0; i < items.size(); i++) {
            var item = items.get(i);
            System.out.println(ConsoleColors.THEME_TEXT + (i + 1) + ". " + item.getName() + getCombatItemTag(item)
                               + ConsoleColors.RESET);
        }
    }

    /**
     * Shows a message indicating that item usage has been cancelled.
     */
    public static void showItemUsageCancelled() {
        System.out.println(ConsoleColors.THEME_WARNING + "Item usage cancelled." + ConsoleColors.RESET);
    }

    /**
     * Shows the result of equipping an item.
     *
     * @param itemName the name of the item
     * @param success  whether the equip action was successful
     */
    public static void showItemEquipResult(String itemName, boolean success) {
        if (success) {
            System.out.println(
                ConsoleColors.THEME_SUCCESS + "Equipped " + itemName + " successfully!" + ConsoleColors.RESET);
        } else {
            System.out.println(ConsoleColors.THEME_ERROR + "Cannot equip " + itemName + "!" + ConsoleColors.RESET);
        }
    }

    /**
     * Shows the result of using a consumable item.
     *
     * @param itemName the name of the item
     * @param success  whether the use action was successful
     */
    public static void showConsumableUseResult(String itemName, boolean success) {
        if (success) {
            System.out
            .println(ConsoleColors.THEME_SUCCESS + "Used " + itemName + " successfully!" + ConsoleColors.RESET);
        } else {
            System.out.println(
                ConsoleColors.THEME_ERROR + "Cannot use " + itemName + " in combat or item cannot be consumed!"
                + ConsoleColors.RESET);
        }
    }

    /**
     * Shows remaining uses of a consumable after successful use.
     */
    /**
     * Shows remaining uses of a consumable after successful use.
     *
     * @param uses remaining uses count
     */
    public static void showRemainingUses(int uses) {
        System.out.println(ConsoleColors.THEME_INFO + "Remaining uses: " + uses + ConsoleColors.RESET);
    }

    /**
     * Shows item depleted message when uses reach zero.
     */
    public static void showItemDepleted() {
        System.out.println(ConsoleColors.THEME_INFO + "Item depleted." + ConsoleColors.RESET);
    }

    /**
     * Shows a message indicating an invalid item selection.
     */
    public static void showInvalidItemSelection() {
        System.out.println(ConsoleColors.THEME_ERROR + "Invalid item selection!" + ConsoleColors.RESET);
    }

    /* Combat item tag generator */
    private static String getCombatItemTag(Item item) {
        if (item instanceof RangedWeapon) {
            return " [Ranged Weapon - Equippable]";
        } else if (item instanceof Weapon) {
            return " [Weapon - Equippable]";
        } else if (ItemService.isConsumable(item)) {
            return " [Consumable]";
        }
        return " [Not usable in combat]";
    }

    // ===== Outside-combat inventory management additions =====

    /**
     * Shows main inventory management menu (outside combat).
     *
     * @return user choice 1-6
     */
    public static int showInventoryManagementMenu() {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== INVENTORY MANAGEMENT ===" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "0. End turn" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "1. View items" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "2. Use / Equip item" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "3. Drop item" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "4. Organize inventory" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "5. Inspect item details" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "6. Back" + ConsoleColors.RESET);
    return GameInputManager.readInt("-> Choose (0-6): ", 0, 6);
    }

    /**
     * Shows numbered item list (generic) for selection actions (drop / inspect /
     * use).
     */
    /**
     * Shows a numbered list of the player's items for selection.
     *
     * @param player the player whose items to list
     */
    public static void showNumberedItemList(Player player) {
        var items = player.getInventory().getItems();
        for (int i = 0; i < items.size(); i++) {
            var item = items.get(i);
            System.out
            .println(ConsoleColors.THEME_TEXT + (i + 1) + ". " + item.getName() + " - " + item.getDescription()
                     + ConsoleColors.RESET);
        }
    }

    /**
     * Shows message for a dropped item.
     *
     * @param name item name
     */
    public static void showItemDropped(String name) {
        System.out.println(ConsoleColors.THEME_HIGHLIGHT + "Dropped " + name + "." + ConsoleColors.RESET);
    }

    /** Shows message after inventory organization. */
    public static void showInventoryOrganized() {
        System.out.println(ConsoleColors.THEME_SUCCESS + "Inventory organized." + ConsoleColors.RESET);
    }

    /** Shows message when there are no items. */
    public static void showNoItemsMessage() {
        System.out.println(ConsoleColors.THEME_WARNING + "No items available." + ConsoleColors.RESET);
    }

    /** Shows header for Use/Equip prompt. */
    public static void showUseEquipHeader() {
        System.out.println(ConsoleColors.THEME_INFO + "Use / Equip which item? (0=Cancel)" + ConsoleColors.RESET);
    }

    /** Shows header for item drop action. */
    public static void showDropHeader() {
        System.out.println(ConsoleColors.THEME_INFO + "Drop which item? (0=Cancel)" + ConsoleColors.RESET);
    }

    /** Shows header for item inspection action. */
    public static void showInspectHeader() {
        System.out.println(ConsoleColors.THEME_INFO + "Inspect which item? (0=Cancel)" + ConsoleColors.RESET);
    }
}
