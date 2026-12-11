package service;

/**
 * Exception raised when an entity is dead and an operation is attempted that
 * requires it to be alive.
 */
public class DeadEntityException extends Exception {
    /**
     * Constructs a new DeadEntityException with the specified detail message.
     *
     * @param message the detail message
     */
    public DeadEntityException(String message) {
        super(message);
    }

}
