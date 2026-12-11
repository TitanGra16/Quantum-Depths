package datamodel;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity inventory containing items and coins.
 *
 * @author [Giuseppe Maglione]
 */
public class Inventory {

    /**
     * Default inventory capacity.
     */
    private static final int DEFAULT_CAPACITY = 5;

    /**
     * List of items currently contained in the inventory.
     */
    private List<Item> items;
    /**
     * Maximum number of items that can be carried.
     */
    private Integer capacity;
    /**
     * Number of coins owned by the entity.
     */
    private Integer coins;

    /**
     * Default constructor.
     * Creates an inventory with default capacity of 5 items and 0 coins.
     */
    public Inventory() {
        this.items = new ArrayList<>();
        this.capacity = DEFAULT_CAPACITY;
        this.coins = 0;
    }

    /**
     * Constructor that allows specifying the maximum capacity of the inventory.
     *
     * @param maxCapacity maximum number of items
     */
    public Inventory(final Integer maxCapacity) {
        this.items = new ArrayList<>();
        this.capacity = maxCapacity;
        this.coins = 0;
    }

    /**
     * Returns the list of items in the inventory.
     *
     * @return list of Item objects
     */
    public List<Item> getItems() {
        return items;
    }

    /**
     * Sets a new list of items for the inventory.
     *
     * @param newItems new list of items to contain
     */
    public void setItems(final List<Item> newItems) {
        this.items = newItems;
    }

    /**
     * Returns the maximum capacity of the inventory.
     *
     * @return maximum number of items that can be carried
     */
    public Integer getCapacity() {
        return capacity;
    }

    /**
     * Sets the maximum capacity of the inventory.
     *
     * @param newCapacity new maximum capacity
     */
    public void setCapacity(final Integer newCapacity) {
        this.capacity = newCapacity;
    }

    /**
     * Returns the number of coins owned.
     *
     * @return current amount of coins
     */
    public Integer getCoins() {
        return coins;
    }

    /**
     * Sets the number of coins owned.
     *
     * @param newCoins new amount of coins
     */
    public void setCoins(final Integer newCoins) {
        this.coins = newCoins;
    }
}
