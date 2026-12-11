package datamodel.enums;

/**
 * Item rarity levels.
 *
 * @author Giuseppe Maglione
 */
public enum Rarity {
    /**
     * Common rarity. Items are frequently found and have basic properties.
     */
    COMMON(1.0),
    /**
     * Uncommon rarity. Items are less frequent and may have improved
     * properties.
     */
    UNCOMMON(1.25),
    /**
     * Rare rarity. Items are hard to find and often have special attributes.
     */
    RARE(1.50),
    /**
     * Epic rarity. Items are very rare and possess powerful abilities.
     */
    EPIC(1.75),
    /**
     * Legendary rarity. Items are extremely rare and highly valuable.
     */
    LEGENDARY(2.0),
    /**
     * Unique rarity. Items are one-of-a-kind and often have unique effects.
     */
    UNIQUE(5.0);

    /**
     * Multiplier used to scale the properties of items based on their rarity.
     */
    private final Double rarityMultiplier;

    /**
     * Constructor to set the rarity multiplier based on the rarity type.
     *
     * @param multiplier the multiplier for the rarity
     */
    Rarity(final Double multiplier) {
        this.rarityMultiplier = multiplier;
    }

    /**
     * Default constructor for Rarity enum. Initializes the rarity multiplier
     * based on the rarity type by COMMON TYPE. Which means that there's no
     * multiplier for the COMMON type.
     */
    Rarity() {
        this.rarityMultiplier = 1.0;
    }

    /**
     * Getter for the rarity multiplier.
     *
     * @return the rarity multiplier
     */
    public Double getRarityMultiplier() {
        return rarityMultiplier;
    }
}
