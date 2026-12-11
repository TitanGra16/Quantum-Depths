package datamodel;

import datamodel.enums.Direction;
import datamodel.enums.DiscoverDifficulty;
import datamodel.enums.OpenCondition;

/**
 * Hidden entrance that needs to be discovered.
 *
 * @author [Giuseppe Maglione]
 */
public class SecretEntrance extends Entrance {

    /**
     * Difficulty to discover the entrance.
     */
    private DiscoverDifficulty discoverDifficulty;
    /**
     * Whether the entrance has been discovered.
     */
    private boolean discovered;

    /**
     * Default constructor. Sets the entrance as not discovered.
     */
    public SecretEntrance() {
        super();
        this.discovered = false;
    }

    /**
     * Full constructor to initialize all attributes of the secret entrance.
     *
     * @param name               name of the entrance
     * @param open               open state of the entrance
     * @param direction          direction of the entrance
     * @param openCondition      condition to open the entrance
     * @param discoverDifficulty discovery difficulty of the secret entrance
     */
    public SecretEntrance(String name, boolean open, Direction direction, OpenCondition openCondition,
                          DiscoverDifficulty discoverDifficulty) {
        super(name, open, direction, openCondition);
        this.discoverDifficulty = discoverDifficulty;
        this.discovered = false;
    }

    /**
     * Gets the discovery difficulty of the secret entrance.
     *
     * @return the discovery difficulty
     */
    public DiscoverDifficulty getDiscoverDifficulty() {
        return discoverDifficulty;
    }

    /**
     * Sets the discovery difficulty of the secret entrance.
     *
     * @param discoverDifficulty new discovery difficulty
     */
    public void setDiscoverDifficulty(DiscoverDifficulty discoverDifficulty) {
        this.discoverDifficulty = discoverDifficulty;
    }

    /**
     * Returns whether the secret entrance has been discovered.
     *
     * @return true if discovered, false otherwise
     */
    public boolean isDiscovered() {
        return discovered;
    }

    /**
     * Sets the discovered state of the secret entrance.
     *
     * @param discovered new discovered state
     */
    public void setDiscovered(boolean discovered) {
        this.discovered = discovered;
    }
}
