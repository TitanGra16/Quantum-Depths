import static org.junit.jupiter.api.Assertions.*;

import datamodel.enums.GameStatus;
import service.impl.GameService;

public class GameServiceTest {
    /**
     * Checks that the game starts correctly and sets the status to PLAYING.
     */
    // @Test
    void testStartGame() {
        GameService.startGame();
        assertEquals(GameStatus.PLAYING, GameService.getCurrentStatus());
        assertNotNull(GameService.getCurrentMap());
    }

    /**
     * Checks that the game ends correctly and sets the status to MENU.
     */
    // @Test
    void testEndGame() {
        GameService.startGame();
        GameService.endGame();
        assertEquals(GameStatus.MENU, GameService.getCurrentStatus());
        assertNull(GameService.getCurrentMap());
    }

    /**
     * Checks that the map loads successfully and is not null.
     */
    // @Test
    void testLoadMap() {
        boolean loaded = GameService.loadMap();
        assertTrue(loaded);
        assertNotNull(GameService.getCurrentMap());
    }
}