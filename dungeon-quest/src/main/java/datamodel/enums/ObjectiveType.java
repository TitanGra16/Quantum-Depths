package datamodel.enums;

/**
 * Quest objective types.
 *
 * @author Giuseppe Maglione
 */
public enum ObjectiveType {
    /**
     * Objective to kill enemies.
     */
    KILL_ENEMIES("Kill a certain number of enemies."),
    /**
     * Objective to find a specific item.
     */
    FIND_ITEM("Find a specific item."),
    /**
     * Objective to explore a room.
     */
    EXPLORE_ROOM("Explore a specific room."),
    /**
     * Objective to defeat a boss.
     */
    DEFEAT_BOSS("Defeat a boss enemy.");

    /**
     * Description of the objective type.
     */
    private final String description;

    /**
     * Constructor for ObjectiveType.
     *
     * @param desc description of the objective type
     */
    ObjectiveType(final String desc) {
        this.description = desc;
    }

    /**
     * Gets the description of the objective type.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }
}
