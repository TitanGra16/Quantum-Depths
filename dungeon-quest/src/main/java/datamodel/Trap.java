package datamodel;

import datamodel.enums.EntityStatusEffect;

/**
 * Trap with damage and status effects.
 *
 * @author (Giuseppe Maglione)
 */
public class Trap {
    /**
     * Name of the trap.
     */
    private String name;
    /**
     * Description of the trap.
     */
    private String description;
    /**
     * Damage dealt by the trap.
     */
    private Integer damage;
    /**
     * Special effect type of the trap.
     */
    private EntityStatusEffect effect;
    /**
     * Indicates whether the trap has already been triggered.
     */
    private boolean triggered;

    /**
     * Default constructor.
     * Initializes the trap as not triggered.
     */
    public Trap() {
        this.triggered = false;
    }

    /**
     * Full constructor to initialize the trap with specific attributes.
     *
     * @param name        Name of the trap
     * @param description Description of the trap
     * @param damage      Damage dealt by the trap
     * @param effect      Special effect type associated
     */
    public Trap(String name, String description, Integer damage, EntityStatusEffect effect) {
        this.name = name;
        this.description = description;
        this.damage = damage;
        this.effect = effect;
        this.triggered = false;
    }

    /**
     * Returns the name of the trap.
     *
     * @return trap name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the trap.
     *
     * @param name new trap name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the description of the trap.
     *
     * @return trap description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of the trap.
     *
     * @param description new trap description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the damage dealt by the trap.
     *
     * @return trap damage
     */
    public Integer getDamage() {
        return damage;
    }

    /**
     * Sets the damage dealt by the trap.
     *
     * @param damage new trap damage
     */
    public void setDamage(Integer damage) {
        this.damage = damage;
    }

    /**
     * Returns the special effect type of the trap.
     *
     * @return trap effect type
     */
    public EntityStatusEffect getEffect() {
        return effect;
    }

    /**
     * Sets the special effect type of the trap.
     *
     * @param effect new effect type
     */
    public void setEffect(EntityStatusEffect effect) {
        this.effect = effect;
    }

    /**
     * Returns whether the trap has been triggered.
     *
     * @return true if triggered, false otherwise
     */
    public boolean isTriggered() {
        return triggered;
    }

    /**
     * Sets the triggered state of the trap.
     *
     * @param triggered new triggered state
     */
    public void setTriggered(boolean triggered) {
        this.triggered = triggered;
    }
}
