package service.impl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.fasterxml.jackson.databind.ObjectMapper;

import datamodel.Chest;
import datamodel.ConsumableItem;
import datamodel.GameState;
import datamodel.Item;
import datamodel.Room;
import datamodel.Player;
import datamodel.Spell;
import lombok.NonNull;
import service.AbstractSaveServiceFactory;
import service.ItemService;
import service.utils.PlayerProgressionUtility;
import service.utils.PlayerSpellUtility;

/**
 * Service for managing file operations related to game state. This service
 * handles loading and saving game states to JSON files. It uses Jackson for
 * JSON serialization and deserialization.
 */
public class FileServiceImpl extends AbstractSaveServiceFactory {

    private static final String DEFAULT_SAVE_PATH = "data/gameState.json";
    private final ObjectMapper mapper;
    private static FileServiceImpl instance;

    private FileServiceImpl() {
        this.mapper = new ObjectMapper();
    }

    /**
     * Returns the singleton instance of FileServiceImpl.
     * 
     * @return the shared FileServiceImpl instance
     */
    public static FileServiceImpl getInstance() {
        if (instance == null) {
            instance = new FileServiceImpl();
        }
        return instance;
    }

    /**
     * Loads a game state from the default file path. Reconstructs functional
     * interfaces that cannot be serialized by Jackson.
     *
     * @param gameState The game state object to populate with loaded data.
     * @throws RuntimeException if the file cannot be found or read.
     */
    @Override
    public void load(@NonNull GameState gameState) {
        // Create the default path
        Path path = Paths.get(DEFAULT_SAVE_PATH);
        File file = new File(path.toString());

        // Check if the file exists
        if (!file.exists()) {
            throw new RuntimeException("Save file not found: " + file.getAbsolutePath());
        }

        try {
            GameState loadedState = mapper.readValue(file, GameState.class);

            // Copy the loaded state into the provided gameState object
            gameState.setParty(loadedState.getParty());
            gameState.setCurrentMap(loadedState.getCurrentMap());
            gameState.setGameStatus(loadedState.getGameStatus());
            gameState.setGameRunning(loadedState.isGameRunning());
            gameState.setMissionObjective(loadedState.getMissionObjective());

        } catch (IOException e) {
            throw new RuntimeException("Failed to load game state from file: " + file.getAbsolutePath(), e);
        }

        restoreFunctionalInterfaces(gameState);
    }

    /**
     * Loads a game state from a specified path. This method allows for loading
     * from a custom path instead of the default one.
     *
     * @param gameState The game state object to populate with loaded data.
     * @param loadPath  The path from which to load the game state.
     * @throws RuntimeException if the file cannot be found or read.
     */
    public void load(@NonNull GameState gameState, @NonNull Path loadPath) {

        File file = new File(loadPath.toString());

        // Check if the file exists
        if (!file.exists()) {
            throw new RuntimeException("Save file not found: " + file.getAbsolutePath());
        }

        try {
            GameState loadedState = mapper.readValue(file, GameState.class);

            // Copy the loaded state into the provided gameState object
            gameState.setParty(loadedState.getParty());
            gameState.setCurrentMap(loadedState.getCurrentMap());
            gameState.setGameStatus(loadedState.getGameStatus());
            gameState.setGameRunning(loadedState.isGameRunning());
            gameState.setMissionObjective(loadedState.getMissionObjective());

        } catch (IOException e) {
            throw new RuntimeException("Failed to load game state from file: " + file.getAbsolutePath(), e);
        }

        restoreFunctionalInterfaces(gameState);
    }

    /**
     * Restores functional interfaces that cannot be serialized by Jackson. This
     * includes player abilities, consumable item effects, and spell effects.
     *
     * @param gameState The game state to process.
     */
    private void restoreFunctionalInterfaces(@NonNull GameState gameState) {
        restorePlayerAbilities(gameState);
        restoreConsumableItemEffects(gameState);
        restoreSpellEffects(gameState);
    }

    /**
     * Restores player abilities for all players in the party.
     */
    private void restorePlayerAbilities(@NonNull GameState gameState) {
        if (gameState.getParty() == null || gameState.getParty().getPlayers() == null) {
            return;
        }
        for (Player player : gameState.getParty().getPlayers()) {
            if (player == null)
                continue;
            if (player.getPlayerClass() == null)
                continue;
            loadPlayerAbilities(player);
        }
    }

