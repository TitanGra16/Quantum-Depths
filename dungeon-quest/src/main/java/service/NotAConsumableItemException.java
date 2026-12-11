package service;

/**
 * Exception thrown when an item is not consumable.
 * This exception is used to indicate that an operation
 * requiring a consumable item was attempted on a non-consumable item.
 *
 */
public class NotAConsumableItemException extends Exception {

    /**
     * Constructs a NotAConsumableItem exception with a custom message.
     *
     * @param message the detail message
     */
    public NotAConsumableItemException(String message) {
        super(message);
    }
}
