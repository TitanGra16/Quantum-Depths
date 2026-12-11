package datamodel;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import datamodel.enums.EntityStatusEffect;

/**
 * Merchant entity with sellable items and dialogues.
 *
 * @author [Giuseppe Maglione]
 */
public class Merchant extends Entity {

    /**
     * List of items that the merchant can sell.
     */
    private List<Item> sellableItems;
    /**
     * Set of available dialogues for the merchant.
     */
    private Set<String> dialogues;

    /**
     * Default constructor. Initializes a merchant with default inventory and
     * position, and empty lists for sellable items and dialogues.
     */
    public Merchant() {
        super();
        this.sellableItems = new ArrayList<>();
        this.dialogues = new HashSet<>();
    }

    /**
     * Full constructor to create a merchant with base attributes.
     *
     * @param name         the name of the merchant
     * @param health       the health points of the merchant
     * @param race         the race of the merchant
     * @param position     the position of the merchant
     * @param initiative   initiative value (if needed for interactions)
     * @param inventory    the inventory of the merchant
     * @param statusEffect the status effect applied to the merchant
     */
    public Merchant(final String name, int health, String race,
                    Point position, int initiative, Inventory inventory,
                    EntityStatusEffect statusEffect) {
        // A merchant doesn't have any kind of status effect or status effect duration,
        // so we pass null for statusEffect parameter.
        super(name, health, race, position, initiative, inventory, null, null);
        this.sellableItems = new ArrayList<>();
        this.dialogues = new HashSet<>();
    }

    /**
     * Gets the list of items the merchant can sell.
     *
     * @return list of items available for sale
     */
    public List<Item> getSellableItems() {
        return sellableItems;
    }

    /**
     * Sets the list of items the merchant can sell.
     *
     * @param itemsToSell new list of items to sell
     */
    public void setSellableItems(List<Item> itemsToSell) {
        this.sellableItems = itemsToSell;
    }

    /**
     * Gets the dialogues associated with the merchant.
     *
     * @return set of strings representing dialogues
     */
    public Set<String> getDialogues() {
        return dialogues;
    }

    /**
     * Sets the dialogues for the merchant.
     *
     * @param merchantDialogues new set of dialogues
     */
    public void setDialogues(Set<String> merchantDialogues) {
        this.dialogues = merchantDialogues;
    }
}
