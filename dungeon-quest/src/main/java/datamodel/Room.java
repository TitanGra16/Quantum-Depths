package datamodel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import datamodel.enums.Direction;

/**
 * Room in the game map with entities, entrances, and chests.
 *
 * @author [Giuseppe Maglione]
 */
public class Room {

    /**
     * Entities present in the room.
     */
    private List<Entity> entities;
    /**
     * Doors of the room, mapped by direction.
     */
    private Map<Direction, Entrance> doors;
    /**
     * Chests present in the room.
     */
    private List<Chest> chests;
    /**
     * Type of switch present (if any).
     */
    private String switchType;
    /**
     * Trap present in the room (if any).
     */
    private Trap trap;
    /**
     * Whether the room has been cleared (completed).
     */
    private boolean isCleared;

    /**
     * Default constructor. Initializes all data structures as empty and sets
     * the room state.
     */
    public Room() {
        this.entities = new ArrayList<>();
        this.doors = new HashMap<>();
        this.chests = new ArrayList<>();
        this.isCleared = false;
    }

    // ===== Getters and Setters =====
    /**
     * Returns the list of entities present in the room.
     *
     * @return list of entities
     */
    public List<Entity> getEntities() {
        return entities;
    }

    /**
     * Sets the list of entities present in the room.
     *
     * @param entities new list of entities
     */
    public void setEntities(List<Entity> entities) {
        this.entities = entities;
    }

    /**
     * Returns the map of doors in the room.
     *
     * @return map of doors by direction
     */
    public Map<Direction, Entrance> getDoors() {
        return doors;
    }

    /**
     * Sets the map of doors in the room.
     *
     * @param doors new map of doors
     */
    public void setDoors(Map<Direction, Entrance> doors) {
        this.doors = doors;
    }

    /**
     * Returns the list of chests present in the room.
     *
     * @return list of chests
     */
    public List<Chest> getChests() {
        return chests;
    }

    /**
     * Sets the list of chests present in the room.
     *
     * @param chests new list of chests
     */
    public void setChests(List<Chest> chests) {
        this.chests = chests;
    }

    /**
     * Returns the type of switch present in the room.
     *
     * @return switch type
     */
    public String getSwitchType() {
        return switchType;
    }

    /**
     * Sets the type of switch present in the room.
     *
     * @param switchType new switch type
     */
    public void setSwitchType(String switchType) {
        this.switchType = switchType;
    }

    /**
     * Returns the trap present in the room.
     *
     * @return trap
     */
    public Trap getTrap() {
        return trap;
    }

    /**
     * Sets the trap present in the room.
     *
     * @param trap new trap
     */
    public void setTrap(Trap trap) {
        this.trap = trap;
    }

    /**
     * Returns whether the room has been cleared.
     *
     * @return true if cleared, false otherwise
     */
    public boolean isCleared() {
        return isCleared;
    }

    /**
     * Sets the cleared state of the room.
     *
     * @param cleared new cleared state
     */
    public void setCleared(boolean cleared) {
        isCleared = cleared;
    }

}
