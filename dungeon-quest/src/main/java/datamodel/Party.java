package datamodel;

import java.util.Set;

/**
 * Party of players in the game.
 *
 * @author [Giuseppe Maglione]
 */
public class Party {

    /**
     * Set of players in the party.
     */
    private Set<Player> players;

    /**
     * Indicates whether the party is alive.
     */
    private boolean alive;

    /**
     * Default constructor for Party.
     */
    public Party() {
        // Initialize the party with an empty set of players
        this.players = Set.of();
        this.alive = false; // No players means party is not alive
    }

    /**
     * Constructor to create a Party with a specific set of players.
     *
     * @param players the set of players in the party
     */
    public Party(Set<Player> players) {
        this.players = players;
        this.alive = players.stream().anyMatch(player -> player.getHealth() > 0);
    }

    /**
     * Returns the set of players in the party.
     *
     * @return the set of players
     */
    public Set<Player> getPlayers() {
        return players;
    }

    /**
     * Sets the players in the party and updates alive status.
     *
     * @param players the set of players to set
     */
    public void setPlayers(Set<Player> players) {
        this.players = players;
        updateAliveStatus();
    }

    /**
     * Returns whether the party is alive.
     *
     * @return true if at least one player is alive, false otherwise
     */
    public boolean isAlive() {
        return alive;
    }

    /**
     * Sets the alive status of the party.
     *
     * @param alive the new alive status
     */
    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    /**
     * Updates the alive status based on current players' health.
     * Party is alive if at least one player has health > 0.
     */
    public void updateAliveStatus() {
        this.alive = players.stream().anyMatch(player -> player.getHealth() > 0);
    }
}