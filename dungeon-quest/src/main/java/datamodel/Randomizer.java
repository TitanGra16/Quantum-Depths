package datamodel;

/**
 * Random number generator for game mechanics.
 *
 *  @author [Giuseppe Maglione]
 */
public class Randomizer {

    /**
     * The virtual dice used for randomization.
     */
    private Integer virtualDice = 20;

    /**
     * Indicates whether the randomizer is in advantage mode.
     */
    private boolean advantage;

    /**
     * Indicates whether the randomizer is set to disadvantage mode. In
     * disadvantage mode, the lowest of two rolls is taken.
     */
    private boolean disadvantage;

    /**
     * Default constructor. Initializes the randomizer with a default dice
     * value.
     */
    public Randomizer() {
        this.virtualDice = 20; // Default value, can be changed later
    }

    /**
     * Constructor to initialize the randomizer with a specific dice value.
     *
     * @param virtualDice the number of sides on the dice
     */
    public Randomizer(final Integer virtualDice) {
        this.virtualDice = virtualDice;
    }

    /**
     * Gets the number of sides on the virtual dice.
     *
     * @return the number of sides on the dice
     */
    public Integer getVirtualDice() {
        return virtualDice;
    }

    /**
     * Sets the number of sides on the virtual dice.
     *
     * @param virtualDice the number of sides to set
     */
    public void setVirtualDice(Integer virtualDice) {
        this.virtualDice = virtualDice;
    }

    /**
     * Checks if the randomizer is set to advantage mode.
     *
     * @return true if advantage is enabled, false otherwise
     */
    public boolean isAdvantage() {
        return advantage;
    }

    /**
     * Sets the advantage mode for the randomizer.
     *
     * @param advantage true to enable advantage, false to disable
     */
    public void setAdvantage(boolean advantage) {
        this.advantage = advantage;
    }

    /**
     * Checks if the randomizer is set to disadvantage mode.
     *
     * @return true if disadvantage is enabled, false otherwise
     */
    public boolean isDisadvantage() {
        return disadvantage;
    }

    /**
     * Sets the disadvantage mode for the randomizer.
     *
     * @param disadvantage true to enable disadvantage, false to disable
     */
    public void setDisadvantage(boolean disadvantage) {
        this.disadvantage = disadvantage;
    }
}