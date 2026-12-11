package service;

/**
 * Exception thrown when an entity is unable to perform an attack.
 * This can occur when an entity is dead, has insufficient resources,
 * or other conditions prevent the attack from being executed.
 */
public class UnableToAttackException extends RuntimeException {
    /**
     * Full constructor to initialize the UnableToAttackException exception with all
     * parameters.
     *
     * @param message the message that occurs when exception is raised.
     */
    public UnableToAttackException(String message) {
        super(message);
    }
}
