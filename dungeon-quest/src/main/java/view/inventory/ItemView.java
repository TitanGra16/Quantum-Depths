package view.inventory;

import datamodel.Item;
import datamodel.Player;
import datamodel.Weapon;
import view.utils.ConsoleColors;
import java.util.List;

/**
 * View class for handling individual item display and interactions.
 * Provides detailed item viewing and action interfaces.
 */
public class ItemView {

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private ItemView() {
        // Utility class
    }

    /**
     * Displays detailed information about a specific item.
     *
     * @param item the item to display
     */
    public static void displayItemInfo(Item item) {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== ITEM INFORMATION ===" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_HIGHLIGHT + "Name: " + item.getName() + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "Description: " + item.getDescription() + ConsoleColors.RESET);

        // Use consolidated item type logic from InventoryView
        System.out.println(
                ConsoleColors.THEME_INFO + "Type: " + InventoryView.getItemTypeString(item) + ConsoleColors.RESET);

        // Display item-specific information
        if (item instanceof Weapon weapon) {
            System.out.println(ConsoleColors.THEME_ERROR + "Damage: " + weapon.getDamage() + ConsoleColors.RESET);
        }
        System.out.println(ConsoleColors.THEME_BORDER + "========================" + ConsoleColors.RESET);
    }

    /**
     * Shows the comparison between two items.
     *
     * @param item1 the first item to compare
     * @param item2 the second item to compare
     */
    public static void compareItems(Item item1, Item item2) {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== ITEM COMPARISON ===" + ConsoleColors.RESET);

        // First item
        System.out.println(ConsoleColors.THEME_HIGHLIGHT + "ITEM 1: " + item1.getName() + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "Description: " + item1.getDescription() + ConsoleColors.RESET);
        if (item1 instanceof Weapon weapon1) {
            System.out.println(ConsoleColors.THEME_ERROR + "Damage: " + weapon1.getDamage() + ConsoleColors.RESET);
        }

        System.out.println();

        // Second item
        System.out.println(ConsoleColors.THEME_HIGHLIGHT + "ITEM 2: " + item2.getName() + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "Description: " + item2.getDescription() + ConsoleColors.RESET);
        if (item2 instanceof Weapon weapon2) {
            System.out.println(ConsoleColors.THEME_ERROR + "Damage: " + weapon2.getDamage() + ConsoleColors.RESET);
        }

        // Comparison summary
        if (item1 instanceof Weapon w1 && item2 instanceof Weapon w2) {
            System.out.println(ConsoleColors.THEME_BORDER + "\nCOMPARISON:" + ConsoleColors.RESET);
            if (w1.getDamage() > w2.getDamage()) {
                System.out.println(
                        ConsoleColors.THEME_SUCCESS + item1.getName() + " deals more damage!" + ConsoleColors.RESET);
            } else if (w2.getDamage() > w1.getDamage()) {
                System.out.println(
                        ConsoleColors.THEME_SUCCESS + item2.getName() + " deals more damage!" + ConsoleColors.RESET);
            } else {
                System.out
                        .println(ConsoleColors.THEME_WARNING + "Both weapons have equal damage!" + ConsoleColors.RESET);
            }
        }

        System.out.println(ConsoleColors.THEME_BORDER + "=======================" + ConsoleColors.RESET);
    }

    /**
     * Shows the result of using an item.
     *
     * @param item    the item that was used
     * @param player  the player who used it
     * @param success whether the use was successful
     * @param message additional message about the result
     */
    public static void showItemUseResult(Item item, Player player, boolean success, String message) {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== ITEM USE RESULT ===" + ConsoleColors.RESET);

        if (success) {
            System.out.println(ConsoleColors.THEME_SUCCESS + "SUCCESS!" + ConsoleColors.RESET);
            System.out.println(
                    ConsoleColors.THEME_SUCCESS + player.getName() + " used " + item.getName() + ConsoleColors.RESET);
        } else {
            System.out.println(ConsoleColors.THEME_ERROR + "FAILED!" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.THEME_ERROR + "Could not use " + item.getName() + ConsoleColors.RESET);
        }

        if (message != null && !message.isEmpty()) {
            System.out.println(ConsoleColors.THEME_WARNING + message + ConsoleColors.RESET);
        }

        System.out.println(ConsoleColors.THEME_BORDER + "======================" + ConsoleColors.RESET);
    }

    /**
     * Displays a list of weapons with their damage values.
     *
     * @param weapons the list of weapons to display
     */
    public static void displayWeaponList(List<Weapon> weapons) {
        if (weapons.isEmpty()) {
            System.out.println(ConsoleColors.THEME_WARNING + "No weapons available." + ConsoleColors.RESET);
            return;
        }

        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== WEAPON LIST ===" + ConsoleColors.RESET);
        for (int i = 0; i < weapons.size(); i++) {
            Weapon weapon = weapons.get(i);
            System.out.println(ConsoleColors.THEME_TEXT + (i + 1) + ". " + weapon.getName() +
                    ConsoleColors.THEME_ERROR + " (Damage: " + weapon.getDamage() + ")" +
                    ConsoleColors.THEME_TEXT + " - " + weapon.getDescription() + ConsoleColors.RESET);
        }
        System.out.println(ConsoleColors.THEME_BORDER + "===================" + ConsoleColors.RESET);
    }

    /**
     * Shows the result of dropping an item.
     *
     * @param item   the item that was dropped
     * @param player the player who dropped it
     */
    public static void showItemDropResult(Item item, Player player) {
        System.out.println(ConsoleColors.THEME_HIGHLIGHT + "\n" + player.getName() + " dropped " +
                item.getName() + "!" + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_TEXT + "The item has been removed from your inventory." + ConsoleColors.RESET);
    }

    /**
     * Displays item crafting interface (placeholder for future implementation).
     */
    public static void showItemCraftingInterface() {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== ITEM CRAFTING ===" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_WARNING + "Item crafting is not yet implemented." + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_TEXT + "This feature will be available in a future update." + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_BORDER + "====================" + ConsoleColors.RESET);
    }

    /**
     * Shows help information about items.
     */
    public static void showItemHelp() {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== ITEM HELP ===" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "Items in Quantum Depths:" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_ERROR + "- Weapons: " + ConsoleColors.THEME_TEXT
                + "Equipment that increases your attack power" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_INFO + "- Items: " + ConsoleColors.THEME_TEXT
                + "Various useful objects and consumables" + ConsoleColors.RESET);
        System.out.println();
        System.out.println(ConsoleColors.THEME_WARNING + "Item Actions:" + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_TEXT + "- Examine: View detailed information about the item" + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_TEXT + "- Use: Activate the item's effect or equip it" + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_TEXT + "- Drop: Remove the item from your inventory" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_BORDER + "=================" + ConsoleColors.RESET);
    }
}
