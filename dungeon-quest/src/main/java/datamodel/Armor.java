package datamodel;

import datamodel.enums.Rarity;

/**
 * Armor item with defense property.
 *
 * @author [Giuseppe Maglione]
 */
public class Armor extends Item {

    /**
     * The defense value provided by the armor.
     */
    private Integer defense;

    /**
     * Default constructor. Creates an armor without initializing specific
     * attributes.
     */
    public Armor() {
        super();
    }

    /**
     * Full constructor to initialize all attributes of the armor.
     *
     * @param name        the name of the armor
     * @param description the description of the armor
     * @param rarity      the rarity of the armor
     * @param value       the economic value in coins
     * @param sellable    true if it can be sold
     * @param throwable   true if it can be thrown
     * @param defense     the defense value provided
     */
    public Armor(String name, String description, Rarity rarity,
                 Integer value, boolean sellable, boolean throwable,
                 Integer defense) {
        super(name, description, rarity, value, sellable, throwable);
        this.defense = defense;
    }

    /**
     * Returns the defense value of the armor.
     *
     * @return the defense value
     */
    public Integer getDefense() {
        return defense;
    }

    /**
     * Sets the defense value of the armor.
     *
     * @param defense the new defense value
     */
    public void setDefense(Integer defense) {
        this.defense = defense;
    }
}
