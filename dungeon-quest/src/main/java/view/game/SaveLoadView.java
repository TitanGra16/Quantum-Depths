package view.game;

import view.utils.ConsoleColors;
import view.utils.GameInputManager;
import view.ConsoleView;

import java.io.File;
import java.nio.file.Paths;

import service.impl.GameService;
import service.impl.GameStateService;

/**
 * View class for handling save and load game functionality user interface.
 */
public class SaveLoadView {

    private SaveLoadView() {
        // Utility class
    }

    /**
     * Displays the save/load menu and handles user interaction.
     */
    public static void showSaveLoadMenu() {
        boolean exit = false;
        while (!exit) {
            GameView.clearPrint();
            System.out.println(ConsoleColors.GREEN_BOLD + "\n=== SAVE/LOAD GAME ===" + ConsoleColors.RESET);

            int choice = MenuView.showSaveLoadMenu();
            switch (choice) {
                case 1 -> showSaveGame();
                case 2 -> showLoadGame();
                case 3 -> showDeleteSave();
                case 4 -> exit = true;
                default -> {
                    System.out.println(ConsoleColors.RED + "Invalid option. Try again." + ConsoleColors.RESET);
                    ConsoleView.pressEnterToContinue();
                }
            }
        }
    }

    /**
     * Displays the save game interface.
     */
    private static void showSaveGame() {
        GameView.clearPrint();
        System.out.println(ConsoleColors.CYAN_BOLD + "\n=== SAVE GAME ===" + ConsoleColors.RESET);

        System.out.println(ConsoleColors.WHITE + "Enter save name (or type 'cancel' to cancel):" + ConsoleColors.RESET);
        String saveName = GameInputManager.readLine().trim();

        if (!saveName.isEmpty() && !saveName.equalsIgnoreCase("cancel")) {
            if (MenuView.showConfirmationMenu("save the game as '" + saveName + "'")) {
                boolean success = GameStateService.saveGameStateWithName(
                        GameService.getCurrentGameState(), saveName);
                if (success) {
                    System.out.println(ConsoleColors.GREEN + "\nGame saved successfully!" + ConsoleColors.RESET);
                } else {
                    System.out.println(ConsoleColors.RED + "\nFailed to save game!" + ConsoleColors.RESET);
                }
                ConsoleView.pressEnterToContinue();
            }
        } else if (saveName.equalsIgnoreCase("cancel")) {
            System.out.println(ConsoleColors.YELLOW + "\nSave cancelled." + ConsoleColors.RESET);
            ConsoleView.pressEnterToContinue();
        }
    }

    /**
     * Displays the load game interface.
     */
    private static void showLoadGame() {
        GameView.clearPrint();
        System.out.println(ConsoleColors.CYAN_BOLD + "\n=== LOAD GAME ===" + ConsoleColors.RESET);

        String[] saves = GameStateService.listSaveFiles();
        if (saves.length == 0) {
            System.out.println(ConsoleColors.YELLOW + "\nNo saved games found." + ConsoleColors.RESET);
            ConsoleView.pressEnterToContinue();
            return;
        }

        System.out.println(ConsoleColors.WHITE + "Available saves:" + ConsoleColors.RESET);
        for (int i = 0; i < saves.length; i++) {
            System.out.println((i + 1) + ". " + saves[i]);
        }
        System.out.println("0. Cancel");

        int choice = GameInputManager.readInt(
                ConsoleColors.WHITE + "Select save to load: " + ConsoleColors.RESET,
                0, saves.length);

        if (choice == 0) {
            System.out.println(ConsoleColors.YELLOW + "\nLoad cancelled." + ConsoleColors.RESET);
            ConsoleView.pressEnterToContinue();
            return;
        }

        String selectedSave = saves[choice - 1];
        if (MenuView.showConfirmationMenu("load the game '" + selectedSave + "'")) {
            boolean success = GameService.loadGame(selectedSave);
            if (success) {
                System.out.println(ConsoleColors.GREEN + "\nGame loaded successfully!" + ConsoleColors.RESET);
            } else {
                System.out.println(ConsoleColors.RED + "\nFailed to load game!" + ConsoleColors.RESET);
            }
            ConsoleView.pressEnterToContinue();
        }
    }

    /**
     * Displays the delete save interface.
     */
    private static void showDeleteSave() {
        GameView.clearPrint();
        System.out.println(ConsoleColors.CYAN_BOLD + "\n=== DELETE SAVE ===" + ConsoleColors.RESET);

        String[] saves = GameStateService.listSaveFiles();
        if (saves.length == 0) {
            System.out.println(ConsoleColors.YELLOW + "\nNo saved games found." + ConsoleColors.RESET);
            ConsoleView.pressEnterToContinue();
            return;
        }

        System.out.println(ConsoleColors.WHITE + "Available saves:" + ConsoleColors.RESET);
        for (int i = 0; i < saves.length; i++) {
            System.out.println((i + 1) + ". " + saves[i]);
        }
        System.out.println("0. Cancel");

        int choice = GameInputManager.readInt(
                ConsoleColors.WHITE + "Select save to delete: " + ConsoleColors.RESET,
                0, saves.length);

        if (choice == 0) {
            System.out.println(ConsoleColors.YELLOW + "\nDelete cancelled." + ConsoleColors.RESET);
            ConsoleView.pressEnterToContinue();
            return;
        }

        String selectedSave = saves[choice - 1];
        if (MenuView.showConfirmationMenu("delete save '" + selectedSave + "'")) {
            try {
                File saveFile = Paths.get("data", "saves", selectedSave + ".json").toFile();
                if (saveFile.exists() && saveFile.delete()) {
                    System.out.println(ConsoleColors.GREEN + "\nSave deleted successfully!" + ConsoleColors.RESET);
                } else {
                    System.out.println(ConsoleColors.RED + "\nFailed to delete save!" + ConsoleColors.RESET);
                }
            } catch (Exception e) {
                System.out
                        .println(ConsoleColors.RED + "\nError deleting save: " + e.getMessage() + ConsoleColors.RESET);
            }
            ConsoleView.pressEnterToContinue();
        }
    }
}