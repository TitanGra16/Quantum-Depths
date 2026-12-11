package view.exploration;

import datamodel.Monster;
import datamodel.Room;
import view.utils.ConsoleColors;

/**
 * View class for handling room exploration user interface displays and
 * interactions.
 */
public class RoomView {

    private RoomView() {
        // Utility class
    }

    /**
     * Shows room exploration context for peaceful exploration.
     * Displays traps and chests information without monster details.
     *
     * @param room the room to show context for
     */
    public static void showRoomExplorationContext(Room room) {
        var chests = service.impl.RoomService.getChests(room);
        var trap = room.getTrap();

        if (trap != null && !trap.isTriggered()) {
            System.out.println(ConsoleColors.YELLOW + "You sense danger nearby..." + ConsoleColors.RESET);
        }

        if (!chests.isEmpty()) {
            System.out.println(ConsoleColors.GREEN + "You notice " + chests.size() + " chest(s) in this area."
                    + ConsoleColors.RESET);
        }

        if (chests.isEmpty() && (trap == null || trap.isTriggered())) {
            System.out.println(ConsoleColors.GREY + "This area appears to be empty." + ConsoleColors.RESET);
        }
    }

    /**
     * Compact reusable summary for a room (entities, chests, trap, status).
     * Centralizes repeated printing logic for exploration views.
     * 
     * @param room room to summarize
     */
    public static void renderCompactSummary(Room room) {
        // Status
        System.out.println((room.isCleared() ? ConsoleColors.GREEN + "Status: Cleared"
                : ConsoleColors.YELLOW + "Status: Unexplored") + ConsoleColors.RESET);

        // Entities
        if (room.getEntities() != null && !room.getEntities().isEmpty()) {
            long aliveMonsters = room.getEntities().stream()
                    .filter(e -> e instanceof Monster && e.getHealth() != null && e.getHealth() > 0).count();
            long others = room.getEntities().stream().filter(e -> !(e instanceof Monster)).count();
            if (aliveMonsters > 0) {
                System.out.println(ConsoleColors.RED + "Hostile creatures: " + aliveMonsters + ConsoleColors.RESET);
            }
            if (others > 0) {
                System.out.println(ConsoleColors.CYAN + "Other entities: " + others + ConsoleColors.RESET);
            }
        }

        // Chests
        if (!room.getChests().isEmpty()) {
            System.out.println(ConsoleColors.YELLOW + "Chests: " + room.getChests().size() + ConsoleColors.RESET);
        }

        // Trap
        if (room.getTrap() != null) {
            String trapInfo = room.getTrap().isTriggered() ? ConsoleColors.GREY + "Trap (triggered)"
                    : ConsoleColors.RED + "Trap detected";
            System.out.println(trapInfo + ConsoleColors.RESET);
        }
    }
}
