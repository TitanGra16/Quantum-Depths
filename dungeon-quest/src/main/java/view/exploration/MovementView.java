package view.exploration;

import datamodel.Entrance;
import datamodel.Map;
import datamodel.Monster;
import datamodel.Party;
import datamodel.Player;
import datamodel.Room;
import datamodel.enums.Direction;
import view.utils.ConsoleColors;
import view.utils.GameInputManager;

import java.awt.Point;

/**
 * View class for handling movement between rooms in the game.
 * Provides user interface for room navigation and movement choices.
 */
public class MovementView {

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private MovementView() {
        // Utility class
    }

    /**
     * Handles movement between rooms with simplified logic.
     * Shows movement options and processes user input for navigation.
     *
     * @param map         the current game map
     * @param currentRoom the room the player is currently in
     * @param player      the specific player who is moving
     * @return the room the player moves to (or same room if staying/invalid move)
     */
    public static Room handleMovement(Map map, Room currentRoom, Player player) {
        Point currentPosition = player.getPosition();

        System.out.println(ConsoleColors.THEME_SUBTITLE + "Movement - " + ConsoleColors.THEME_HIGHLIGHT
                + player.getName() + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_INFO + "Current position: (" + currentPosition.x + ", "
                + currentPosition.y + ")" + ConsoleColors.RESET);

        // Compute availability per direction
        boolean northOpen = canMoveInDirection(currentRoom, map, currentPosition, Direction.NORTH);
        boolean southOpen = canMoveInDirection(currentRoom, map, currentPosition, Direction.SOUTH);
        boolean eastOpen = canMoveInDirection(currentRoom, map, currentPosition, Direction.EAST);
        boolean westOpen = canMoveInDirection(currentRoom, map, currentPosition, Direction.WEST);

        // Show available exits (simple list)
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\nAvailable exits:" + ConsoleColors.RESET);
        System.out.println((northOpen ? ConsoleColors.THEME_SUCCESS : ConsoleColors.THEME_MUTED) + "  North  "
                + (northOpen ? "[OPEN]" : "[CLOSED]") + ConsoleColors.RESET);
        System.out.println((southOpen ? ConsoleColors.THEME_SUCCESS : ConsoleColors.THEME_MUTED) + "  South  "
                + (southOpen ? "[OPEN]" : "[CLOSED]") + ConsoleColors.RESET);
        System.out.println((eastOpen ? ConsoleColors.THEME_SUCCESS : ConsoleColors.THEME_MUTED) + "  East   "
                + (eastOpen ? "[OPEN]" : "[CLOSED]") + ConsoleColors.RESET);
        System.out.println((westOpen ? ConsoleColors.THEME_SUCCESS : ConsoleColors.THEME_MUTED) + "  West   "
                + (westOpen ? "[OPEN]" : "[CLOSED]") + ConsoleColors.RESET);

        // Options (dynamic, with status)
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\nChoose a direction:" + ConsoleColors.RESET);
        System.out.println((northOpen ? ConsoleColors.THEME_TEXT : ConsoleColors.THEME_MUTED) + " 1. North  "
                + (northOpen ? "" : "(blocked)") + ConsoleColors.RESET);
        System.out.println((southOpen ? ConsoleColors.THEME_TEXT : ConsoleColors.THEME_MUTED) + " 2. South  "
                + (southOpen ? "" : "(blocked)") + ConsoleColors.RESET);
        System.out.println((eastOpen ? ConsoleColors.THEME_TEXT : ConsoleColors.THEME_MUTED) + " 3. East   "
                + (eastOpen ? "" : "(blocked)") + ConsoleColors.RESET);
        System.out.println((westOpen ? ConsoleColors.THEME_TEXT : ConsoleColors.THEME_MUTED) + " 4. West   "
                + (westOpen ? "" : "(blocked)") + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + " 5. Stay here" + ConsoleColors.RESET);

        Direction targetDirection = null;
        Point newPosition = new Point(currentPosition);

        while (true) {
            int choice = GameInputManager.readInt("-> Direction (1-5): ", 1, 5);
            if (choice == 5) {
                System.out.println(ConsoleColors.THEME_WARNING + player.getName() + " stays in the current room."
                        + ConsoleColors.RESET);
                return currentRoom;
            }
            if (choice == 1 && northOpen) {
                targetDirection = Direction.NORTH;
                newPosition.y--;
                break;
            }
            if (choice == 2 && southOpen) {
                targetDirection = Direction.SOUTH;
                newPosition.y++;
                break;
            }
            if (choice == 3 && eastOpen) {
                targetDirection = Direction.EAST;
                newPosition.x++;
                break;
            }
            if (choice == 4 && westOpen) {
                targetDirection = Direction.WEST;
                newPosition.x--;
                break;
            }
            System.out.println(ConsoleColors.THEME_ERROR + "That passage is blocked. Choose an available exit."
                    + ConsoleColors.RESET);
        }

        // Try to move
        Room newRoom = attemptMovement(map, currentRoom, newPosition, targetDirection, player);
        return newRoom;
    }

