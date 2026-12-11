package datamodel.enums;

/**
 * Conditions required to open doors or passages.
 *
 * @author Giuseppe Maglione
 */
public enum OpenCondition {
    /**
     * Manual opening. No special requirement.
     */
    MANUAL("Manual opening. No special requirement."),
    /**
     * Requires a key to open.
     */
    KEY_REQUIRED("Requires a key to open."),
    /**
     * Requires activation of a switch to open.
     */
    SWITCH_ACTIVATED("Requires activation of a switch to open.");

    /**
     * Description of the open condition.
     */
    private final String description;

    /**
     * Constructor for OpenCondition.
     *
     * @param desc description of the open condition
     */
    OpenCondition(final String desc) {
        this.description = desc;
    }

    /**
     * Gets the description of the open condition.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }
}
