package view.game;

import view.utils.ConsoleColors;
import datamodel.Entity;
import datamodel.Map;
import datamodel.Player;
import datamodel.Room;
import view.ConsoleView;

/**
 * ConsoleView class for the Dungeon Quest application.
 * This class is intended to handle console-based interactions
 * and display information to the user.
 */

public class GameView {

    /**
     * Private constructor to prevent instantiation of this utility class.
     * All methods in this class are static and should be accessed directly.
     */
    private GameView() {
        // Utility class
    }

    /**
     * Displays the game introduction.
     * Clears the console and shows the welcome message.
     */
    public static void showGameIntro() {
        clearPrint();
        ConsoleView.boxedTitle("QUANTUM DEPTHS INITIALIZING", ConsoleColors.THEME_TITLE);
        System.out.println(
                ConsoleColors.THEME_MUTED + "Tip: Create a balanced party. Mages love mana!" + ConsoleColors.RESET);
        ConsoleView.pressEnterToContinue();
        clearPrint();
    }

    /**
     * Prints the game map showing the player's position and room layout.
     *
     * @param map    the game map to display
     * @param player the player whose position to highlight
     */
    public static void printMap(Map map, Player player) {
        Room[][] grid = map.getWorldGrid();
        int xSize = map.getXSize();
        int ySize = map.getYSize();

        // Bordo superiore
        System.out.print("+");
        for (int x = 0; x < xSize; x++)
            System.out.print("---+");
        System.out.println();

        for (int y = 0; y < ySize; y++) {
            System.out.print("|");
            for (int x = 0; x < xSize; x++) {
                if (player.getPosition().x == x && player.getPosition().y == y) {
                    System.out.print(ConsoleColors.YELLOW_BOLD + " P " + ConsoleColors.RESET + "|"); // Player
                } else if (grid[x][y] != null) {
                    if (grid[x][y].isCleared()) {
                        System.out.print(ConsoleColors.BLUE_BOLD + " C " + ConsoleColors.RESET + "|"); // Stanza pulita
                        // (C = Cleared)
                    } else {
                        System.out.print(ConsoleColors.GREEN_BOLD + "   " + ConsoleColors.RESET + "|"); // Stanza
                        // normale
                    }
                } else {
                    System.out.print("   |"); // Spazio vuoto
                }
            }
            System.out.println();

            // Bordo tra le righe
            System.out.print("+");
            for (int x = 0; x < xSize; x++)
                System.out.print("---+");
            System.out.println();
        }
    }

    /**
     * Prints detailed information about a room including entities and objects.
     *
     * @param room the room to display information about
     */
    public static void printRoomInfo(Room room) {
        System.out.println(ConsoleColors.GREEN_BOLD + "Room Information" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.WHITE + "====================" + ConsoleColors.RESET);
        if (room.getEntities().isEmpty()) {
            System.out.println("No entities in this room.");
        } else {
            room.getEntities().forEach(entity -> System.out.println("- " + entity.getName()));
        }
        if (room.getChests().isEmpty()) {
            System.out.println("No chests in this room.");
        } else {
            room.getChests().forEach(chest -> System.out.println(room.getChests().size() + " Chests"));
        }
        System.out.println(ConsoleColors.WHITE + "====================" + ConsoleColors.RESET);
        ConsoleView.pressEnterToContinue();
    }

    /**
     * Prints the combat status of two entities showing their health and stats.
     *
     * @param attacker the attacking entity
     * @param defender the defending entity
     */
    public static void printCombatStatus(Entity attacker, Entity defender) {
        System.out.println(ConsoleColors.GREEN_BOLD + "Combat Status" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.WHITE + "====================" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.RED + attacker.getName() + "(attacker) vs " + defender.getName()
                + "(defender)!" + ConsoleColors.RESET);
        System.out.println(attacker.getName() + " has " + attacker.getHealth() + " HP remaining.");
        System.out.println(defender.getName() + " has " + defender.getHealth() + " HP remaining.");
        System.out.println(ConsoleColors.WHITE + "====================" + ConsoleColors.RESET);
        ConsoleView.pressEnterToContinue();
    }

    /**
     * Clear the console and print the text
     */
    public static void clearPrint() {
        // Clear the console
        System.out.print("\033[H\033[2J");
        System.out.flush();

    }

    /**
     * Main method for testing the GameView class.
     * Currently empty and used only for testing purposes.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {

    }
}
