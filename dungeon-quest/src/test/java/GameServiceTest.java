import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import datamodel.enums.GameStatus;
import service.impl.GameService;

public class GameServiceTest {
    @BeforeEach
    @AfterEach
    void resetGame() {
        GameService.endGame();
    }

    /**
     * Checks that the game starts correctly and sets the status to PLAYING.
     */
    @Test
    void testStartGame() {
        GameService.startGame();
        assertEquals(GameStatus.PLAYING, GameService.getCurrentStatus());
        assertNotNull(GameService.getCurrentMap());
    }

    /**
     * Checks that the game ends correctly and sets the status to MENU.
     */
    @Test
    void testEndGame() {
        GameService.startGame();
        GameService.endGame();
        assertEquals(GameStatus.MENU, GameService.getCurrentStatus());
        assertNull(GameService.getCurrentMap());
    }

    /**
     * Checks that the map loads successfully and is not null.
     */
    @Test
    void testLoadMap() {
        GameService.initializeRandomizer();
        assertTrue(GameService.loadMap());
        assertNotNull(GameService.getCurrentMap());
        assertEquals(5, GameService.getCurrentMap().getXSize());
        assertEquals(5, GameService.getCurrentMap().getYSize());
    }
}