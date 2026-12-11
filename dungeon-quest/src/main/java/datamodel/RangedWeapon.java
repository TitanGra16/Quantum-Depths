package datamodel;

import datamodel.enums.Rarity;

/**
 * Ranged weapon with reload state.
 *
 * @author [Giuseppe Maglione]
 */
public class RangedWeapon extends Weapon {

    /**
     * Indicates whether the weapon is loaded and ready to use.
     */
    private boolean reloaded;

    /**
     * Default constructor.
     */
    public RangedWeapon() {
        super();
        this.reloaded = true;
    }

    /**
     * Full constructor to initialize all attributes.
     *
     * @param name        the name of the weapon
     * @param description the description of the weapon
     * @param rarity      the rarity of the weapon
     * @param value       the economic value in coins
     * @param sellable    true if it can be sold
     * @param throwable   true if it can be thrown
     * @param isReloaded  initial loaded state of the weapon
     * @param damage      the base damage dealt by the weapon
     */
    public RangedWeapon(final String name, final String description, final Rarity rarity,
                        final Integer value, final boolean sellable, final boolean throwable,
                        final boolean isReloaded, final Integer damage) {
        super(name, description, rarity, value, sellable, throwable, damage);
        this.reloaded = isReloaded;
    }

    /**
     * Indicates whether the weapon is loaded and ready to use.
     *
     * @return true if loaded, false otherwise
     */
    public boolean isReloaded() {
        return reloaded;
    }

    /**
     * Sets the loaded state of the weapon.
     *
     * @param isReloaded the new loaded state
     */
    public void setReloaded(final boolean isReloaded) {
        this.reloaded = isReloaded;
    }

    /**
     * Reloads the weapon if it's not already loaded.
     * According to UML diagram, this method should be in RangedWeapon class.
     *
     * @return true if the weapon was successfully reloaded, false if already loaded
     */
    public boolean reload() {
        if (!this.reloaded) {
            this.reloaded = true;
            return true;
        }
        return false;
    }
}
