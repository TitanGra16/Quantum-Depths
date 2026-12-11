package service.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.Chest;
import datamodel.Item;
import datamodel.Key;
import datamodel.Player;
import datamodel.enums.KeyType;
import lombok.NonNull;
import service.DeadEntityException;
import service.FullInventoryException;
import service.ItemNotFoundException;

/**
 * Service for chest operations.
 *
 * @author Marco Marinanza
 */

public class ChestService {

    private static final Logger LOGGER = LogManager.getLogger(ChestService.class);

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private ChestService() {
        // Utility class
    }

    /**
     * Opens a chest using a key from player's inventory.
     *
     * @param chest  the chest to open
     * @param player the player attempting to open
     * @return true if opened successfully, false if already open
     * @throws DeadEntityException if player is dead
     */
    public static boolean openChest(@NonNull Chest chest, @NonNull Player player) throws DeadEntityException {
        // Check if player is alive
        if (player.getHealth() <= 0) {
            LOGGER.warn("Player is dead and cannot open the chest.");
            throw new DeadEntityException("Player is dead and cannot open the chest.");
        }

        // Check if the chest is already open
        if (!chest.isLocked()) {
            LOGGER.warn("Chest is already open.");
            return false;
        }

        // Searches for a specific key in the player's inventory
        for (Item item : player.getInventory().getItems()) {

            // Opens the chest and removes the key from the inventory.
            if (item instanceof Key && ((Key) item).getCanOpen().equals(KeyType.CHEST)) {
                LOGGER.info("Player {} successfully opened the chest. {} has been removed from the inventory.",
                        player.getName(), item.getName());
                chest.setLocked(false);
                InventoryService.removeItem(player.getInventory(), item);
            }

            // The player doesn't have the required key.
            else {
                LOGGER.info("Player {} doesn't have the required key to open the chest.", player.getName());
            }
        }
        return true;
    }

    /**
     * Transfers all chest contents to player's inventory.
     *
     * @param source      the chest to take from
     * @param destination the player receiving items
     * @return true if transfer successful
     * @throws FullInventoryException if inventory is full
     * @throws ItemNotFoundException  if chest is empty
     * @throws DeadEntityException    if player is dead
     */
    public static boolean getContent(@NonNull Chest source, @NonNull Player destination)
            throws FullInventoryException, ItemNotFoundException, DeadEntityException {

        int x = 0;

        // Check if the player is dead
        if (destination.getHealth() <= 0) {
            LOGGER.warn("Player is dead and cannot take items from the chest.");
            throw new DeadEntityException("Player is dead and cannot take items from the chest.");
        }
        // Check if the source chest is empty
        if (InventoryService.isEmpty(source.getContent())) {
            LOGGER.warn("Chest inventory is empty, cannot take item.");
            throw new ItemNotFoundException("Chest inventory is empty, cannot take item.");
        }

        // The player takes the coins from the chest
        int coins = source.getContent().getCoins();
        destination.getInventory().setCoins(destination.getInventory().getCoins() + coins);
        source.getContent().setCoins(0); // Clear coins from the source chest

        for (Item item : source.getContent().getItems()) {
            if (InventoryService.isFull(destination.getInventory())) {
                LOGGER.warn("Player inventory is full, cannot add item.");
                throw new FullInventoryException("Player inventory is full, cannot add item: " + item.getName());
            }

            // Add the item to the destination inventory
            InventoryService.addItem(destination.getInventory(), item);

            // Remove the item from the source inventory
            InventoryService.removeItem(source.getContent(), item);
            LOGGER.info("Player {} has taken item {} from chest.", destination.getName(), item.getName());
            x++;
        }
        LOGGER.info("Player {} has taken a total of {} items.", destination.getName(), x);
        return true;
    }
}
