package datamodel.enums;

/**
 * Combat turn phases.
 */
public enum TurnPhase {
    /**
     * Movement phase - entities can move.
     */
    MOVEMENT("Movement phase - entities can reposition."),

    /**
     * Exploration phase - players can search and interact.
     */
    EXPLORATION("Exploration phase - search for secrets and interact with environment."),

    /**
     * Action phase - main actions like attacking and casting spells.
     */
    ACTION("Action phase - perform main actions like attacks and spells."),

    /**
     * End turn phase - cleanup and status effect processing.
     */
    END_TURN("End turn phase - process status effects and cleanup.");

    private final String description;

    TurnPhase(String description) {
        this.description = description;
    }

    /**
     * Returns the description of the turn phase.
     * 
     * @return the description string
     */
    public String getDescription() {
        return description;
    }
}