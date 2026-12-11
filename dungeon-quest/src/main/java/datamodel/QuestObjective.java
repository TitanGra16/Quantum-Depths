package datamodel;

import datamodel.enums.ObjectiveType;

/**
 * Quest objective with target and progress.
 *
 * @author [Giuseppe Maglione]
 */
public class QuestObjective {
    /**
     * Type of objective.
     */
    private ObjectiveType type;
    /**
     * Specific target (monster name, item, location, etc.).
     */
    private String target;
    /**
     * Amount required to complete the objective.
     */
    private Integer targetAmount;
    /**
     * Current amount achieved.
     */
    private Integer currentAmount;
    /**
     * Specific description of the objective.
     */
    private String description;
    /**
     * Completion state of the objective.
     */
    private boolean completed;

    /**
     * Default constructor.
     */
    public QuestObjective() {
        this.currentAmount = 0;
        this.completed = false;
    }

    /**
     * Constructor for numeric objectives (kill, collect, explore, etc.)
     *
     * @param type         type of objective
     * @param target       specific target (can be null for generic objectives)
     * @param targetAmount required amount
     * @param description  objective description
     */
    public QuestObjective(ObjectiveType type, String target, Integer targetAmount, String description) {
        this.type = type;
        this.target = target;
        this.targetAmount = targetAmount;
        this.description = description;
        this.currentAmount = 0;
        this.completed = false;
    }

    /**
     * Constructor for simple objectives (talk to NPC, reach location, defeat boss)
     *
     * @param type        type of objective
     * @param target      specific target
     * @param description objective description
     */
    public QuestObjective(ObjectiveType type, String target, String description) {
        this(type, target, 1, description);
    }

    /**
     * Returns the type of the objective.
     *
     * @return objective type
     */
    public ObjectiveType getType() {
        return type;
    }

    /**
     * Sets the type of the objective.
     *
     * @param type new objective type
     */
    public void setType(ObjectiveType type) {
        this.type = type;
    }

    /**
     * Returns the target of the objective.
     *
     * @return objective target
     */
    public String getTarget() {
        return target;
    }

    /**
     * Sets the target of the objective.
     *
     * @param target new objective target
     */
    public void setTarget(String target) {
        this.target = target;
    }

    /**
     * Returns the required amount to complete the objective.
     *
     * @return target amount
     */
    public Integer getTargetAmount() {
        return targetAmount;
    }

    /**
     * Sets the required amount to complete the objective.
     *
     * @param targetAmount new target amount
     */
    public void setTargetAmount(Integer targetAmount) {
        this.targetAmount = targetAmount;
    }

    /**
     * Returns the current amount achieved.
     *
     * @return current amount
     */
    public Integer getCurrentAmount() {
        return currentAmount;
    }

    /**
     * Sets the current amount achieved.
     *
     * @param currentAmount new current amount
     */
    public void setCurrentAmount(Integer currentAmount) {
        this.currentAmount = currentAmount;
    }

    /**
     * Returns the description of the objective.
     *
     * @return objective description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of the objective.
     *
     * @param description new objective description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns whether the objective is completed.
     *
     * @return true if completed, false otherwise
     */
    public boolean isCompleted() {
        return completed;
    }

    /**
     * Sets the completion state of the objective.
     *
     * @param completed new completion state
     */
    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}