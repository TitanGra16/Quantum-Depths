package service.impl;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.Entity;
import datamodel.GameConstants;
import datamodel.Item;
import datamodel.Merchant;
import lombok.NonNull;
import service.AbstractEntityService;

/**
 * Service class responsible for managing merchant operations. Provides methods
 * for updating shop, removing items, reducing prices, giving discounts and
 * disappearing.
 *
 * @author [Marco Marinanza]
 */
public class MerchantServiceImpl extends AbstractEntityService {

    /**
     * Logger for the MerchantService class.
     */
    private static final Logger LOGGER = LogManager.getLogger(
            MerchantServiceImpl.class);

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private MerchantServiceImpl() {
        // Utility class should not be instantiated
    }

    /**
     * Updates the shop with the given merchant's inventory. Regenerates the
     * merchant's sellable items using the RandomizerService.
     *
     * @param merchant the merchant whose shop is to be updated
     * @return true if the shop was successfully updated, false otherwise.
     */
    public static boolean updateShop(@NonNull Merchant merchant) {
        try {
            // Generate a new merchant with fresh inventory
            Merchant newMerchant = RandomizerService.randomizeMerchant();

            // Update the existing merchant's sellable items
            merchant.setSellableItems(newMerchant.getSellableItems());

            LOGGER.info("Updated shop for merchant with {} new items",
                    merchant.getSellableItems().size());
            return true;

        } catch (Exception e) {
            LOGGER.error("Failed to update shop for merchant: {}",
                    e.getMessage());
            return false;
        }
    }

    /**
     * Removes an item from the merchant's inventory by name.
     *
     * @param itemName the name of the item to be removed
     * @param merchant the merchant whose inventory is to be modified
     * @return true if the item was successfully removed, false otherwise
     */
    public static boolean removeItem(@NonNull String itemName,
            @NonNull Merchant merchant) {
        if (merchant.getSellableItems() == null) {
            LOGGER.warn("Merchant has no sellable items to remove");
            return false;
        }

        List<Item> sellableItems = merchant.getSellableItems();
        Iterator<Item> iterator = sellableItems.iterator();

        while (iterator.hasNext()) {
            Item item = iterator.next();
            if (item.getName().equalsIgnoreCase(itemName)) {
                iterator.remove();
                LOGGER.info("Removed item '{}' from merchant's shop", itemName);
                return true;
            }
        }

        LOGGER.warn("Item '{}' not found in merchant's shop", itemName);
        return false;
    }

    /**
     * Reduces prices of all items in the merchant's shop by a percentage.
     *
     * @param merchant   the merchant whose prices are to be reduced
     * @param percentage the percentage by which to reduce prices (0.0 to 1.0)
     * @return true if prices were successfully reduced, false otherwise
     */
    public static boolean reducePrices(@NonNull Merchant merchant,
            float percentage) {
        // Validate percentage
        if (percentage < GameConstants.MIN_DISCOUNT_PERCENTAGE
                || percentage > GameConstants.MAX_DISCOUNT_PERCENTAGE) {
            LOGGER.error("Invalid discount percentage: {}. Must be between {} and {}",
                    percentage, GameConstants.MIN_DISCOUNT_PERCENTAGE, GameConstants.MAX_DISCOUNT_PERCENTAGE);
            return false;
        }

        if (merchant.getSellableItems() == null
                || merchant.getSellableItems().isEmpty()) {
            LOGGER.warn("Merchant has no items to discount");
            return false;
        }

        int itemsDiscounted = 0;

        for (Item item : merchant.getSellableItems()) {
            if (applyDiscount(item, percentage)) {
                itemsDiscounted++;
            }
        }

        LOGGER.info("Reduced prices by {}% for {} items",
                percentage * 100, itemsDiscounted);
        return true;
    }

    /**
     * Gives a special discount on a specific item.
     *
     * @param itemName the name of the item to discount
     * @param merchant the merchant whose item is to be discounted
     * @return true if the discount was successfully applied, false otherwise
     */
    public static boolean giveSpecialDiscountOf(@NonNull String itemName,
            @NonNull Merchant merchant) {
        if (merchant.getSellableItems() == null) {
            LOGGER.warn("Merchant has no sellable items for special discount");
            return false;
        }

        for (Item item : merchant.getSellableItems()) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                if (applyDiscount(item, GameConstants.SPECIAL_DISCOUNT_PERCENTAGE)) {
                    LOGGER.info("Applied special {}% discount to '{}'",
                            GameConstants.SPECIAL_DISCOUNT_PERCENTAGE * 100, itemName);
                    return true;
                }
                return false;
            }
        }

        LOGGER.warn("Item '{}' not found for special discount", itemName);
        return false;
    }

    // Central discount helper (ensures min 1 coin and logs at debug level)
    private static boolean applyDiscount(@NonNull Item item, float percentage) {
        int oldValue = item.getValue();
        int newValue = Math.max(1, (int) (oldValue * (1.0f - percentage)));
        if (newValue == oldValue) {
            return false;
        }
        item.setValue(newValue);
        LOGGER.debug("Discount {}% -> '{}' {} -> {}", percentage * 100, item.getName(), oldValue, newValue);
        return true;
    }

    /**
     * Makes the merchant disappear by clearing their inventory and dialogues.
     *
     * @param merchant the merchant to make disappear
     * @return true if the merchant successfully disappeared, false otherwise
     */
    public static boolean disappear(@NonNull Merchant merchant) {
        try {
            // Clear the merchant's sellable items
            if (merchant.getSellableItems() != null) {
                int itemCount = merchant.getSellableItems().size();
                merchant.setSellableItems(new ArrayList<>());
                LOGGER.info("Cleared {} items from disappearing merchant",
                        itemCount);
            }

            // Clear the merchant's dialogues (optional)
            if (merchant.getDialogues() != null) {
                int dialogueCount = merchant.getDialogues().size();
                merchant.getDialogues().clear();
                LOGGER.info("Cleared {} dialogues from disappearing merchant",
                        dialogueCount);
            }

            LOGGER.info("Merchant has disappeared successfully");
            return true;

        } catch (Exception e) {
            LOGGER.error("Failed to make merchant disappear: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public void revive(@NonNull Entity entity) {
        reviveTo(entity, GameConstants.MAX_MERCHANT_HEALTH);
    }
}
