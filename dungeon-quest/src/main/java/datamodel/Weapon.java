package datamodel;

import datamodel.enums.Rarity;

/**
 * Weapon item with damage property.
 *
 * @author [Giuseppe Maglione]
 */
public class Weapon extends Item {
    /**
     * The base damage dealt by the weapon.
     */
    private Integer damage;

    /**
     * Default constructor.
     */
    public Weapon() {
        super();
    }

    /**
     * Full constructor to initialize the weapon with all parameters.
     *
     * @param name        the name of the weapon
     * @param description the detailed description of the weapon
     * @param rarity      the rarity of the weapon
     * @param value       the economic value of the weapon
     * @param sellable    whether the weapon can be sold
     * @param throwable   whether the weapon can be thrown
     * @param damage      the base damage dealt by the weapon
     */
    public Weapon(String name, String description, Rarity rarity, Integer value, boolean sellable, boolean throwable,
                  Integer damage) {
        super(name, description, rarity, value, sellable, throwable);
        this.damage = damage;
    }

    /**
     * Returns the base damage dealt by the weapon.
     *
     * @return the weapon's damage
     */
    public Integer getDamage() {
        return damage;
    }

    /**
     * Sets the base damage dealt by the weapon.
     *
     * @param damage the new damage value
     */
    public void setDamage(Integer damage) {
        this.damage = damage;
    }
}
