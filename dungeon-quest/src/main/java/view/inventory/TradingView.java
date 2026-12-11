package view.inventory;

import java.util.List;

import datamodel.Item;
import datamodel.Merchant;
import datamodel.Player;
import service.utils.PlayerTradingUtility;
import view.game.GameView;
import view.game.MenuView;
import view.utils.ConsoleColors;
import view.utils.GameInputManager;
import view.ConsoleView;

/**
 * View class for handling trading and inventory transactions user interface.
 */
public class TradingView {

    private TradingView() {
        // Utility class
    }

    /**
     * Displays trading options to the user and handles the menu loop.
     * 
     * @param player   the player trading
     * @param merchant the merchant to trade with
     */
    public static void showTradingMenu(Player player, Merchant merchant) {
        boolean exit = false;
        while (!exit) {
            GameView.clearPrint();
            System.out.println(
                    ConsoleColors.THEME_TEXT + "Welcome to " + merchant.getName() + "'s shop!" + ConsoleColors.RESET);
            System.out.println(
                    ConsoleColors.THEME_TEXT + "Your coins: " + player.getInventory().getCoins() + ConsoleColors.RESET);
            System.out.println();

            int choice = MenuView.showTradingMenu();
            switch (choice) {
                case 1 -> handleBuyTransaction(player, merchant);
                case 2 -> handleSellTransaction(player, merchant);
                case 3 -> printShopInventory(merchant);
                case 4 -> printPlayerGold(player);
                case 5 -> exit = true;
                default -> {
                    System.out.println(ConsoleColors.THEME_ERROR + "Invalid option. Try again." + ConsoleColors.RESET);
                    ConsoleView.pressEnterToContinue();
                }
            }
        }
    }

    /**
     * Displays the merchant's inventory.
     * 
     * @param merchant the merchant
     */
    public static void printShopInventory(Merchant merchant) {
        GameView.clearPrint();
        System.out.println(ConsoleColors.THEME_BORDER + "\n=== SHOP INVENTORY ===" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + merchant.getName() + "'s available items:" + ConsoleColors.RESET);

        List<Item> merchantItems = merchant.getSellableItems();
        if (merchantItems == null || merchantItems.isEmpty()) {
            System.out.println(ConsoleColors.THEME_WARNING + "\nThe shop is currently empty!" + ConsoleColors.RESET);
        } else {
            for (Item item : merchantItems) {
                System.out.printf(ConsoleColors.THEME_TEXT + "%-20s | Price: %d gold | %s%n" + ConsoleColors.RESET,
                        item.getName(),
                        item.getValue(),
                        item.getDescription());
            }
        }
        ConsoleView.pressEnterToContinue();
    }

    /**
     * Displays the player's current gold amount.
     * 
     * @param player the player
     */
    public static void printPlayerGold(Player player) {
        GameView.clearPrint();
        InventoryView.showPlayerGold(player);
        ConsoleView.pressEnterToContinue();
    }

    /**
     * Entry point for trading with a merchant during an encounter.
     * 
     * @param player   the player
     * @param merchant the merchant
     */
    public static void printMerchantEncounter(Player player, Merchant merchant) {
        GameView.clearPrint();
        System.out.println(ConsoleColors.THEME_HIGHLIGHT + "\nYou've encountered a merchant!" + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_TEXT + merchant.getName() + " offers to trade with you." + ConsoleColors.RESET);
        ConsoleView.pressEnterToContinue();
        showTradingMenu(player, merchant);
    }

