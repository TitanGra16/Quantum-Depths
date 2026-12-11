package service;

/**
 * Exception raised when an item is not found in the inventory.
 * This exception indicates that the specified item does not exist
 * in the player's inventory.
 *
 * @author [Daniplant]
 */
public class ItemNotFoundException extends RuntimeException {
    /**
     * Constructs a new ItemNotFoundException with the specified detail message.
     *
     * @param message the detail message
     */
    public ItemNotFoundException(String message) {
        super(message);
    }

}
