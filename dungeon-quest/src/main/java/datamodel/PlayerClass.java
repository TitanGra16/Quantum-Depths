package datamodel;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Player class with level, abilities, and cooldowns.
 *
 * @author [Giuseppe Maglione]
 */
public class PlayerClass {

    /**
     * Name of the class
     */
    private String name;

    /**
     * Class level.
     */
    private Integer level;

    /**
     * Description of the class.
     */
    private String description;

    /**
     * Special ability associated with the class.
     */
    @JsonIgnore
    private SpecialAbility specialAbility;

    /**
     * Ultimate ability associated with the class.
     */
    @JsonIgnore
    private UltimateAbility ultimateAbility;

    /**
     * Indicates if the ultimate ability can be used.
     */
    private boolean canUseUltimateAbility;

    /**
     * Cooldown time (in turns or seconds) for the ultimate ability.
     */
    private Integer ultimateAbilityCooldown;

    /**
     * Cooldown time for the special ability.
     */
    private Integer specialAbilityCooldown;

    /**
     * Default constructor.
     */
    public PlayerClass() {
        this.name = "null class";
        this.level = 1;
        this.canUseUltimateAbility = false;
        this.ultimateAbilityCooldown = 0;
        this.specialAbilityCooldown = 0;
    }

    /**
     * Constructor with essential parameters.
     *
     * @param name        the class name
     * @param level       the initial level
     * @param description the class description
     */
    public PlayerClass(String name, Integer level, String description) {
        this.name = name != null ? name : "Unnamed Class";
        this.level = level != null && level > 0 ? level : 1;
        this.description = description != null ? description : "No description available.";

        // Default ability settings
        this.specialAbility = null;
        this.ultimateAbility = null;
        this.canUseUltimateAbility = false;
        this.ultimateAbilityCooldown = 0;
        this.specialAbilityCooldown = 0;
    }

    /**
     * Full constructor with all parameters for complete customization.
     * Allows setting all aspects of the player class including abilities and
     * cooldowns.
     * This constructor is intended for programmatic use, not JSON deserialization.
     *
     * @param name                    the name of the class
     * @param level                   the level of the class
     * @param description             the description of the class
     * @param specialAbility          the special ability associated with the class
     *                                (can be null)
     * @param ultimateAbility         the ultimate ability associated with the class
     *                                (can be null)
     * @param canUseUltimateAbility   whether the ultimate ability can be used
     *                                initially
     * @param ultimateAbilityCooldown the initial cooldown for the ultimate ability
     * @param specialAbilityCooldown  the initial cooldown for the special ability
     */
    public PlayerClass(String name, Integer level, String description,
                       SpecialAbility specialAbility, UltimateAbility ultimateAbility,
                       boolean canUseUltimateAbility, Integer ultimateAbilityCooldown,
                       Integer specialAbilityCooldown) {

        // Validate and set core attributes with safe defaults
        this.name = name != null ? name : "Unnamed Class";
        this.level = level != null && level > 0 ? level : 1;
        this.description = description != null ? description : "No description available.";

        // Set abilities (can be null)
        this.specialAbility = specialAbility;
        this.ultimateAbility = ultimateAbility;

        // Set ability usage state and cooldowns with validation
        this.canUseUltimateAbility = canUseUltimateAbility;
        this.ultimateAbilityCooldown = ultimateAbilityCooldown != null && ultimateAbilityCooldown >= 0
                                       ? ultimateAbilityCooldown
                                       : 0;
        this.specialAbilityCooldown = specialAbilityCooldown != null && specialAbilityCooldown >= 0
                                      ? specialAbilityCooldown
                                      : 0;
    }

    /**
     * Returns the class level.
     *
     * @return class level
     */
    public Integer getLevel() {
        return level;
    }

    /**
     * Sets the class level.
     *
     * @param level new class level
     */
    public void setLevel(Integer level) {
        this.level = level;
    }

    /**
     * Returns the description of the class.
     *
     * @return class description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of the class.
     *
     * @param description new class description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the special ability associated with the class.
     *
     * @return special ability
     */
    public SpecialAbility getSpecialAbility() {
        return specialAbility;
    }

    /**
     * Sets the special ability associated with the class.
     *
     * @param specialAbility new special ability
     */
    public void setSpecialAbility(SpecialAbility specialAbility) {
        this.specialAbility = specialAbility;
    }

    /**
     * Returns the ultimate ability associated with the class.
     *
     * @return ultimate ability
     */
    public UltimateAbility getUltimateAbility() {
        return ultimateAbility;
    }

    /**
     * Sets the ultimate ability associated with the class.
     *
     * @param ultimateAbility new ultimate ability
     */
    public void setUltimateAbility(UltimateAbility ultimateAbility) {
        this.ultimateAbility = ultimateAbility;
    }

    /**
     * Returns whether the ultimate ability can be used.
     * Standard JavaBean naming convention for boolean properties.
     *
     * @return true if can use, false otherwise
     */
    public boolean canUseUltimateAbility() {
        return canUseUltimateAbility;
    }

    /**
     * Sets whether the ultimate ability can be used.
     *
     * @param canUseUltimateAbility new usage state
     */
    public void setCanUseUltimateAbility(boolean canUseUltimateAbility) {
        this.canUseUltimateAbility = canUseUltimateAbility;
    }

    /**
     * Returns the cooldown time for the ultimate ability.
     *
     * @return ultimate ability cooldown
     */
    public Integer getUltimateAbilityCooldown() {
        return ultimateAbilityCooldown;
    }

    /**
     * Sets the cooldown time for the ultimate ability.
     *
     * @param ultimateAbilityCooldown new cooldown time
     */
    public void setUltimateAbilityCooldown(Integer ultimateAbilityCooldown) {
        this.ultimateAbilityCooldown = ultimateAbilityCooldown;
    }

    /**
     * Returns the cooldown time for the special ability.
     *
     * @return special ability cooldown
     */
    public Integer getSpecialAbilityCooldown() {
        return specialAbilityCooldown;
    }

    /**
     * Sets the cooldown time for the special ability.
     *
     * @param specialAbilityCooldown new cooldown time
     */
    public void setSpecialAbilityCooldown(Integer specialAbilityCooldown) {
        this.specialAbilityCooldown = specialAbilityCooldown;
    }

    /**
     * Returns the name of the class.
     *
     * @return the class name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the class.
     *
     * @param name the new class name
     */
    public void setName(String name) {
        this.name = name;
    }
}