    /**
     * Handles buying items from merchant using PlayerTradingUtility.
     */
    private static void handleBuyTransaction(Player player, Merchant merchant) {
        GameView.clearPrint();
        System.out.println(ConsoleColors.THEME_BORDER + "\n=== BUY ITEMS ===" + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_TEXT + "Your gold: " + player.getInventory().getCoins() + ConsoleColors.RESET);

        List<Item> merchantItems = merchant.getSellableItems();
        if (merchantItems == null || merchantItems.isEmpty()) {
            System.out.println(
                    ConsoleColors.THEME_WARNING + "\nThe merchant has no items to sell!" + ConsoleColors.RESET);
            ConsoleView.pressEnterToContinue();
            return;
        }

        // Display items for sale
        for (int i = 0; i < merchantItems.size(); i++) {
            Item item = merchantItems.get(i);
            System.out.printf(ConsoleColors.THEME_TEXT + "%d. %-20s | Price: %d gold | %s%n" + ConsoleColors.RESET,
                    i + 1,
                    item.getName(),
                    item.getValue(),
                    item.getDescription());
        }

        System.out.println(ConsoleColors.THEME_TEXT + "0. Back" + ConsoleColors.RESET);
        int choice = GameInputManager.readInt("\nSelect item to buy (0-" + merchantItems.size() + "): ");

        if (choice > 0 && choice <= merchantItems.size()) {
            Item selectedItem = merchantItems.get(choice - 1);
            if (player.getInventory().getCoins() >= selectedItem.getValue()) {
                if (MenuView.showConfirmationMenu(
                        "buy " + selectedItem.getName() + " for " + selectedItem.getValue() + " gold")) {
                    // Use the actual trading service
                    boolean success = PlayerTradingUtility.buyItem(selectedItem.getName(), merchant, player);
                    if (success) {
                        System.out
                                .println(ConsoleColors.THEME_SUCCESS + "\nPurchase successful!" + ConsoleColors.RESET);
                    } else {
                        System.out.println(ConsoleColors.THEME_ERROR + "\nPurchase failed!" + ConsoleColors.RESET);
                    }
                }
            } else {
                System.out.println(ConsoleColors.THEME_ERROR + "\nNot enough gold!" + ConsoleColors.RESET);
            }
        }
        ConsoleView.pressEnterToContinue();
    }

    /**
     * Handles selling items to merchant using PlayerTradingUtility.
     */
    private static void handleSellTransaction(Player player, Merchant merchant) {
        GameView.clearPrint();
        System.out.println(ConsoleColors.THEME_BORDER + "\n=== SELL ITEMS ===" + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_TEXT + "Your gold: " + player.getInventory().getCoins() + ConsoleColors.RESET);

        List<Item> playerItems = player.getInventory().getItems();
        if (playerItems.isEmpty()) {
            System.out.println(ConsoleColors.THEME_WARNING + "\nYou have no items to sell!" + ConsoleColors.RESET);
            ConsoleView.pressEnterToContinue();
            return;
        }

        // Display items for sale
        for (int i = 0; i < playerItems.size(); i++) {
            Item item = playerItems.get(i);
            if (item.isSellable()) {
                System.out.printf(ConsoleColors.THEME_TEXT + "%d. %-20s | Value: %d gold | %s%n" + ConsoleColors.RESET,
                        i + 1,
                        item.getName(),
                        item.getValue() / 2, // Merchants typically buy at half price
                        item.getDescription());
            }
        }

        System.out.println(ConsoleColors.THEME_TEXT + "0. Back" + ConsoleColors.RESET);
        int choice = GameInputManager.readInt("\nSelect item to sell (0-" + playerItems.size() + "): ");

        if (choice > 0 && choice <= playerItems.size()) {
            Item selectedItem = playerItems.get(choice - 1);
            if (selectedItem.isSellable()) {
                if (MenuView.showConfirmationMenu(
                        "sell " + selectedItem.getName() + " for " + (selectedItem.getValue() / 2) + " gold")) {
                    // Use the actual trading service
                    boolean success = PlayerTradingUtility.sellItem(selectedItem.getName(), merchant, player);
                    if (success) {
                        System.out.println(
                                ConsoleColors.THEME_SUCCESS + "\nItem sold successfully!" + ConsoleColors.RESET);
                    } else {
                        System.out.println(ConsoleColors.THEME_ERROR + "\nSale failed!" + ConsoleColors.RESET);
                    }
                }
            } else {
                System.out.println(ConsoleColors.THEME_ERROR + "\nThis item cannot be sold!" + ConsoleColors.RESET);
            }
        }
        ConsoleView.pressEnterToContinue();
    }
}