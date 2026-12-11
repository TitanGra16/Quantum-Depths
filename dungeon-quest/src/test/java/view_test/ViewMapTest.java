package view_test;

import java.awt.Point;

import org.junit.jupiter.api.Test;

import datamodel.Inventory;
import datamodel.Map;
import datamodel.Player;
import datamodel.PlayerClass;
import datamodel.Room;
import datamodel.enums.EntityStatusEffect;
import view.game.GameView;

public class ViewMapTest {

    /**
     * Tests the map printing functionality with a player in a specific position.
     */
    @Test
    public void testPrintMap() {
        // Crea un giocatore nella posizione (2,3)
        Player player = new Player(
            "TestPlayer", 100, "Human", new Point(0, 0),
            10, // initiative
            new Inventory(),
            EntityStatusEffect.NORMAL,
            0, // statusEffectDuration
            10, // strength
            5,  // defense
            20, // mana
            0,  // experience
            new PlayerClass()
        );

        int xSize = 5;
        int ySize = 5;

        Map map = new Map(xSize, ySize);
        Room[][] grid = new Room[xSize][ySize];
        // Riempi la mappa con stanze (tranne alcune per simulare muri)
        for (int x = 0; x < xSize; x++) {
            for (int y = 0; y < ySize; y++) {
                if (!(x == 1 && y == 1) && !(x == 3 && y == 2)) { // esempio: due muri
                    grid[x][y] = new Room();
                }
            }
        }
        map.setWorldGrid(grid);

        System.out.println("--- MAPPA DI TEST CON POSIZIONE GIOCATORE ---");
        GameView.printMap(map, player);
    }
}
