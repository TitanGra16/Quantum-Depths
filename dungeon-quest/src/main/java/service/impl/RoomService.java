package service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


import datamodel.Chest;
import datamodel.Entity;
import datamodel.Entrance;
import datamodel.Room;
import datamodel.Map; 
import datamodel.Player;
import datamodel.enums.Direction;
import lombok.NonNull;
import service.AbstractEntityService;

/**
 * Service class for managing operations related to rooms in the game. This
 * class provides methods to retrieve entities, doors, and chests from a room.
 * It filters out entities that are not alive (health &lt;= 0) and returns only
 * those that are alive.
 *
 * @author [Marco Marinanza]
 */
public class RoomService {

    /**
     * Private constructor to prevent instantiation of this utility class. All
     * methods in this class are static and should be accessed directly.
     */
    private RoomService() {
        // Utility class
    }

    /**
     * Returns a list of entities in the room that are alive (health > 0). This
     * method filters out any entities that are null or have health less than or
     * equal to zero.
     *
     * @param room the room from which to retrieve entities
     * @return a list of alive entities in the room (if any)
     */
    public static List<Entity> getEntities(@NonNull Room room) {
        List<Entity> entities = new ArrayList<>();
        if (room.getEntities() != null) {
            for (Entity entity : room.getEntities()) {
                if (entity != null) {
                    Integer h = entity.getHealth();
                    if (h != null && h > 0) {
                        entities.add(entity);
                    }
                }
            }
        }
        return entities;
    }

    /**
     * Returns a list of entities in the room that are alive.
     * This method filters the entities to include only those that are not dead.
     *
     * @param room the room from which to retrieve alive entities
     * @return a list of alive entities in the room
     */
    public static List<Entity> getAliveEntities(@NonNull Room room) {
        return getEntities(room).stream()
                .filter(e -> !AbstractEntityService.isDead(e)).toList();
    }

    /**
     * Returns a map of valid doors in the room, where the key is the direction
     * and the value is the entrance. Only non-null directions and entrances are
     * included. The returned map is a copy and cannot be used to modify the
     * room's doors directly.
     *
     * @param room the room from which to retrieve doors
     * @return a map of valid doors in the room
     */
    public static java.util.Map<Direction, Entrance> getDoors(@NonNull Room room) {
        java.util.Map<Direction, Entrance> result = new HashMap<>();
        if (room.getDoors() != null) {
            for (java.util.Map.Entry<Direction, Entrance> entry : room.getDoors().entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null) {
                    result.put(entry.getKey(), entry.getValue());
                }
            }
        }
        return result;
    }

    /**
     * Returns a list of chests in the room. This method filters out any chests
     * that are null and returns only those that are valid.
     *
     * @param room the room from which to retrieve chests
     * @return a list of chests in the room (if any)
     */
    public static List<Chest> getChests(@NonNull Room room) {
        List<Chest> chests = new ArrayList<>();
        if (room.getChests() != null) {
            for (Chest chest : room.getChests()) {
                if (chest != null) {
                    chests.add(chest);
                }
            }
        }
        return chests;
    }

    /**
     * Returns the type of switch in the room, if any. If there is no switch, it
     * returns "No switches."
     *
     * @param room the room from which to retrieve the switch type
     * @return the name of the switch or "No switches."
     */
    public static String getSwitchType(@NonNull Room room) {
        if (room.getSwitchType() != null) {
            return room.getSwitchType();
        }
        return "No switches.";
    }

    /**
     * Returns the type of trap in the room, if any. If there is no trap, it
     * returns "No traps."
     *
     * @param room the room from which to retrieve the trap type
     * @return the name of the trap or "No traps."
     */
    public static String getTrapType(@NonNull Room room) {
        if (room.getTrap() != null) {
            return room.getTrap().getName();
        }
        return "No traps.";
    }

    /**
     * Checks if the room is cleared, meaning it has no entities and no chests.
     *
     * @param room the room to check
     * @return true if the room is cleared, false otherwise
     */
    public static boolean isCleared(@NonNull Room room) {
        return getEntities(room).isEmpty() && getChests(room).isEmpty();
    }

    /**
     * Checks if a player is in the specified room.
     *
     * @param map        The game map.
     * @param player     The player to check.
     * @param targetRoom The room to check.
     * @return true if the player is in the target room, false otherwise.
     */
    public static boolean isPlayerInRoom(@NonNull Map map, @NonNull Player player,
            @NonNull Room targetRoom) {
        var playerPosition = player.getPosition();

        // Check if position is valid
        if (playerPosition.x >= 0 && playerPosition.x < map.getXSize() &&
                playerPosition.y >= 0 && playerPosition.y < map.getYSize()) {
            Room playerRoom = map.getWorldGrid()[playerPosition.x][playerPosition.y];
            return playerRoom == targetRoom;
        }

        return false;
    }
}
