package service;

/**
 * Exception thrown when a player or entity does not have enough experience to
 * perform an action.
 */
public class NotEnoughExperienceException extends Exception {
    /**
     * Full constructor to initialize the NotEnoughExperience exception with a
     * message.
     *
     * @param message the message that occurs when the exception is raised.
     */
    public NotEnoughExperienceException(String message) {
        super(message);
    }

}
