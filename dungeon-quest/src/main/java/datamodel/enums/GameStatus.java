package datamodel.enums;

/**
 * Game status states.
 *
 * @author [Giuseppe Maglione]
 */
public enum GameStatus {
    /**
     * Game is in the main menu state.
     */
    MENU("The game is in the main menu."),

    /**
     * Game is currently being played.
     */
    PLAYING("The game is currently in progress."),

    /**
     * Game has ended with the player losing.
     */
    GAME_OVER("The game has ended - Game Over."),

    /**
     * Game has ended with the player winning.
     */
    VICTORY("The game has ended - Victory!");

    /**
     * Description of the game status.
     */
    private final String description;

    /**
     * Constructor for GameStatus.
     *
     * @param desc description of the game status
     */
    GameStatus(final String desc) {
        this.description = desc;
    }

    /**
     * Gets the description of the game status.
     *
     * @return the description string
     */
    public String getDescription() {
        return description;
    }
}