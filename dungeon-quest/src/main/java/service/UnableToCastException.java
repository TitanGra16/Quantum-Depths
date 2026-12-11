package service;

/**
 * Exception thrown when an entity is unable to cast a spell
 *
 */
public class UnableToCastException extends RuntimeException {

    /**
     * Full constructor to initialize the UnableToCastException exception with all
     * parameters.
     *
     * @param message the message that occurs when exception is raised.
     */
    public UnableToCastException(String message) {
        super(message);
    }
}
