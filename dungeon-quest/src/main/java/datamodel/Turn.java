package datamodel;

import datamodel.enums.TurnPhase;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * Turn management for game entities.
 *
 * @author [Giuseppe Maglione]
 */
public class Turn {

    /**
     * Sorted set of entities in turn order based on initiative.
     */
    private SortedSet<Entity> turnOrder;

    /**
     * Index of the current turn in the turn order.
     */
    private Integer currentTurnIndex;

    /**
     * Current phase of the turn.
     */
    private TurnPhase currentPhase;

    /**
     * Currently active entity.
     */
    private Entity activeEntity;

    /**
     * Default constructor.
     * Initializes turn with empty turn order and movement phase.
     */
    public Turn() {
        this.turnOrder = new TreeSet<>((e1, e2) ->
                                       Integer.compare(e2.getInitiative(), e1.getInitiative())); // Sort by initiative descending
        this.currentTurnIndex = 0;
        this.currentPhase = TurnPhase.MOVEMENT;
        this.activeEntity = null;
    }

    /**
     * Full constructor for Turn.
     *
     * @param turnOrder the sorted set of entities in turn order
     * @param currentTurnIndex the current turn index
     * @param currentPhase the current turn phase
     * @param activeEntity the currently active entity
     */
    public Turn(SortedSet<Entity> turnOrder, Integer currentTurnIndex,
                TurnPhase currentPhase, Entity activeEntity) {
        this.turnOrder = turnOrder;
        this.currentTurnIndex = currentTurnIndex;
        this.currentPhase = currentPhase;
        this.activeEntity = activeEntity;
    }

    /**
     * Gets the turn order.
     *
     * @return the sorted set of entities in turn order
     */
    public SortedSet<Entity> getTurnOrder() {
        return turnOrder;
    }

    /**
     * Sets the turn order.
     *
     * @param turnOrder the new turn order
     */
    public void setTurnOrder(SortedSet<Entity> turnOrder) {
        this.turnOrder = turnOrder;
    }

    /**
     * Gets the current turn index.
     *
     * @return the current turn index
     */
    public Integer getCurrentTurnIndex() {
        return currentTurnIndex;
    }

    /**
     * Sets the current turn index.
     *
     * @param currentTurnIndex the new turn index
     */
    public void setCurrentTurnIndex(Integer currentTurnIndex) {
        this.currentTurnIndex = currentTurnIndex;
    }

    /**
     * Gets the current turn phase.
     *
     * @return the current phase
     */
    public TurnPhase getCurrentPhase() {
        return currentPhase;
    }

    /**
     * Sets the current turn phase.
     *
     * @param currentPhase the new current phase
     */
    public void setCurrentPhase(TurnPhase currentPhase) {
        this.currentPhase = currentPhase;
    }

    /**
     * Gets the currently active entity.
     *
     * @return the active entity
     */
    public Entity getActiveEntity() {
        return activeEntity;
    }

    /**
     * Sets the currently active entity.
     *
     * @param activeEntity the new active entity
     */
    public void setActiveEntity(Entity activeEntity) {
        this.activeEntity = activeEntity;
    }
}