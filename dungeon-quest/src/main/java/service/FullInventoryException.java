package service;

/**
 * Exception raised when a player attempts to add an item to a full inventory.
 * This exception indicates that the inventory has reached its maximum capacity.
 *
 * @author [Daniplant]
 */
public class FullInventoryException extends Exception {
    /**
     * Constructs a new FullInventoryException with the specified detail message.
     *
     * @param message the detail message
     */
    public FullInventoryException(String message) {
        super(message);
    }

}
