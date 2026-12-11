package service.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.GameConstants;
import datamodel.Item;
import datamodel.Merchant;
import datamodel.Player;
import lombok.NonNull;
import service.FullInventoryException;
import service.ItemNotFoundException;
import service.impl.DialogueService;
import service.impl.InventoryService;

/**
 * Service class responsible for managing player trading interactions with
 * merchants.
 * Handles buying, selling, dialogue interactions, and trade calculations.
 *
 * @author [Giuseppe Maglione]
 */

public class PlayerTradingUtility {

    /**
     * Logger for the PlayerTradingService class.
     */
    private static final Logger LOGGER = LogManager.getLogger(PlayerTradingUtility.class);

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private PlayerTradingUtility() {
        // Utility class should not be instantiated
    }

    /**
     * Allows a player to buy an item from a merchant's shop.
     *
     * @param itemName the name of the item to buy
     * @param seller   the merchant selling the item
     * @param buyer    the player buying the item
     * @return true if the transaction was successful, false otherwise
     */
    public static boolean buyItem(@NonNull String itemName, @NonNull Merchant seller, @NonNull Player buyer) {
        LOGGER.debug("Player {} attempting to buy {} from merchant {}",
                buyer.getName(), itemName, seller.getName());

        if (PlayerEquipUtility.isPlayerDeadWithLogging(buyer, "buy items", LOGGER)) {
            return false;
        }

        Item item = null;
        for (Item merchantItem : seller.getSellableItems()) {
            if (merchantItem.getName().equalsIgnoreCase(itemName)) {
                item = merchantItem;
                break;
            }
        }

        if (item == null) {
            LOGGER.warn("Merchant {} does not have item {} for sale.", seller.getName(), itemName);
            return false;
        }

        if (!item.isSellable()) {
            LOGGER.warn("Item {} is not sellable.", itemName);
            return false;
        }

        int sellingPrice = item.getValue();

        if (buyer.getInventory().getCoins() < sellingPrice) {
            LOGGER.warn("Player {} has insufficient funds. Required: {}, Available: {}",
                    buyer.getName(), sellingPrice, buyer.getInventory().getCoins());
            return false;
        }

        if (InventoryService.isFull(buyer.getInventory())) {
            LOGGER.warn("Player {}'s inventory is full. Cannot buy more items.", buyer.getName());
            return false;
        }

        try {
            InventoryService.addItem(buyer.getInventory(), item);
        } catch (FullInventoryException e) {
            LOGGER.warn("Player {}'s inventory became full while buying item {}.", buyer.getName(), itemName);
            return false;
        }

        buyer.getInventory().setCoins(buyer.getInventory().getCoins() - sellingPrice);
        seller.getSellableItems().remove(item);

        LOGGER.info("Player {} bought {} from merchant {} for {} coins.",
                buyer.getName(), itemName, seller.getName(), sellingPrice);
        return true;

    }

    /**
     * Allows a player to sell an item to a merchant.
     *
     * @param itemName the name of the item to sell
     * @param buyer    the merchant buying the item
     * @param seller   the player selling the item
     * @return true if the transaction was successful, false otherwise
     */
    public static boolean sellItem(@NonNull String itemName, @NonNull Merchant buyer, @NonNull Player seller) {
        LOGGER.debug("Player {} attempting to sell {} to merchant {}",
                seller.getName(), itemName, buyer.getName());

        if (PlayerEquipUtility.isPlayerDeadWithLogging(seller, "sell items", LOGGER)) {
            return false;
        }

        Item itemToSell;
        try {
            itemToSell = InventoryService.getItemByName(seller.getInventory(), itemName);
        } catch (ItemNotFoundException e) {
            LOGGER.warn("Player {} does not have item {} to sell: {}", seller.getName(), itemName, e.getMessage());
            return false;
        }

        if (!itemToSell.isSellable()) {
            LOGGER.warn("Item {} cannot be sold.", itemName);
            return false;
        }

        int buyingPrice = (int) Math.floor(itemToSell.getValue() * 0.6);

        if (buyer.getSellableItems().size() >= GameConstants.MAX_MERCHANT_ITEMS) {
            LOGGER.warn("Merchant {}'s shop is full. Cannot buy more items.", buyer.getName());
            return false;
        }

        buyer.getSellableItems().add(itemToSell);
        InventoryService.removeItem(seller.getInventory(), itemToSell);
        seller.getInventory().setCoins(seller.getInventory().getCoins() + buyingPrice);

        LOGGER.info("Player {} sold {} to merchant {} for {} coins.",
                seller.getName(), itemName, buyer.getName(), buyingPrice);
        return true;
    }

    /**
     * Initiates dialogue interaction between player and merchant.
     *
     * @param merchant the merchant to talk to
     * @param player   the player initiating dialogue
     * @return true if dialogue interaction was successful, false otherwise
     */
    public static boolean talkTo(@NonNull Merchant merchant, @NonNull Player player) {
        LOGGER.debug("Player {} talking to merchant {}", player.getName(), merchant.getName());

        if (PlayerEquipUtility.isPlayerDeadWithLogging(player, "talk to merchants", LOGGER)) {
            return false;
        }

        String dialogue = DialogueService.talkTo(merchant);

        if (dialogue != null && !dialogue.isEmpty()) {
            LOGGER.info("Merchant {} says to {}: \"{}\"", merchant.getName(), player.getName(), dialogue);
            return true;
        } else {
            LOGGER.warn("No dialogue available for merchant {}", merchant.getName());
            return false;
        }
    }

    /**
     * Gets a list of items that the player can afford from the merchant's shop.
     *
     * @param merchant the merchant whose items to check
     * @param player   the player checking affordability
     * @return list of affordable items, empty list if none or error
     */
    public static List<Item> getAffordableItems(@NonNull Merchant merchant, @NonNull Player player) {
        LOGGER.debug("Getting affordable items for player {} from merchant {}",
                player.getName(), merchant.getName());

        try {
            int playerCoins = player.getInventory().getCoins();

            List<Item> affordableItems = merchant.getSellableItems().stream()
                    .filter(Item::isSellable)
                    .filter(item -> item.getValue() <= playerCoins)
                    .collect(Collectors.toList());

            LOGGER.debug("Player {} can afford {} out of {} items from merchant {}",
                    player.getName(), affordableItems.size(),
                    merchant.getSellableItems().size(), merchant.getName());

            return affordableItems;

        } catch (Exception e) {
            LOGGER.error("Error getting affordable items: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
}