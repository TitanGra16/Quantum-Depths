package service.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

import datamodel.GameState;
import datamodel.Map;
import datamodel.Merchant;
import datamodel.Monster;
import datamodel.Party;
import datamodel.Randomizer;
import datamodel.Room;
import datamodel.enums.GameStatus;

/**
 * Service for managing the game.
 *
 * @author [Giuseppe Maglione]
 */
public class GameService {

    private static final Logger LOGGER = LogManager.getLogger(GameService.class);

    // Increased chance to find a wandering merchant in non-hostile rooms
    private static final double MERCHANT_SPAWN_PROBABILITY = 0.35; // was 0.15

    private static Randomizer randomizer;
    private static GameStatus currentStatus = GameStatus.MENU;
    private static Map currentMap;
    private static GameState currentGameState;

    private GameService() {
    }

    /**
     * Starts a new game with the given party.
     *
     * @param party the party of players
     * @return true if game started successfully
     */
    public static boolean startNewGame(Party party) {
        LOGGER.info("Starting new game...");
        try {
            currentStatus = GameStatus.PLAYING;
            initializeRandomizer();
            if (!loadMap()) {
                return false;
            }

            currentGameState = GameStateService.initializeGame(party, currentMap);

            LOGGER.info("Game started successfully!");
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to start new game: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Starts a new game.
     */
    public static void startGame() {
        LOGGER.info("Starting new game...");
        currentStatus = GameStatus.PLAYING;
        initializeRandomizer();
        loadMap();
        LOGGER.info("Game started successfully!");
    }

    /**
     * Ends the current game.
     */
    public static void endGame() {
        LOGGER.info("Ending game...");
        currentStatus = GameStatus.MENU;
        currentMap = null;
        currentGameState = null;
        LOGGER.info("Game ended.");
    }

    /**
     * Loads the game map.
     *
     * @return true if map loaded successfully
     */
    public static boolean loadMap() {
        LOGGER.info("Loading map...");
        try {

            // For simplicity, we create a new map with a 5x5 grid.
            // In a real application, this would load from a file
            currentMap = new Map(5, 5);
            Room[][] grid = new Room[5][5];

            for (int i = 0; i < 5; i++) {
                for (int j = 0; j < 5; j++) {
                    // Use RandomizerService to create completely random rooms
                    grid[i][j] = RandomizerService.randomizeRoom();

                    LOGGER.info("Generated room [{}][{}] with {} entities, {} chests, trap: {}",
                                i, j,
                                grid[i][j].getEntities().size(),
                                grid[i][j].getChests().size(),
                                grid[i][j].getTrap() != null);
                }
            }

            // Prepare the starting room (0,0) since players start there
            if (grid[0][0] != null) {
                grid[0][0].getChests().clear();
                grid[0][0].setTrap(null);
                grid[0][0].setCleared(true);
                // Add a guaranteed friendly merchant at the starting position (0,0)
                try {
                    Merchant startingMerchant = RandomizerService.randomizeMerchant();
                    startingMerchant.setName("Starting Merchant");
                    grid[0][0].getEntities().add(startingMerchant);
                    LOGGER.info("Starting room [0][0] prepared and merchant added with {} items",
                                startingMerchant.getSellableItems() == null ? 0
                                : startingMerchant.getSellableItems().size());
                } catch (Exception ex) {
                    LOGGER.warn("Failed to add starting merchant at [0][0]: {}", ex.getMessage());
                }
            }

            currentMap.setWorldGrid(grid);

            // Add additional random content using RandomizerService directly
            for (int i = 0; i < 5; i++) {
                for (int j = 0; j < 5; j++) {
                    if (i == 0 && j == 0)
                        continue; // Skip starting room
                    Room room = grid[i][j];
                    if (room != null) {
                        // 30% chance to add an extra chest
                        if (Math.random() < 0.3) {
                            room.getChests().add(RandomizerService.randomizeChest());
                            LOGGER.debug("Added extra chest to room [{}][{}]", i, j);
                        }

                        // 25% chance to add extra monsters
                        if (Math.random() < 0.25) {
                            room.getEntities().add(RandomizerService.randomizeMonster());
                            LOGGER.debug("Added extra monster to room [{}][{}]", i, j);
                        }

                        // 20% chance to add/replace trap if none exists
                        if (room.getTrap() == null && Math.random() < 0.2) {
                            room.setTrap(RandomizerService.randomizeTrap());
                            LOGGER.debug("Added extra trap to room [{}][{}]", i, j);
                        }

                        // Chance to add a merchant (non-hostile NPC) if room has no monsters
                        boolean hasMonsters = room.getEntities().stream().anyMatch(e -> e instanceof Monster);
                        if (!hasMonsters && Math.random() < MERCHANT_SPAWN_PROBABILITY) {
                            Merchant merchant = RandomizerService.randomizeMerchant();
                            merchant.setName("Wandering Merchant");
                            room.getEntities().add(merchant);
                            LOGGER.debug("Added merchant to room [{}][{}] with {} items", i, j,
                                         merchant.getSellableItems() == null ? 0 : merchant.getSellableItems().size());
                        }
                    }
                }
            }

            // Generate a main map-wide quest
            QuestService.initializeMapQuest(currentMap);

            LOGGER.info(
                "Map loaded successfully with MAXIMUM randomized content using RandomizerService + MapService!");
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to load map: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Initializes the game randomizer.
     */
    public static void initializeRandomizer() {
        LOGGER.info("Initializing randomizer...");
        randomizer = new Randomizer(20);
        LOGGER.info("Randomizer initialized.");
    }

    /**
     * Adds dice advantage to the randomizer.
     */
    public static void addDiceAdvantage() {
        if (randomizer != null) {
            randomizer.setAdvantage(true);
            randomizer.setDisadvantage(false);
            LOGGER.info("Dice advantage added.");
        }
    }

    /**
     * Adds dice disadvantage to the randomizer.
     */
    public static void addDiceDisadvantage() {
        if (randomizer != null) {
            randomizer.setDisadvantage(true);
            randomizer.setAdvantage(false);
            LOGGER.info("Dice disadvantage added.");
        }
    }

    /**
     * Returns the current game status.
     *
     * @return the current GameStatus
     */
    public static GameStatus getCurrentStatus() {
        return currentStatus;
    }

    /**
     * Returns the current game map.
     *
     * @return the current Map
     */
    public static Map getCurrentMap() {
        return currentMap;
    }

    /**
     * Returns the current Randomizer instance.
     *
     * @return the current Randomizer
     */
    public static Randomizer getRandomizer() {
        return randomizer;
    }

    /**
     * Returns the current game state.
     *
     * @return the current GameState
     */
    public static GameState getCurrentGameState() {
        return currentGameState;
    }

    /**
     * Saves the current game state.
     *
     * @return true if saved successfully, false otherwise
     */
    public static boolean saveGame() {
        if (currentGameState == null) {
            LOGGER.warn("No game state to save");
            return false;
        }
        try {
            FileServiceImpl.getInstance().save(currentGameState); // default path managed by FileServiceImpl
            LOGGER.info("Game saved successfully");
            return true;
        } catch (RuntimeException ex) {
            LOGGER.error("Failed to save game: {}", ex.getMessage(), ex);
            return false;
        }
    }

    /**
     * Saves the current game state with a specific name.
     *
     * @param saveName The name for the save file
     * @return true if saved successfully, false otherwise
     */

    // Completed: use save factory (FileServiceImpl) instead of GameStateService
    public static boolean saveGame(String saveName) {
        if (currentGameState == null) {
            LOGGER.warn("No game state to save");
            return false;
        }
        try {
            Path path = GameStateService.resolveSaveFilePath(Paths.get("data"), saveName);
            FileServiceImpl.getInstance().save(currentGameState, path);
            LOGGER.info("Game saved successfully as: {}", saveName);
            return true;
        } catch (InvalidPathException ex) {
            LOGGER.error("Invalid save name or path for game state: {}", saveName, ex);
            return false;
        } catch (RuntimeException ex) {
            LOGGER.error("Failed to save game as '{}': {}", saveName, ex.getMessage(), ex);
            return false;
        }
    }

    /**
     * Loads a saved game.
     *
     * @return true if loaded successfully, false otherwise
     */
    public static boolean loadGame() {
        LOGGER.info("Loading saved game...");

        try {
            Path filePath = Paths.get("data", "savegame.json");
            GameState loadedState = new GameState();
            FileServiceImpl.getInstance().load(loadedState, filePath);

            currentGameState = loadedState;
            currentMap = loadedState.getCurrentMap();
            currentStatus = loadedState.getGameStatus();

            boolean restored = GameStateService.restoreGameState(currentGameState);
            if (restored) {
                LOGGER.info("Game loaded successfully");
                return true;
            }
            LOGGER.error("Failed to restore game after loading");
            return false;
        } catch (InvalidPathException ex) {
            LOGGER.error("Invalid default save path", ex);
            return false;
        } catch (RuntimeException ex) {
            LOGGER.error("Failed to load game: {}", ex.getMessage(), ex);
            return false;
        }
    }

    /**
     * Loads a saved game with a specific name.
     *
     * @param saveName The name of the save file to load
     * @return true if loaded successfully, false otherwise
     */
    public static boolean loadGame(String saveName) {
        LOGGER.info("Loading saved game: {}", saveName);

        try {
            Path filePath = GameStateService.resolveSaveFilePath(Paths.get("data"), saveName);
            GameState loadedState = new GameState();
            FileServiceImpl.getInstance().load(loadedState, filePath);

            currentGameState = loadedState;
            currentMap = loadedState.getCurrentMap();
            currentStatus = loadedState.getGameStatus();

            boolean restored = GameStateService.restoreGameState(currentGameState);
            if (restored) {
                LOGGER.info("Game loaded successfully: {}", saveName);
                return true;
            }
            LOGGER.error("Failed to restore game after loading: {}", saveName);
            return false;
        } catch (InvalidPathException ex) {
            LOGGER.error("Invalid save path for game: {}", saveName, ex);
            return false;
        } catch (RuntimeException ex) {
            LOGGER.error("Failed to load game '{}': {}", saveName, ex.getMessage(), ex);
            return false;
        }
    }

    /**
     * Updates the game state and checks for win/lose conditions.
     *
     * @return true if the game continues, false if it ended
     */
    public static boolean updateGameState() {
        if (currentGameState == null) {
            return false;
        }

        boolean continues = GameStateService.updateGameState(currentGameState);
        currentStatus = currentGameState.getGameStatus();

        return continues;
    }

    /**
     * Checks if there is a saved game available.
     *
     * @return true if a saved game exists, false otherwise
     */
    public static boolean hasSavedGame() {
        try {
            Path filePath = Paths.get("data", "savegame.json");
            return Files.exists(filePath);
        } catch (InvalidPathException ex) {
            LOGGER.error("Invalid default save path", ex);
            return false;
        }
    }

    /**
     * Lists all available save files.
     *
     * @return Array of save file names
     */
    public static String[] listSaveFiles() {
        try {
            Path savePath = Paths.get("data");
            if (!Files.isDirectory(savePath)) {
                return new String[0];
            }
            try (Stream<Path> files = Files.list(savePath)) {
                return files
                       .filter(Files::isRegularFile)
                       .map(path -> path.getFileName().toString())
                       .filter(fileName -> fileName.endsWith(".json"))
                       .map(fileName -> fileName.substring(0, fileName.length() - 5))
                       .sorted()
                       .toArray(String[]::new);
            }
        } catch (IOException | InvalidPathException | SecurityException ex) {
            LOGGER.error("Error listing save files: {}", ex.getMessage(), ex);
            return new String[0];
        }
    }
}