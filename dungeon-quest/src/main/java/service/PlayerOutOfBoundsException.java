package service;

/**
 * Exception raised if the player exceeds the map limits.
 *
 * @author [Marco Marinanza]
 */
public class PlayerOutOfBoundsException extends Exception {

    /**
     * Full constructor to initialize the PlayerOutOfBounds exception with all
     * parameters.
     *
     * @param message the message that occurs when exception is raised.
     */
    public PlayerOutOfBoundsException(String message) {
        super(message);
    }
}