    /**
     * Restores consumable item effects for all items in chests across the map.
     */
    private void restoreConsumableItemEffects(@NonNull GameState gameState) {
        if (gameState.getCurrentMap() != null
                && gameState.getCurrentMap().getXSize() != null
                && gameState.getCurrentMap().getYSize() != null
                && gameState.getCurrentMap().getWorldGrid() != null) {

            Room[][] grid = gameState.getCurrentMap().getWorldGrid();
            int xSize = gameState.getCurrentMap().getXSize();
            int ySize = gameState.getCurrentMap().getYSize();

            for (int x = 0; x < xSize; x++) {
                for (int y = 0; y < ySize; y++) {
                    Room room = (x < grid.length && grid[x] != null && y < grid[x].length) ? grid[x][y] : null;
                    if (room == null || room.getChests() == null)
                        continue;

                    for (Chest chest : room.getChests()) {
                        if (chest == null || chest.getContent() == null || chest.getContent().getItems() == null)
                            continue;
                        for (Item item : chest.getContent().getItems()) {
                            if (item instanceof ConsumableItem consumableItem) {
                                ItemService.loadConsumableEffectFor(consumableItem);
                            }
                        }
                    }
                }
            }
        }

        // Also restore consumable effects for items in the player's inventory
        if (gameState.getParty() != null && gameState.getParty().getPlayers() != null) {
            for (Player player : gameState.getParty().getPlayers()) {
                if (player == null || player.getInventory() == null || player.getInventory().getItems() == null)
                    continue;
                for (Item item : player.getInventory().getItems()) {
                    if (item instanceof ConsumableItem consumableItem) {
                        ItemService.loadConsumableEffectFor(consumableItem);
                    }
                }
            }
        }
    }

    /**
     * Restores spell effects for all known spells of each player.
     */
    private void restoreSpellEffects(@NonNull GameState gameState) {
        if (gameState.getParty() == null || gameState.getParty().getPlayers() == null) {
            return;
        }
        for (Player player : gameState.getParty().getPlayers()) {
            if (player == null || player.getKnownSpells() == null)
                continue;
            for (Spell spell : player.getKnownSpells()) {
                if (spell != null) {
                    PlayerSpellUtility.loadSpellEffectFor(spell);
                }
            }
        }
    }

    /**
     * Saves the current game state to the default destination path. Creates the
     * file and directories if they don't exist.
     *
     * @param gameState The game state to save.
     * @throws RuntimeException if the file cannot be created or written to.
     */
    @Override
    public void save(@NonNull GameState gameState) {
        // Create the default path
        Path path = Paths.get(DEFAULT_SAVE_PATH);
        File file = new File(path.toString());

        // Create parent directories if they don't exist
        try {
            file.getParentFile().mkdirs();

            // Create the file if it doesn't exist
            if (!file.exists()) {
                file.createNewFile();
            }

            mapper.writerWithDefaultPrettyPrinter().writeValue(file, gameState);

        } catch (IOException ex) {
            throw new RuntimeException("Failed to save game state to file: " + file.getAbsolutePath(), ex);
        }
    }

    /**
     * Saves the current game state to a specified path. This method allows for
     * saving to a custom path instead of the default one.
     *
     * @param gameState The game state to save.
     * @param savePath  The path where the game state should be saved.
     * @throws RuntimeException if the file cannot be created or written to.
     */
    public void save(@NonNull GameState gameState, @NonNull Path savePath) {
        // Create the default path
        File file = new File(savePath.toString());

        // Create parent directories if they don't exist
        try {
            file.getParentFile().mkdirs();

            // Create the file if it doesn't exist
            if (!file.exists()) {
                file.createNewFile();
            }

            mapper.writerWithDefaultPrettyPrinter().writeValue(file, gameState);

        } catch (IOException ex) {
            throw new RuntimeException("Failed to save game state to file: " + file.getAbsolutePath(), ex);
        }
    }

    /**
     * Loads and sets player abilities based on their current progression level.
     *
     * @param player The player to load abilities for.
     */
    private void loadPlayerAbilities(@NonNull Player player) {
        // Guard against players without an assigned class (e.g., minimal saves/tests)
        if (player.getPlayerClass() == null) {
            return;
        }

        if (PlayerProgressionUtility.canUseSpecialAbility(player)) {
            PlayerProgressionUtility.unlockSpecialAbility(player);
        }

        if (PlayerProgressionUtility.canUseUltimateAbility(player)) {
            PlayerProgressionUtility.unlockUltimateAbility(player);
        }
    }
}
