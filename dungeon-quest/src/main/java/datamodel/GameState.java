package datamodel;

import datamodel.enums.GameStatus;

/**
 * Current state of the game.
 */
public class GameState {

    /**
     * The party of players currently in the game.
     */
    private Party party;

    /**
     * The current map being explored.
     */
    private Map currentMap;

    /**
     * The current status of the game.
     */
    private GameStatus gameStatus;

    /**
     * Whether the game is currently running.
     */
    private boolean isGameRunning;

    /**
     * The main mission objective for the current game.
     */
    private Quest missionObjective;

    /**
     * Default constructor.
     * Initializes the game state with default values.
     */
    public GameState() {
        this.gameStatus = GameStatus.MENU;
        this.isGameRunning = false;
    }

    /**
     * Full constructor to initialize the game state.
     *
     * @param party the party of players
     * @param currentMap the current map
     * @param gameStatus the current game status
     * @param isGameRunning whether the game is running
     * @param missionObjective the main quest objective
     */
    public GameState(Party party, Map currentMap, GameStatus gameStatus,
                     boolean isGameRunning, Quest missionObjective) {
        this.party = party;
        this.currentMap = currentMap;
        this.gameStatus = gameStatus;
        this.isGameRunning = isGameRunning;
        this.missionObjective = missionObjective;
    }

    /**
     * Gets the party of players.
     *
     * @return the current party
     */
    public Party getParty() {
        return party;
    }

    /**
     * Sets the party of players.
     *
     * @param party the new party
     */
    public void setParty(Party party) {
        this.party = party;
    }

    /**
     * Gets the current map.
     *
     * @return the current map
     */
    public Map getCurrentMap() {
        return currentMap;
    }

    /**
     * Sets the current map.
     *
     * @param currentMap the new current map
     */
    public void setCurrentMap(Map currentMap) {
        this.currentMap = currentMap;
    }

    /**
     * Gets the current game status.
     *
     * @return the current game status
     */
    public GameStatus getGameStatus() {
        return gameStatus;
    }

    /**
     * Sets the current game status.
     *
     * @param gameStatus the new game status
     */
    public void setGameStatus(GameStatus gameStatus) {
        this.gameStatus = gameStatus;
    }

    /**
     * Checks if the game is currently running.
     *
     * @return true if the game is running, false otherwise
     */
    public boolean isGameRunning() {
        return isGameRunning;
    }

    /**
     * Sets whether the game is running.
     *
     * @param gameRunning the new running state
     */
    public void setGameRunning(boolean gameRunning) {
        isGameRunning = gameRunning;
    }

    /**
     * Gets the main mission objective.
     *
     * @return the mission objective
     */
    public Quest getMissionObjective() {
        return missionObjective;
    }

    /**
     * Sets the main mission objective.
     *
     * @param missionObjective the new mission objective
     */
    public void setMissionObjective(Quest missionObjective) {
        this.missionObjective = missionObjective;
    }
}