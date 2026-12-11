package datamodel;

import datamodel.enums.KeyType;
import datamodel.enums.Rarity;

/**
 * Key item for unlocking doors and chests.
 *
 * @author [Giuseppe Maglione]
 */
public class Key extends Item {

    /**
     * Identifies what this key can open.
     */
    private KeyType canOpen;

    /**
     * Default constructor.
     */
    public Key() {
        super();
    }

    /**
     * Full constructor to initialize all attributes of the key.
     *
     * @param name        name of the key
     * @param description description of the key
     * @param rarity      rarity of the key
     * @param value       economic value in coins
     * @param sellable    true if it can be sold
     * @param throwable   true if it can be thrown
     * @param canOpenType what the key can open (KeyType)
     */
    public Key(String name, String description, Rarity rarity,
               Integer value, boolean sellable, boolean throwable,
               KeyType canOpenType) {
        super(name, description, rarity, value, sellable, throwable);
        this.canOpen = canOpenType;
    }
    /**
     * Returns what this key can open.
     *
     * @return KeyType identifying the element that can be opened with the key
     */
    public KeyType getCanOpen() {
        return canOpen;
    }

    /**
     * Sets what this key can open.
     *
     * @param canOpenType new KeyType of the openable element
     */
    public void setCanOpen(KeyType canOpenType) {
        this.canOpen = canOpenType;
    }
}
