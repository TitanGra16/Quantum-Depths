package datamodel;

import datamodel.enums.Direction;
import datamodel.enums.OpenCondition;

/**
 * Entrance or door between rooms.
 *
 * @author [Giuseppe Maglione]
 */
public class Entrance {

    /**
     * Identifier name of the entrance.
     */
    private String name;
    /**
     * Open state (true = open, false = closed).
     */
    private boolean open;
    /**
     * Direction in which the entrance opens.
     */
    private Direction direction;
    /**
     * Condition required to open the entrance.
     */
    private OpenCondition openCondition;

    /**
     * Default constructor. Initializes an entrance with no parameters.
     */
    public Entrance() {
    }

    /**
     * Full constructor to initialize all parameters of the entrance.
     *
     * @param name          the name of the entrance
     * @param open          open state (true = open)
     * @param direction     direction of the entrance
     * @param openCondition condition required to open the entrance
     */
    public Entrance(String name, boolean open, Direction direction, OpenCondition openCondition) {
        this.name = name;
        this.open = open;
        this.direction = direction;
        this.openCondition = openCondition;
    }

    /**
     * Returns the name of the entrance.
     *
     * @return the name of the entrance
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the entrance.
     *
     * @param name new name to assign
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the open state of the entrance.
     *
     * @return true if open, false if closed
     */
    public boolean isOpen() {
        return open;
    }

    /**
     * Sets the open state of the entrance.
     *
     * @param open new open state
     */
    public void setOpen(boolean open) {
        this.open = open;
    }

    /**
     * Returns the direction of the entrance.
     *
     * @return the direction of the entrance
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Sets the direction of the entrance.
     *
     * @param direction new direction to assign
     */
    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    /**
     * Returns the condition required to open the entrance.
     *
     * @return the open condition
     */
    public OpenCondition getOpenCondition() {
        return openCondition;
    }

    /**
     * Sets the condition required to open the entrance.
     *
     * @param openCondition new condition to assign
     */
    public void setOpenCondition(OpenCondition openCondition) {
        this.openCondition = openCondition;
    }
}
