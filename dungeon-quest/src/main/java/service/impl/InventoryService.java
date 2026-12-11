package service.impl;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.Inventory;
import datamodel.Item;
import datamodel.enums.Rarity;
import lombok.NonNull;
import service.FullInventoryException;
import service.ItemNotFoundException;
import service.ItemService;

/**
 * Service for managing inventory operations.
 *
 * @author [Giuseppe Maglione]
 */
public class InventoryService {

    /**
     * Private constructor.
     */
    private InventoryService() {
    }

    /**
     * Logger for the InventoryService class.
     */
    private static final Logger LOGGER = LogManager.getLogger(InventoryService.class);

    /**
     * Adds an item to the inventory.
     *
     * @param inventory the inventory to add to
     * @param item      the item to add
     * @throws FullInventoryException if inventory is full
     */
    public static void addItem(@NonNull Inventory inventory, @NonNull Item item) throws FullInventoryException {

        if (isFull(inventory)) {
            throw new FullInventoryException("Inventory is full");
        }

        inventory.getItems().add(item);

        LOGGER.info("Item {} has been added to the inventory.", item.getName());
    }

    /**
     * Takes an item from the source inventory and adds it to the destination
     * inventory.
     *
     * @param destination the inventory to add the item to
     * @param source      the inventory to take the item from
     * @param item        the item to take
     * @throws ItemNotFoundException  if the item is not found in the source
     *                                inventory
     * @throws FullInventoryException if the destination inventory is full
     */
    public static void takeItemFrom(@NonNull Inventory destination, @NonNull Inventory source, @NonNull Item item)
            throws ItemNotFoundException, FullInventoryException {
        if (isEmpty(source)) {
            LOGGER.warn("Source inventory is empty, cannot take item.");
            throw new ItemNotFoundException("Source inventory is empty, cannot take item: " + item.getName());
        }

        if (isFull(destination)) {
            LOGGER.warn("Destination inventory is full, cannot add item.");
            throw new FullInventoryException("Destination inventory is full, cannot add item: " + item.getName());
        }

        if (!source.getItems().remove(item)) {
            LOGGER.warn("Item {} was not found in the source inventory.", item.getName());
            throw new ItemNotFoundException("Item not found in the source inventory: " + item.getName());
        }

        addItem(destination, item);
        removeItem(source, item);

        LOGGER.info("Item {} has been taken from source and added to destination inventory.", item.getName());
    }

    /**
     * Removes an item from the specified inventory.
     *
     * @param inventory the inventory to remove the item from
     * @param item      the item to remove
     * @throws ItemNotFoundException if the item is not found in the inventory
     *                               not found
     */
    public static void removeItem(@NonNull Inventory inventory, @NonNull Item item) throws ItemNotFoundException {
        if (isEmpty(inventory)) {
            LOGGER.warn("Inventory is empty, cannot remove item.");
            throw new ItemNotFoundException("Inventory is empty, cannot remove item: " + item.getName());
        }

        if (!inventory.getItems().remove(item)) {
            LOGGER.warn("Item {} was not found in the inventory.", item.getName());
            throw new ItemNotFoundException("Item not found in the inventory: " + item.getName());
        }
        LOGGER.info("Item {} has been removed from the inventory.", item.getName());

    }

    /**
     * Checks if the inventory has reached its maximum capacity.
     *
     * @param inventory the inventory to check
     * @return true if the inventory is at full capacity, false otherwise
     */
    @NonNull
    public static boolean isFull(@NonNull Inventory inventory) {
        return inventory.getItems().size() >= inventory.getCapacity();
    }

    /**
     * Checks if the inventory is empty (contains no items).
     *
     * @param inventory the inventory to check
     * @return true if the inventory contains no items, false otherwise
     */
    public static boolean isEmpty(@NonNull Inventory inventory) {
        return inventory.getItems().isEmpty();
    }

    /**
     * Counts the number of occurrences of a specific item in the inventory.
     *
     * @param inventory the inventory to search in
     * @param item      the item to count
     * @return the number of times the item appears in the inventory
     */
    public static Integer getItemCount(@NonNull Inventory inventory, @NonNull Item item) {

        List<Item> items = inventory.getItems();

        return items.stream()
                .filter(invItem -> invItem.equals(item))
                .collect(Collectors.toList())
                .size();
    }

    /**
     * Gets an item by name from the inventory.
     *
     * @param inventory the inventory to search
     * @param name      the name of the item
     * @return the item with the specified name
     * @throws ItemNotFoundException if the item is not found
     */
    public static Item getItemByName(@NonNull Inventory inventory, @NonNull String name) throws ItemNotFoundException {
        Item itemFound = inventory.getItems()
                .stream()
                .filter(item -> item.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);

        if (itemFound == null) {
            LOGGER.warn("Item with name '{}' not found in the inventory.", name);
            throw new ItemNotFoundException("Item with name '" + name + "' not found in the inventory.");
        }

        return itemFound;

    }

