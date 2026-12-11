package service;

/**
 * Exception raised if an entity is not generated properly.
 *
 * @author [Marco Marinanza]
 */
public class EntitySpawnException extends Exception {
    /**
     * Full constructor to initialize the EntitySpawnException exception with all
     * parameters.
     *
     * @param message the message that occurs when exception is raised.
     */
    public EntitySpawnException(String message) {
        super(message);
    }
}