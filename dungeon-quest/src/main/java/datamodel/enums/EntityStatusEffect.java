package datamodel.enums;

/**
 * Entity status effects.
 *
 * @author Giuseppe Maglione
 */
public enum EntityStatusEffect {

    /**
     * Normal state. No special effects are applied.
     */
    NORMAL("The entity is in a normal state, with no special effects."),
    /**
     * Stunned state. The entity is unable to act.
     */
    STUNNED("The entity is stunned and cannot make any action in one turn."),
    /**
     * Poisoned state. The entity takes damage over time.
     */
    POISONED("The entity is poisoned and takes damage over time."),
    /**
     * Frozen state. The entity is slowed or unable to perform actions.
     */
    FROZEN("The entity is frozen and it cannot move"),
    /**
     * Burning state. The entity takes fire damage over time.
     */
    BURNING("The entity is burning and takes fire damage over time."),
    /**
     * Blessed state. The entity receives positive bonuses.
     */
    BLESSED("The entity is blessed and receives health in each turn."),
    /**
     * Cursed state. The entity receives penalties or negative effects.
     */
    CURSED("The entity is cursed and each attack does 15% less damage");

    /**
     * Description of the status effect.
     */
    private final String statusDescription;

    /**
     * Constructor to initialize the status description.
     */
    EntityStatusEffect() {
        this.statusDescription = this.name().toLowerCase().replace('_', ' ');
    }

    /**
     * Constructor to initialize the status description with a custom message.
     *
     * @param desc the description of the status effect
     */
    EntityStatusEffect(final String desc) {
        this.statusDescription = desc;
    }

    /**
     * Gets the description of the status effect.
     *
     * @return the status description
     */
    public String getStatusDescription() {
        return statusDescription;
    }

}
