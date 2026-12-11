package datamodel.enums;

/**
 * Difficulty levels for discovering hidden elements.
 *
 * @author Giuseppe Maglione
 */
public enum DiscoverDifficulty {
    /**
     * Easy to discover. Requires minimal effort.
     */
    EASY(0, "Easy to discover. Requires minimal effort."),
    /**
     * Medium difficulty. Requires some effort to discover.
     */
    MEDIUM(2, "Medium difficulty. Requires some effort to discover."),
    /**
     * Hard to discover. Requires significant effort.
     */
    HARD(4, "Hard to discover. Requires significant effort."),
    /**
     * Extremely difficult to discover. Only the most perceptive can find it.
     */
    EXTREME(8, "Extremely difficult to discover. Only the most perceptive can find it.");

    /**
     * Multiplier used to scale the difficulty of discovery.
     */
    private final double difficultyMultiplier;
    /**
     * Description of the difficulty level.
     */
    private final String description;

    /**
     * Constructor for DiscoverDifficulty.
     *
     * @param multiplier multiplier for the difficulty
     * @param desc       description of the difficulty level
     */
    DiscoverDifficulty(final double multiplier, final String desc) {
        this.difficultyMultiplier = multiplier;
        this.description = desc;
    }

    /**
     * Gets the difficulty multiplier.
     *
     * @return the multiplier value associated with the difficulty
     */
    public double getDifficultyMultiplier() {
        return difficultyMultiplier;
    }

    /**
     * Gets the description of the difficulty level.
     *
     * @return the description string
     */
    public String getDescription() {
        return description;
    }
}
