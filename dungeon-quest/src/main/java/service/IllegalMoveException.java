package service;

/**
 * Exception raised when a player attempts to make an illegal move in the game.
 * This could be due to moving into somewere where it's impossible.
 * Maybe becayse the player is trying to move through a wall
 *
 * @author [Daniplant]
 */
public class IllegalMoveException extends Exception {
    /**
     * Full constructor to initialize the IllegalMove exception with all parameters.
     *
     * @param message the message that occurs when exception is raised.
     */
    public IllegalMoveException(String message) {
        super(message);
    }
}
