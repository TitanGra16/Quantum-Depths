package service;

/**
 * Exception thrown when a player or entity tries to exceed the maximum allowed
 * level.
 */
public class MaxLevelException extends Exception {
    /**
     * Full constructor to initialize the MaxLevelException with a message.
     *
     * @param message the message that occurs when the exception is raised.
     */
    public MaxLevelException(String message) {
        super(message);
    }

}