    /**
     * Attempts to move a player to a new position.
     *
     * @param map         the game map
     * @param currentRoom the current room
     * @param newPosition target position
     * @param direction   movement direction
     * @param player      the player attempting to move
     * @return the room after movement (current if movement failed)
     */
    private static Room attemptMovement(Map map, Room currentRoom, Point newPosition, Direction direction,
            Player player) {

        // Check boundaries
        if (newPosition.x < 0 || newPosition.x >= map.getXSize() ||
                newPosition.y < 0 || newPosition.y >= map.getYSize()) {
            System.out.println(ConsoleColors.RED + "Cannot move outside dungeon boundaries!" + ConsoleColors.RESET);
            return currentRoom;
        }

        // Check if there's a door in that direction
        if (currentRoom.getDoors() == null || !currentRoom.getDoors().containsKey(direction)) {
            System.out.println(ConsoleColors.RED + "No passage in that direction!" + ConsoleColors.RESET);
            return currentRoom;
        }

        Entrance entrance = currentRoom.getDoors().get(direction);
        if (entrance == null || !entrance.isOpen()) {
            System.out.println(ConsoleColors.RED + "The passage is blocked!" + ConsoleColors.RESET);
            return currentRoom;
        }

        // Check if target room exists
        Room targetRoom = map.getWorldGrid()[newPosition.x][newPosition.y];
        if (targetRoom == null) {
            System.out.println(ConsoleColors.RED + "There is solid rock in that direction!" + ConsoleColors.RESET);
            return currentRoom;
        }

        // Move successful
        System.out.println(ConsoleColors.GREEN + player.getName() + " moves " + direction.name().toLowerCase() +
                " to (" + newPosition.x + ", " + newPosition.y + ")" + ConsoleColors.RESET);

        player.setPosition(new Point(newPosition));
        displayRoomInfo(targetRoom);

        return targetRoom;
    }

    /**
     * Shows available movement directions from the current room.
     *
     * @param currentRoom     the room to check for available exits
     * @param map             the game map for boundary checking
     * @param currentPosition current player position
     */
    public static void showAvailableDirections(Room currentRoom, Map map, Point currentPosition) {
        // Retained for compatibility; now rendered inline in handleMovement with richer
        // layout
        boolean any = false;
        System.out.println(ConsoleColors.THEME_SUBTITLE + "Available exits:" + ConsoleColors.RESET);
        if (currentRoom.getDoors() != null) {
            if (canMoveInDirection(currentRoom, map, currentPosition, Direction.NORTH)) {
                System.out.println("  North");
                any = true;
            }
            if (canMoveInDirection(currentRoom, map, currentPosition, Direction.SOUTH)) {
                System.out.println("  South");
                any = true;
            }
            if (canMoveInDirection(currentRoom, map, currentPosition, Direction.EAST)) {
                System.out.println("  East");
                any = true;
            }
            if (canMoveInDirection(currentRoom, map, currentPosition, Direction.WEST)) {
                System.out.println("  West");
                any = true;
            }
        }
        if (!any)
            System.out.println(ConsoleColors.THEME_MUTED + "  No exits available" + ConsoleColors.RESET);
    }

