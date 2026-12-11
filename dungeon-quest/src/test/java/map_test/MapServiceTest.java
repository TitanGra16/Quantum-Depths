package map_test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import datamodel.Map;
import datamodel.Room;
import service.impl.MapService;

import static org.junit.jupiter.api.Assertions.*;

public class MapServiceTest {
    private Map testMap;
    private Room[][] grid;
    private MapService mapService;

    @BeforeEach
    void setUp() throws Exception {
        // Crea una mappa 3x3 con stanze vuote
        int size = 6;
        grid = new Room[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                grid[i][j] = new Room();
            }
        }
        testMap = new Map(size, size);
        testMap.setWorldGrid(grid);
        // Usa la reflection per istanziare MapService (costruttore privato)
        java.lang.reflect.Constructor<MapService> ctor = MapService.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        mapService = ctor.newInstance();
    }

    /**
     * Tests that traps are assigned to rooms correctly and spawn room remains safe.
     */
    @Test
    void testAssignTraps() {
        assertDoesNotThrow(() -> mapService.assignTraps(testMap));
        boolean foundTrap = false;
        System.out.println("--- Trap assignment ---");
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                Room room = grid[i][j];
                if (room.getTrap() != null) {
                    foundTrap = true;
                    System.out.println("Trap in room [" + i + "," + j + "]: " + room.getTrap().getName());
                }
            }
        }
        if (!foundTrap) System.out.println("No traps assigned");
        // Controllo che la stanza di spawn sia sempre sicura
        assertNull(grid[0][0].getTrap(), "Spawn room [0,0] must not have a trap");
        System.out.println("Spawn room [0,0] trap: " + grid[0][0].getTrap());
        assertTrue(foundTrap, "At least one room should have a trap");
    }

    /**
     * Tests that chests are assigned to rooms correctly and spawn room remains safe.
     */
    @Test
    void testAssignChests() {
        assertDoesNotThrow(() -> mapService.assignChests(testMap));
        boolean foundChest = false;
        System.out.println("--- Chest assignment ---");
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                Room room = grid[i][j];
                if (room.getChests() != null && !room.getChests().isEmpty()) {
                    foundChest = true;
                    System.out.println("Chests in room [" + i + "," + j + "]: " + room.getChests().size());
                    for (int k = 0; k < room.getChests().size(); k++) {
                        var chest = room.getChests().get(k);
                        boolean hasItems = chest.getContent().getItems() != null && !chest.getContent().getItems().isEmpty();
                        boolean hasCoins = chest.getContent().getCoins() > 0;
                        System.out.print("  Chest " + k + ": items=" + hasItems + ", coins=" + chest.getContent().getCoins());
                        if (hasItems) {
                            System.out.print(", item names=[");
                            var items = chest.getContent().getItems();
                            for (int idx = 0; idx < items.size(); idx++) {
                                System.out.print(items.get(idx).getName());
                                if (idx < items.size() - 1) System.out.print(", ");
                            }
                            System.out.print("]");
                        }
                        System.out.println();
                        assertTrue(hasItems || hasCoins, "La chest deve avere almeno un oggetto o delle monete");
                    }
                }
            }
        }
        if (!foundChest) System.out.println("No chests assigned");
        // Controllo che la stanza di spawn sia sempre sicura
        assertTrue(grid[0][0].getChests() == null || grid[0][0].getChests().isEmpty(), "Spawn room [0,0] must not have chests");
        System.out.println("Spawn room [0,0] chests: " + grid[0][0].getChests());
        assertTrue(foundChest, "At least one room should have a chest");
    }

    /**
     * Tests that secret doors are assigned to the map without exceptions.
     */
    @Test
    void testAssignSecretDoors() {
        assertDoesNotThrow(() -> mapService.assignSecretDoors(testMap));
        System.out.println("--- Secret doors assignment: (see logs for details) ---");
        // Non possiamo sapere esattamente dove, ma il metodo non deve lanciare eccezioni
    }

    /**
     * Tests that monsters are spawned in rooms correctly and spawn room remains safe.
     */
    @Test
    void testSpawnMonsters() {
        assertDoesNotThrow(() -> mapService.spawnMonsters(testMap));
        boolean foundMonster = false;
        System.out.println("--- Monster assignment ---");
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                Room room = grid[i][j];
                int monsterCount = 0;
                if (room.getEntities() != null) {
                    monsterCount = (int) room.getEntities().stream()
                                   .filter(e -> e instanceof datamodel.Monster)
                                   .count();
                }
                if (monsterCount > 0) {
                    foundMonster = true;
                    System.out.println("Monsters in room [" + i + "," + j + "]: " + monsterCount);
                }
            }
        }
        // Controllo che la stanza di spawn sia sempre sicura
        long spawnMonsters = grid[0][0].getEntities().stream()
                             .filter(e -> e instanceof datamodel.Monster).count();
        assertEquals(0, spawnMonsters, "Spawn room [0,0] must not have monsters");
        System.out.println("Spawn room [0,0] monsters: " + spawnMonsters);
        assertTrue(foundMonster, "At least one room should have a monster");
    }
}