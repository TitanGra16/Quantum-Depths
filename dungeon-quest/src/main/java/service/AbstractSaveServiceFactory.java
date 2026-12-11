package service;

import datamodel.GameState;
import lombok.NonNull;

/**
 * Abstract factory class for save services.
 * This class defines the contract for loading and saving game states.
 * It should be extended by specific implementations for different save methods
 */
public abstract class AbstractSaveServiceFactory {
    /**
     * Protected no-arg constructor for subclasses.
     * Exists to document the default constructor and avoid doclint warnings.
     */
    protected AbstractSaveServiceFactory() {
    }

    /**
     * Loads a game state from a default source path.
     * 
     * @param gameState The game state to load.
     */
    public abstract void load(@NonNull GameState gameState);

    /**
     * Saves the current game state to a default destination path.
     * 
     * @param gameState The game state to save.
     */
    public abstract void save(@NonNull GameState gameState);
}