    /**
     * Counts how many duplicate instances of a specific item exist in the
     * inventory.
     *
     * @param inventory the inventory to search in
     * @param item      the item to count duplicates for
     * @return the number of duplicate found
     */
    public Integer containsDuplicatesOf(@NonNull Inventory inventory, @NonNull Item item) {
        return getItemCount(inventory, item);
    }

    /**
     * Generates a string representation of all items in the inventory.
     *
     * @param inventory the inventory to display
     * @return a formatted string showing all items in the inventory
     */
    public static String showInventory(@NonNull Inventory inventory) {
        if (isEmpty(inventory)) {
            return "Inventory is empty.";
        }

        StringBuilder sb = new StringBuilder();

        inventory.getItems().forEach(item -> {
            sb.append(ItemService.inspect(item))
                    .append("\n");
        });
        return sb.toString();
    }

    /**
     * Retrieves the first item of the specified rarity from the inventory.
     *
     * @param inventory  the inventory to search in
     * @param rarityType the rarity type to search for
     * @return the first item found with the specified rarity, or null if not
     *         found
     * @throws ItemNotFoundException if the item is not found
     */
    public static Item getItemByRarity(@NonNull Inventory inventory, @NonNull Rarity rarityType)
            throws ItemNotFoundException {
        Item result = inventory.getItems().stream()
                .filter(item -> item.getRarity().equals(rarityType))
                .findFirst()
                .orElse(null);

        if (result == null) {
            LOGGER.warn("No item with rarity '{}' found in the inventory.", rarityType);
            throw new ItemNotFoundException("No item with rarity '" + rarityType + "' found in the inventory.");
        }

        return result;
    }

    /**
     * Retrieves all items of the specified rarity from the inventory.
     * If no items of the given rarity are found, returns an empty list (does not
     * throw an exception).
     *
     * @param inventory  the inventory to search in
     * @param rarityType the rarity type to search for
     * @return a list containing all items with the specified rarity, or an empty
     *         list if none are found
     */
    public static List<Item> getItemsByRarity(@NonNull Inventory inventory, @NonNull Rarity rarityType) {
        List<Item> result = inventory.getItems().stream()
                .filter(item -> item.getRarity().equals(rarityType))
                .collect(Collectors.toList());
        return result;
    }

    /**
     * Retrieves all items in the inventory.
     *
     * @param inventory the inventory to search in
     * @param filter    a filter to apply to the items
     * @return a list containing all items in the inventory
     */
    public static List<Item> getItems(@NonNull Inventory inventory, Predicate<Item> filter) {
        return inventory.getItems().stream()
                .filter(filter)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves an item by its index from the inventory.
     *
     * @param inventory the inventory to search in
     * @param index     the index of the item to retrieve
     * @return the item at the specified index
     * @throws ItemNotFoundException if the item at the specified index is not
     *                               found
     */
    public static Item getItemByIndex(@NonNull Inventory inventory, @NonNull Integer index)
            throws ItemNotFoundException {
        if (index < 0 || index >= inventory.getItems().size()) {
            LOGGER.warn("Item at index {} not found in the inventory.", index);
            throw new ItemNotFoundException("Item at index " + index + " not found in the inventory.");
        }
        return inventory.getItems().get(index);
    }

    /**
     * Removes an item from the inventory by its index.
     *
     * @param inventory the inventory to remove the item from
     * @param index     the index of the item to remove
     * @throws ItemNotFoundException if the item at the specified index is not
     *                               found
     */
    public static void removeItemByIndex(@NonNull Inventory inventory, @NonNull Integer index)
            throws ItemNotFoundException {
        Item itemToRemove = getItemByIndex(inventory, index);
        removeItem(inventory, itemToRemove);
    }

    /**
     * Removes all items of a specific rarity from the inventory.
     *
     * @param inventory  the inventory to remove items from
     * @param rarityType the rarity type of items to remove
     */
    public static void removeItemsByRarity(@NonNull Inventory inventory, @NonNull Rarity rarityType) {
        List<Item> itemsToRemove = getItemsByRarity(inventory, rarityType);
        itemsToRemove.forEach(item -> {
            if (item.getRarity().equals(rarityType)) {
                removeItem(inventory, item);
            }
        });
    }

    /**
     * Removes an item from the inventory by its name.
     *
     * @param inventory the inventory to remove the item from
     * @param itemName  the name of the item to remove
     * @throws ItemNotFoundException if the item with the specified name is not
     *                               found
     */
    public static void removeItemByName(@NonNull Inventory inventory, @NonNull String itemName)
            throws ItemNotFoundException {
        Item itemToRemove = getItemByName(inventory, itemName);
        removeItem(inventory, itemToRemove);
    }

    /**
     * Checks if the inventory contains a specific item and logs the result.
     *
     * @param inventory the inventory to check
     * @param item      the item to check for
     * @return true if the inventory contains the item, false otherwise
     */
    public static boolean contains(@NonNull Inventory inventory, @NonNull Item item) {
        if (getItemCount(inventory, item) > 0) {
            LOGGER.info("Inventory contains {} instances of item: {}", getItemCount(inventory, item), item.getName());
            return true;
        } else {
            LOGGER.info("Inventory does not contain the item: {}", item.getName());
            return false;
        }
    }

}
