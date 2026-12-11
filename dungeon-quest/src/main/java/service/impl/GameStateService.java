package service.impl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.InvalidPathException;
import java.util.stream.Stream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.GameState;
import datamodel.Map;
import datamodel.Party;
import datamodel.Monster;
import datamodel.Player;
import datamodel.Quest;
import datamodel.Room;
import datamodel.enums.GameStatus;

import java.awt.Point;

/**
 * Service class for managing the game state, including player movement, game
 * initialization,
 * win/lose conditions, and saving/loading the game.
 */
public class GameStateService {

    private static final Logger LOGGER = LogManager.getLogger(GameStateService.class);

    /**
     * Private constructor to prevent instantiation of this utility class.
     * All methods in this class are static and should be accessed directly.
     */
    private GameStateService() {
    }

    private static final String SAVE_FILE_NAME = "savegame.json";
    private static final String SAVE_DIRECTORY = "data";

    /**
     * Initializes a new game with the given party and sets the quest from the map.
     *
     * @param party The party to initialize the game with.
     * @param map   The map for the game.
     * @return the initialized game state
     */
    public static GameState initializeGame(Party party, Map map) {
        if (party == null || map == null) {
            throw new IllegalArgumentException("Party and map cannot be null");
        }
        GameState gameState = new GameState();
        gameState.setParty(party);
        gameState.setCurrentMap(map);
        if (map.getQuest() != null) {
            gameState.setMissionObjective(map.getQuest());
        }
        // Initialize all players at position (0,0) - starting room
        for (Player player : party.getPlayers()) {
            if (player.getHealth() <= 0) {
                player.setHealth(100);
            }
            // Set all players to start at position (0,0)
            player.setPosition(new Point(0, 0));
        }

        // Clean the starting room (0,0) from hazards and hostile entities, but keep
        // friendly NPCs (e.g., Merchant)
        if (map.getWorldGrid() != null && map.getWorldGrid().length > 0 && map.getWorldGrid()[0].length > 0) {
            Room startingRoom = map.getWorldGrid()[0][0];
            if (startingRoom != null) {
                if (startingRoom.getEntities() != null && !startingRoom.getEntities().isEmpty()) {
                    // Remove monsters only; keep merchants and other non-hostile NPCs
                    startingRoom.setEntities(
                        startingRoom.getEntities().stream()
                        .filter(e -> !(e instanceof Monster))
                        .toList());
                }
                startingRoom.getChests().clear();
                startingRoom.setTrap(null);
                startingRoom.setCleared(true);
                LOGGER.info("Starting room [0,0] sanitized (monsters/traps removed, NPCs preserved).");
            }
        }

        gameState.setGameStatus(GameStatus.PLAYING);
        gameState.setGameRunning(true);

        LOGGER.info("New game initialized with {} players", party.getPlayers().size());
        return gameState;
    }

    /**
     * Gets the party from the GameState.
     *
     * @param state The GameState object.
     * @return The Party object, or null if not set.
     */
    public static Party getParty(GameState state) {
        if (state == null) {
            return null;
        }
        return state.getParty();
    }

    /**
     * Gets the current map from the GameState.
     *
     * @param state The GameState object.
     * @return The current Map, or null if not set.
     */
    public static Map getCurrentMap(GameState state) {
        if (state == null) {
            return null;
        }
        return state.getCurrentMap();
    }

    /**
     * Checks if the party has won the game: the main quest is completed (global
     * quest).
     *
     * @param state The GameState object.
     * @return true if the win condition is met, false otherwise.
     */
    public static boolean checkWinCondition(GameState state) {
        if (state == null || state.getMissionObjective() == null) {
            return false;
        }
        Quest quest = state.getMissionObjective();
        return quest.isCompleted();
    }

