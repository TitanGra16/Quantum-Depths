package datamodel;

import datamodel.enums.Rarity;

/**
 * Treasure item with material property.
 *
 * @author [Giuseppe Maglione]
 */
public class Treasure extends Item {

    /**
     * Material the treasure is made of.
     */
    private String material;

    /**
     * Default constructor.
     */
    public Treasure() {
        super();
    }

    /**
     * Full constructor to initialize the treasure with all parameters.
     *
     * @param name name of the treasure
     * @param description detailed description of the treasure
     * @param rarity rarity of the treasure
     * @param value economic value in golden coins
     * @param sellable indicates if the treasure can be sold
     * @param throwable indicates if the treasure can be thrown
     * @param treasureMaterial material the treasure is made of
     */
    public Treasure(String name, String description, Rarity rarity,
                    Integer value, boolean sellable, boolean throwable,
                    String treasureMaterial) {
        super(name, description, rarity, value, sellable, throwable);
        this.material = treasureMaterial;
    }

    /**
     * Returns the material the treasure is made of.
     *
     * @return the material of the treasure
     */
    public String getMaterial() {
        return material;
    }

    /**
     * Sets the material the treasure is made of.
     *
     * @param treasureMaterial new material of the treasure
     */
    public void setMaterial(String treasureMaterial) {
        this.material = treasureMaterial;
    }
}
