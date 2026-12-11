package runner;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.Party;
import service.impl.GameManager;
import service.impl.GameService;
import view.game.GameView;
import view.game.MenuView;
import view.player.PartyCreationView;
import view.utils.ConsoleColors;
import view.utils.GameInputManager;
import view.ConsoleView;

/**
 * Main runner class for the Dungeon Quest application.
 * Handles application lifecycle and main menu interactions.
 */
public class Runner {

    private static final Logger LOGGER = LogManager.getLogger(Runner.class);

    /**
     * Default constructor for Runner.
     * Main runner class for the application.
     */
    public Runner() {
        // Default constructor
    }

    /**
     * Main entry point for the application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        System.out.println("=== UNIVAQ DUNGEON QUEST ===");
        System.out.println("Starting Quantum Depths...\n");

        try {
            // Initialize the game and show intro
            GameView.showGameIntro();

            // Main application loop
            boolean appRunning = true;
            while (appRunning) {
                int choice = MenuView.showMainMenu();

                switch (choice) {
                case 1:
                    // New Game - start with party creation
                    int difficulty = MenuView.showDifficultyMenu();
                    Party newParty = PartyCreationView.createNewParty();
                    applyDifficultyModifiers(newParty, difficulty);
                    boolean gameStarted = GameService.startNewGame(newParty);
                    if (gameStarted) {
                        LOGGER.info("New game started successfully with party.");
                        System.out.println("Game started successfully with your party!");
                        GameManager.runGameLoop();
                    } else {
                        System.out.println("Failed to start the game. Please try again.");
                    }
                    break;
                case 2:
                    // Load Game - use advanced SaveLoadView system
                    String[] availableSaves = GameService.listSaveFiles();
                    if (availableSaves.length > 0) {
                        // Show list of available saves
                        System.out.println(ConsoleColors.CYAN_BOLD + "\n=== LOAD GAME ===" + ConsoleColors.RESET);
                        System.out.println(ConsoleColors.WHITE + "Available saves:" + ConsoleColors.RESET);

                        for (int i = 0; i < availableSaves.length; i++) {
                            System.out.println(
                                ConsoleColors.WHITE + (i + 1) + ". " + availableSaves[i] + ConsoleColors.RESET);
                        }
                        System.out.println(ConsoleColors.WHITE + "0. Cancel" + ConsoleColors.RESET);

                        int loadChoice = GameInputManager.readInt("-> Select save to load: ", 0,
                                         availableSaves.length);

                        if (loadChoice > 0) {
                            String selectedSave = availableSaves[loadChoice - 1];
                            boolean loaded = GameService.loadGame(selectedSave);
                            if (loaded) {
                                LOGGER.info("Game '{}' loaded successfully.", selectedSave);
                                System.out.println(
                                    ConsoleColors.GREEN + "Game loaded successfully!" + ConsoleColors.RESET);
                                // Delegate to GameManager for all game logic
                                GameManager.runGameLoop();
                            } else {
                                System.out
                                .println(ConsoleColors.RED + "Failed to load game." + ConsoleColors.RESET);
                            }
                        } else {
                            System.out.println(ConsoleColors.YELLOW + "Load cancelled." + ConsoleColors.RESET);
                        }
                    } else {
                        System.out.println(ConsoleColors.YELLOW + "No saved games found." + ConsoleColors.RESET);
                        ConsoleView.pressEnterToContinue();
                    }
                    break;
                case 3:
                    // Exit
                    appRunning = false;
                    LOGGER.info("Application exit requested by user.");
                    MenuView.showExitBanner();
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
                    break;
                }

                // Small delay to prevent rapid looping
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }

        } catch (Exception e) {
            LOGGER.error("Critical error in application: {}", e.getMessage(), e);
            System.err.println("An error occurred while running the game: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Clean up resources
            GameInputManager.closeScanner();
            LOGGER.info("Application shutdown completed.");
        }
    }

    /**
     * Applies difficulty-based stat adjustments to the freshly created party.
     * Difficulty levels: 1=EASY (bonuses), 2=NORMAL (no change), 3=HARD
     * (penalties).
     * This keeps adjustments simple and visible at game start.
     *
     * @param party      the party to modify
     * @param difficulty chosen difficulty level
     */
    private static void applyDifficultyModifiers(Party party, int difficulty) {
        if (party == null || party.getPlayers() == null)
            return;

        double hpFactor = 1.0;
        int strDelta = 0;
        int defDelta = 0;
        int manaDelta = 0;

        switch (difficulty) {
        case 1 -> { // EASY
                hpFactor = 1.15;
                strDelta = 2;
                defDelta = 2;
                manaDelta = 5;
                // keep log minimal
            }
        case 2 -> {
                // no modifiers
            }
        case 3 -> { // HARD
                hpFactor = 0.9;
                strDelta = -2;
                defDelta = -2;
                manaDelta = -5;
                // keep log minimal
            }
            default -> {
            }
        }

        for (var p : party.getPlayers()) {
            if (p == null)
                continue;
            if (p.getHealth() != null)
                p.setHealth(Math.max(1, (int) Math.round(p.getHealth() * hpFactor)));
            if (p.getStrength() != null)
                p.setStrength(Math.max(1, p.getStrength() + strDelta));
            if (p.getDefense() != null)
                p.setDefense(Math.max(1, p.getDefense() + defDelta));
            if (p.getMana() != null)
                p.setMana(Math.max(1, p.getMana() + manaDelta));
        }

        // Stats adjusted silently
    }
}
