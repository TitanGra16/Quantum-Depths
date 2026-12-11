package map_test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import datamodel.Monster;
import datamodel.Map;
import datamodel.Room;
import datamodel.SecretEntrance;
import datamodel.enums.Direction;
import service.impl.MapService;

import static org.junit.jupiter.api.Assertions.*;

public class MapServiceTest {
    private Map testMap;
    private Room[][] grid;
    private MapService mapService;

    @BeforeEach
    void setUp() {
        // Create a 6x6 map with empty rooms.
        int size = 6;
        grid = new Room[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                grid[i][j] = new Room();
            }
        }
        testMap = new Map(size, size);
        testMap.setWorldGrid(grid);
        mapService = new MapService(new Random(42));
    }

    /**
     * Tests that traps are assigned to rooms correctly and spawn room remains safe.
     */
    @Test
    void testAssignTraps() {
        mapService.assignTraps(testMap);
        boolean foundTrap = false;
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                Room room = grid[i][j];
                if (room.getTrap() != null) {
                    foundTrap = true;
                }
            }
        }
        assertNull(grid[0][0].getTrap(), "Spawn room [0,0] must not have a trap");
        assertTrue(foundTrap, "At least one room should have a trap");
    }

    /**
     * Tests that chests are assigned to rooms correctly and spawn room remains safe.
     */
    @Test
    void testAssignChests() {
        mapService.assignChests(testMap);
        boolean foundChest = false;
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                Room room = grid[i][j];
                if (room.getChests() != null && !room.getChests().isEmpty()) {
                    foundChest = true;
                    for (var chest : room.getChests()) {
                        boolean hasItems = chest.getContent() != null
                                && chest.getContent().getItems() != null
                                && !chest.getContent().getItems().isEmpty();
                        boolean hasCoins = chest.getContent() != null && chest.getContent().getCoins() > 0;
                        assertTrue(hasItems || hasCoins, "Every chest should contain an item or coins");
                    }
                }
            }
        }
        assertTrue(grid[0][0].getChests() == null || grid[0][0].getChests().isEmpty(),
                "Spawn room [0,0] must not have chests");
        assertTrue(foundChest, "At least one room should have a chest");
    }

    /**
     * Tests that secret doors are assigned to the map without exceptions.
     */
    @Test
    void testAssignSecretDoors() {
        mapService.assignSecretDoors(testMap);
        int secretDoors = 0;

        for (int x = 0; x < grid.length; x++) {
            for (int y = 0; y < grid[x].length; y++) {
                for (var door : grid[x][y].getDoors().entrySet()) {
                    if (door.getValue() instanceof SecretEntrance) {
                        secretDoors++;
                        int nextX = x;
                        int nextY = y;
                        Direction opposite;
                        switch (door.getKey()) {
                            case NORTH -> {
                                nextY--;
                                opposite = Direction.SOUTH;
                            }
                            case SOUTH -> {
                                nextY++;
                                opposite = Direction.NORTH;
                            }
                            case EAST -> {
                                nextX++;
                                opposite = Direction.WEST;
                            }
                            case WEST -> {
                                nextX--;
                                opposite = Direction.EAST;
                            }
                            default -> throw new AssertionError("Unexpected door direction: " + door.getKey());
                        }
                        assertTrue(nextX >= 0 && nextX < grid.length && nextY >= 0 && nextY < grid[nextX].length);
                        assertTrue(grid[nextX][nextY].getDoors().get(opposite) instanceof SecretEntrance,
                                "A secret entrance must have a matching entrance in the adjacent room");
                    }
                }
            }
        }

        assertTrue(secretDoors >= 2, "At least one bidirectional secret passage should be assigned");
        assertEquals(0, secretDoors % 2, "Secret entrances should be assigned in pairs");
    }

    /**
     * Tests that monsters are spawned in rooms correctly and spawn room remains safe.
     */
    @Test
    void testSpawnMonsters() {
        mapService.spawnMonsters(testMap);
        boolean foundMonster = false;
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                Room room = grid[i][j];
                int monsterCount = 0;
                if (room.getEntities() != null) {
                    monsterCount = (int) room.getEntities().stream()
                                   .filter(Monster.class::isInstance)
                                   .count();
                }
                if (monsterCount > 0) {
                    foundMonster = true;
                }
            }
        }
        long spawnMonsters = grid[0][0].getEntities().stream()
                             .filter(Monster.class::isInstance).count();
        assertEquals(0, spawnMonsters, "Spawn room [0,0] must not have monsters");
        assertTrue(foundMonster, "At least one room should have a monster");
    }
}