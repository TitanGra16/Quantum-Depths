package service.utils;

import java.util.Comparator;

import datamodel.Item;
import datamodel.ConsumableItem;
import datamodel.Player;
import datamodel.Weapon;
import service.ItemService;
import service.impl.InventoryService;
import service.impl.PlayerServiceImpl;
import view.game.GameView;
import view.inventory.InventoryView;
import view.turn.TurnView;
import view.utils.ConsoleColors;
import view.utils.GameInputManager;
import view.ConsoleView;

/**
 * Utility class for managing player inventory actions outside of combat.
 * Eliminates duplicated inventory management loops in GameManager and
 * TurnService.
 */
public final class InventoryManagementUtility {
    private InventoryManagementUtility() {
    }

    /**
     * Uses or equips an item chosen by the player.
     * 
     * @param player the player managing inventory
     */
    public static void useOrEquip(Player player) {
        var items = player.getInventory().getItems();
        if (items.isEmpty()) {
            InventoryView.showNoItemsMessage();
            return;
        }
        InventoryView.showUseEquipHeader();
        InventoryView.showNumberedItemList(player);
        int choice = GameInputManager.readInt("-> Item (1-" + items.size() + ", 0=Cancel): ", 0, items.size());
        if (choice == 0) {
            InventoryView.showItemUsageCancelled();
            return;
        }
        Item item = items.get(choice - 1);
        boolean success;
        try {
            if (item instanceof Weapon weapon) {
                success = PlayerEquipUtility.equipWeapon(weapon, player);
                InventoryView.showItemEquipResult(item.getName(), success);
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
                if (success && ItemService.isConsumable(item)) {
                    if (afterUses >= 0 && afterUses > 0 && afterUses != beforeUses) {
                        InventoryView.showRemainingUses(afterUses);
                    } else if (afterUses <= 0) {
                        InventoryView.showItemDepleted();
                    }
                }
                if (success)
                    TurnView.showActionAnimation("USE", 3, 100);
            }
        } catch (Exception e) {
            System.out.println(ConsoleColors.RED + "Use/equip failed: " + e.getMessage() + ConsoleColors.RESET);
        }
    }

    /**
     * Drops a selected item from the player's inventory.
     * 
     * @param player the player managing inventory
     */
    public static void dropItem(Player player) {
        var items = player.getInventory().getItems();
        if (items.isEmpty()) {
            InventoryView.showNoItemsMessage();
            return;
        }
        InventoryView.showDropHeader();
        InventoryView.showNumberedItemList(player);
        int choice = GameInputManager.readInt("-> Drop (1-" + items.size() + ", 0=Cancel): ", 0, items.size());
        if (choice == 0) {
            InventoryView.showItemUsageCancelled();
            return;
        }
        Item item = items.get(choice - 1);
        try {
            InventoryService.removeItem(player.getInventory(), item);
            InventoryView.showItemDropped(item.getName());
        } catch (Exception e) {
            System.out.println(ConsoleColors.RED + "Drop error: " + e.getMessage() + ConsoleColors.RESET);
        }
    }

    /**
     * Organizes player's items alphabetically.
     * 
     * @param player the player managing inventory
     */
    public static void organize(Player player) {
        var items = player.getInventory().getItems();
        if (items.isEmpty()) {
            InventoryView.showNoItemsMessage();
            return;
        }
    items.sort(Comparator.comparing(Item::getName, String.CASE_INSENSITIVE_ORDER));
        InventoryView.displayInventory(player);
        InventoryView.showInventoryOrganized();
    }

    /**
     * Shows detailed information for a selected item.
     * 
     * @param player the player managing inventory
     */
    public static void inspect(Player player) {
        var items = player.getInventory().getItems();
        if (items.isEmpty()) {
            InventoryView.showNoItemsMessage();
            return;
        }
        InventoryView.showInspectHeader();
        InventoryView.showNumberedItemList(player);
        int choice = GameInputManager.readInt("-> Inspect (1-" + items.size() + ", 0=Cancel): ", 0, items.size());
        if (choice == 0) {
            InventoryView.showItemUsageCancelled();
            return;
        }
        Item item = items.get(choice - 1);
        InventoryView.displayItemDetails(item);
    }

    /**
     * Unified interactive inventory management loop (outside combat).
     * Eliminates duplicated while-loops in GameManager and TurnService.
     */
    /**
     * Interactive inventory management loop (outside combat).
     * 
     * @param player the player managing inventory
     */
    public static void manageInteractive(Player player) {
        boolean managing = true;
        while (managing) {
            int choice = InventoryView.showInventoryManagementMenu();
            switch (choice) {
                case 0 -> managing = false; // End turn
                case 1 -> InventoryView.displayInventory(player);
                case 2 -> useOrEquip(player);
                case 3 -> dropItem(player);
                case 4 -> organize(player);
                case 5 -> inspect(player);
                case 6 -> managing = false; // Back
                default -> System.out.println(ConsoleColors.RED + "Invalid choice" + ConsoleColors.RESET);
            }
            if (managing && choice != 0) {
                ConsoleView.pressEnterToContinue();
                try {
                    GameView.clearPrint();
                } catch (Exception ignored) {
                }
            }
        }
    }
}
