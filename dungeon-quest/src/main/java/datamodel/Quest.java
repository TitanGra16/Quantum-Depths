package datamodel;

/**
 * Quest with objectives and rewards.
 *
 * @author [Giuseppe Maglione]
 */
public class Quest {

    /**
     * Name of the quest.
     */
    private String name;

    /**
     * Description of the quest.
     */
    private String description;

    /**
     * Reward for completing the quest.
     */
    private Inventory reward;

    /**
     * Current progress of the quest.
     */
    private Integer progress;

    /**
     * Completion state (true if completed).
     */
    private boolean completed;

    /**
     * Specific objective to achieve.
     */
    private QuestObjective objective;

    /**
     * Default constructor. Initializes a quest with no parameters.
     */
    public Quest() {
    }

    /**
     * Full constructor to initialize a quest with name, description, and
     * objective. Sets progress to zero, completed to false, and creates an
     * empty inventory for the reward.
     *
     * @param name        name of the quest
     * @param description description of the quest
     * @param objective   specific objective to achieve
     */
    public Quest(String name, String description, QuestObjective objective) {
        this.name = name;
        this.description = description;
        this.objective = objective;
        this.progress = 0;
        this.completed = false;
        this.reward = new Inventory();
    }

    /**
     * Returns the name of the quest.
     *
     * @return quest name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the quest.
     *
     * @param name new quest name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the description of the quest.
     *
     * @return quest description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of the quest.
     *
     * @param description new quest description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the reward for completing the quest.
     *
     * @return quest reward
     */
    public Inventory getReward() {
        return reward;
    }

    /**
     * Sets the reward for completing the quest.
     *
     * @param reward new quest reward
     */
    public void setReward(Inventory reward) {
        this.reward = reward;
    }

    /**
     * Returns the current progress of the quest.
     *
     * @return quest progress
     */
    public Integer getProgress() {
        return progress;
    }

    /**
     * Sets the current progress of the quest.
     *
     * @param progress new quest progress
     */
    public void setProgress(Integer progress) {
        this.progress = progress;
    }

    /**
     * Returns whether the quest is completed.
     * FIXED: Method name now follows JavaBean conventions.
     *
     * @return true if completed, false otherwise
     */
    public boolean isCompleted() {
        return completed;
    }

    /**
     * Sets the completion state of the quest.
     * FIXED: Method name now follows JavaBean conventions.
     *
     * @param completed new completion state
     */
    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    /**
     * Returns the specific objective of the quest.
     *
     * @return quest objective
     */
    public QuestObjective getObjective() {
        return objective;
    }

    /**
     * Sets the specific objective of the quest.
     *
     * @param objective new quest objective
     */
    public void setObjective(QuestObjective objective) {
        this.objective = objective;
    }

    // Note: Removed legacy getStatus/setStatus aliases to enforce boolean naming convention (isCompleted/setCompleted).
}