    /**
     * Checks if movement is possible in a given direction.
     *
     * @param currentRoom     the current room
     * @param map             the game map
     * @param currentPosition current position
     * @param direction       direction to check
     * @return true if movement is possible
     */
    private static boolean canMoveInDirection(Room currentRoom, Map map, Point currentPosition, Direction direction) {
        // Calculate target position
        Point targetPosition = new Point(currentPosition);
        switch (direction) {
            case NORTH:
                targetPosition.y--;
                break;
            case SOUTH:
                targetPosition.y++;
                break;
            case EAST:
                targetPosition.x++;
                break;
            case WEST:
                targetPosition.x--;
                break;
        }

        // Check boundaries
        if (targetPosition.x < 0 || targetPosition.x >= map.getXSize() ||
                targetPosition.y < 0 || targetPosition.y >= map.getYSize()) {
            return false;
        }

        // Check if door exists and is open
        if (currentRoom.getDoors() != null && currentRoom.getDoors().containsKey(direction)) {
            Entrance entrance = currentRoom.getDoors().get(direction);
            if (entrance != null && entrance.isOpen()) {
                // Check if target room exists
                Room targetRoom = map.getWorldGrid()[targetPosition.x][targetPosition.y];
                return targetRoom != null;
            }
        }

        return false;
    }

    /**
     * Displays basic room information.
     *
     * @param currentRoom the room to display information about
     */
    public static void displayRoomInfo(Room currentRoom) {
        System.out.println(ConsoleColors.CYAN_BOLD + "\n=== ROOM INFO ===" + ConsoleColors.RESET);

        if (currentRoom.isCleared()) {
            System.out.println(ConsoleColors.GREEN + "This room has been cleared" + ConsoleColors.RESET);
        } else {
            System.out.println(ConsoleColors.YELLOW + "This room may contain dangers" + ConsoleColors.RESET);
        }

        displayRoomContents(currentRoom);
        System.out.println();
    }

    /**
     * Displays simplified contents of the current room.
     *
     * @param room the room to analyze
     */
    private static void displayRoomContents(Room room) {
        boolean hasContent = false;

        // Check for monsters
        if (room.getEntities() != null && !room.getEntities().isEmpty()) {
            long monsters = room.getEntities().stream()
                    .filter(e -> e instanceof Monster && e.getHealth() != null && e.getHealth() > 0)
                    .count();

            if (monsters > 0) {
                System.out.println(ConsoleColors.RED + "Monsters present: " + monsters + ConsoleColors.RESET);
                hasContent = true;
            }

            long npcs = room.getEntities().stream()
                    .filter(e -> !(e instanceof Monster) && !(e instanceof Player))
                    .count();

            if (npcs > 0) {
                System.out.println(ConsoleColors.BLUE + "NPCs present: " + npcs + ConsoleColors.RESET);
                hasContent = true;
            }
        }

        // Check for chests
        if (room.getChests() != null && !room.getChests().isEmpty()) {
            System.out
                    .println(ConsoleColors.YELLOW + "Chests present: " + room.getChests().size() + ConsoleColors.RESET);
            hasContent = true;
        }

        // Check for traps
        if (room.getTrap() != null) {
            System.out.println(ConsoleColors.RED + "Trap detected!" + ConsoleColors.RESET);
            hasContent = true;
        }

        if (!hasContent) {
            System.out.println("The room appears empty");
        }
    }

    /**
     * Handles movement for all players in the party.
     * Each player decides individually where to move.
     *
     * @param map         the current game map
     * @param currentRoom the room where movement starts
     * @param party       the party of players
     * @return the room where the last player ended up
     */
    public static Room handlePartyMovement(Map map, Room currentRoom, Party party) {
        System.out.println(ConsoleColors.CYAN_BOLD + "\n=== PARTY MOVEMENT ===" + ConsoleColors.RESET);
        System.out.println("Each player moves individually.");

        Room lastRoom = currentRoom;

        for (Player player : party.getPlayers()) {
            if (player.getHealth() <= 0) {
                System.out.println(ConsoleColors.RED + player.getName() + " is unconscious and cannot move."
                        + ConsoleColors.RESET);
                continue;
            }

            Room playerRoom = findPlayerRoom(map, player);
            if (playerRoom == null) {
                playerRoom = currentRoom;
            }

            lastRoom = handleMovement(map, playerRoom, player);
            System.out.println();
        }

        return lastRoom;
    }

    /**
     * Finds the room where a specific player is currently located.
     *
     * @param map    the game map
     * @param player the player to locate
     * @return the room containing the player, or null if not found
     */
    private static Room findPlayerRoom(Map map, Player player) {
        Point playerPosition = player.getPosition();

        // Check if position is valid
        if (playerPosition.x >= 0 && playerPosition.x < map.getXSize() &&
                playerPosition.y >= 0 && playerPosition.y < map.getYSize()) {
            return map.getWorldGrid()[playerPosition.x][playerPosition.y];
        }

        return null;
    }
}