    /**
     * Checks if the party has lost the game (all players are dead).
     *
     * @param state The GameState object.
     * @return true if all players are dead, false otherwise.
     */
    public static boolean checkLoseCondition(GameState state) {
        if (state == null || state.getParty() == null) {
            return true;
        }
        for (Player player : state.getParty().getPlayers()) {
            if (player.getHealth() > 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Saves the game state to a JSON file using Jackson.
     *
     * @param state The GameState object to save.
     * @return true if the save was successful, false otherwise.
     */
    public static boolean saveGameState(GameState state) {
        if (state == null) {
            System.err.println("Cannot save null game state");
            return false;
        }

        try {
            Path savePath = Paths.get(SAVE_DIRECTORY);

            if (!Files.exists(savePath)) {
                Files.createDirectories(savePath);
            }

            Path filePath = savePath.resolve(SAVE_FILE_NAME);
            // Delegate to FileServiceImpl for actual serialization
            FileServiceImpl.getInstance().save(state, filePath);

            System.out.println("Game saved successfully to " + filePath);
            return true;

        } catch (RuntimeException | IOException e) {
            System.err.println("Error saving game: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Loads the game state from a JSON file using Jackson.
     *
     * @return The loaded GameState object, or null if loading failed.
     */
    public static GameState loadGameState() {
        try {
            Path filePath = Paths.get(SAVE_DIRECTORY, SAVE_FILE_NAME);
            File saveFile = filePath.toFile();

            if (!saveFile.exists()) {
                System.err.println("Save file not found: " + filePath);
                return null;
            }

            // Create a new GameState object to load into
            GameState loadedGameState = new GameState();

            FileServiceImpl.getInstance().load(loadedGameState, filePath);

            System.out.println("Game loaded successfully from " + filePath);
            return loadedGameState;

        } catch (InvalidPathException e) {
            LOGGER.error("Invalid save path for game state: {}\\{}", SAVE_DIRECTORY, SAVE_FILE_NAME, e);
            return null;
        } catch (SecurityException e) {
            LOGGER.error("Insufficient permissions to read the save file in '{}': {}", SAVE_DIRECTORY, e.getMessage(),
                         e);
            return null;
        } catch (RuntimeException e) {
            LOGGER.error("Error loading game state: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Saves the game with a specific name.
     *
     * @param state    The GameState object to save.
     * @param saveName The name of the save file (without extension).
     * @return true if the save was successful, false otherwise.
     */
    public static boolean saveGameStateWithName(GameState state, String saveName) {
        return saveGameStateWithName(state, saveName, Paths.get(SAVE_DIRECTORY));
    }

    /**
     * Saves the game with a specific name to the supplied directory.
     *
     * @param state         the game state to save
     * @param saveName      the file name without extension
     * @param saveDirectory the directory in which to save the game
     * @return true if the save was successful, false otherwise
     */
    public static boolean saveGameStateWithName(GameState state, String saveName, Path saveDirectory) {
        if (state == null) {
            System.err.println("Invalid game state or save name");
            return false;
        }

        try {
            Path filePath = resolveSaveFilePath(saveDirectory, saveName);
            Files.createDirectories(filePath.getParent());
            // Delegate to FileServiceImpl for actual serialization
            FileServiceImpl.getInstance().save(state, filePath);

            System.out.println("Game saved successfully to " + filePath);
            return true;

        } catch (InvalidPathException e) {
            LOGGER.error("Invalid save name or directory for game state: {}", saveName, e);
            return false;
        } catch (SecurityException e) {
            LOGGER.error("Insufficient permissions to write the save file in '{}': {}", saveDirectory, e.getMessage(),
                         e);
            return false;
        } catch (RuntimeException | IOException e) {
            LOGGER.error("Error saving game state '{}': {}", saveName, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Loads the game with a specific name.
     *
     * @param saveName The name of the save file to load (without extension).
     * @return The loaded GameState object, or null if loading failed.
     */
    public static GameState loadGameStateWithName(String saveName) {
        return loadGameStateWithName(saveName, Paths.get(SAVE_DIRECTORY));
    }

    /**
     * Loads a named game state from the supplied directory.
     *
     * @param saveName      the file name without extension
     * @param saveDirectory the directory containing the save
     * @return the loaded state, or null if loading failed
     */
    public static GameState loadGameStateWithName(String saveName, Path saveDirectory) {

        try {
            Path filePath = resolveSaveFilePath(saveDirectory, saveName);
            File saveFile = filePath.toFile();

            if (!saveFile.exists()) {
                System.err.println("Save file not found: " + filePath);
                return null;
            }

            GameState state = new GameState();
            FileServiceImpl.getInstance().load(state, filePath);

            System.out.println("Game loaded successfully from " + filePath);
            return state;

        } catch (InvalidPathException e) {
            LOGGER.error("Invalid save name or directory for game state: {}", saveName, e);
            return null;
        } catch (SecurityException e) {
            LOGGER.error("Insufficient permissions to read the save file in '{}': {}", saveDirectory, e.getMessage(),
                         e);
            return null;
        } catch (RuntimeException e) {
            LOGGER.error("Error loading game state '{}': {}", saveName, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Lists all available save files.
     *
     * @return Array of save file names (without extension).
     */
    public static String[] listSaveFiles() {
        return listSaveFiles(Paths.get(SAVE_DIRECTORY));
    }

    /**
     * Lists named save files in a supplied directory.
     *
     * @param saveDirectory the directory containing saves
     * @return save file names without extensions
     */
    public static String[] listSaveFiles(Path saveDirectory) {
        if (saveDirectory == null) {
            return new String[0];
        }

        try {
            if (!Files.isDirectory(saveDirectory)) {
                return new String[0];
            }

            try (Stream<Path> files = Files.list(saveDirectory)) {
                return files
                       .filter(Files::isRegularFile)
                       .map(path -> path.getFileName().toString())
                       .filter(fileName -> fileName.endsWith(".json"))
                       .map(fileName -> fileName.substring(0, fileName.length() - 5))
                       .sorted()
                       .toArray(String[]::new);
            }
        } catch (IOException | SecurityException e) {
            LOGGER.error("Error listing save files in '{}': {}", saveDirectory, e.getMessage(), e);
            return new String[0];
        }
    }

    /**
     * Deletes a named save from the default save directory.
     *
     * @param saveName the file name without extension
     * @return true if a save was deleted, false otherwise
     */
    public static boolean deleteSave(String saveName) {
        return deleteSave(saveName, Paths.get(SAVE_DIRECTORY));
    }

    /**
     * Deletes a named save from the supplied directory.
     *
     * @param saveName the file name without extension
     * @param saveDirectory the directory containing the save
     * @return true if a save was deleted, false otherwise
     */
    public static boolean deleteSave(String saveName, Path saveDirectory) {
        try {
            return Files.deleteIfExists(resolveSaveFilePath(saveDirectory, saveName));
        } catch (IOException | SecurityException | InvalidPathException e) {
            LOGGER.error("Unable to delete save '{}': {}", saveName, e.getMessage(), e);
            return false;
        }
    }

    static Path resolveSaveFilePath(Path saveDirectory, String saveName) {
        if (saveDirectory == null || saveName == null
                || !saveName.matches("[\\p{L}\\p{N}][\\p{L}\\p{N} ._-]{0,63}")) {
            throw new InvalidPathException(String.valueOf(saveName),
                    "Save names must be 1-64 letters or numbers, spaces, dots, underscores or hyphens");
        }

        Path normalizedDirectory = saveDirectory.toAbsolutePath().normalize();
        Path saveFile = normalizedDirectory.resolve(saveName + ".json").normalize();
        if (!normalizedDirectory.equals(saveFile.getParent())) {
            throw new InvalidPathException(saveName, "Save file must remain inside the save directory");
        }
        return saveFile;
    }

    /**
     * Updates the game state after a turn or action.
     * Checks win/lose conditions and updates the game state accordingly.
     *
     * @param state The GameState to update.
     * @return true if the game continues, false if it has ended (victory or
     *         defeat).
     */
    public static boolean updateGameState(GameState state) {
        if (state == null) {
            return false;
        }

        // Check victory conditions
        if (checkWinCondition(state)) {
            state.setGameStatus(GameStatus.VICTORY);
            state.setGameRunning(false);
            System.out.println("VICTORY! Main objective completed.");
            return false;
        }

        // Check defeat conditions
        if (checkLoseCondition(state)) {
            state.setGameStatus(GameStatus.GAME_OVER);
            state.setGameRunning(false);
            System.out.println("DEFEAT! All players have died.");
            return false;
        }

        // Game continues
        return true;
    }

    /**
     * Checks if a game has been saved and can be loaded.
     *
     * @return true if a save file exists, false otherwise.
     */
    public static boolean hasSavedGame() {
        Path filePath = Paths.get(SAVE_DIRECTORY, SAVE_FILE_NAME);
        return Files.exists(filePath);
    }

    /**
     * Checks if a game with a specific name has been saved and can be loaded.
     *
     * @param saveName The name of the save file to check.
     * @return true if a save file with that name exists, false otherwise.
     */
    public static boolean hasSavedGame(String saveName) {
        try {
            return Files.exists(resolveSaveFilePath(Paths.get(SAVE_DIRECTORY), saveName));
        } catch (InvalidPathException e) {
            return false;
        }
    }

    /**
     * Restores the game state after loading.
     * Reinitializes game elements that are not serialized or need special
     * initialization.
     *
     * @param state The GameState to restore.
     * @return true if restoration was successful, false otherwise.
     */
    public static boolean restoreGameState(GameState state) {
        if (state == null) {
            return false;
        }

        try {
            state.setGameRunning(true);

            // Update other game state elements that may need restoration
            // This method can be extended based on specific game requirements

            System.out.println("Game state restored successfully");
            return true;
        } catch (Exception e) {
            System.err.println("Error restoring game state: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}