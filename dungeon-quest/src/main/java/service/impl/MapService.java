package service.impl;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.Chest;
import datamodel.Entity;
import datamodel.Entrance;
import datamodel.Inventory;
import datamodel.Map;
import datamodel.Monster;
import datamodel.Room;
import datamodel.Item;
import datamodel.SecretEntrance;
import datamodel.Trap;
import datamodel.enums.Direction;
import datamodel.enums.DiscoverDifficulty;
import datamodel.enums.EntityStatusEffect;
import datamodel.enums.OpenCondition;
import datamodel.enums.Rarity;
import lombok.NonNull;

/**
 * Service for managing map operations.
 *
 * @author [Giuseppe Maglione]
 */
public class MapService {

    /**
     * Logger for the MapService class.
     */
    private static final Logger LOGGER = LogManager.getLogger(MapService.class);

    /**
     * Random instance for generating random content.
     */
    private final Random random;

    public MapService() {
        this(new Random());
    }

    public MapService(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * Connects two rooms together in a specific direction. Creates
     * bidirectional entrances between the rooms.
     *
     * @param room1     the first room to connect
     * @param room2     the second room to connect
     * @param direction the direction from room1 to room2
     */
    public void connectRooms(@NonNull Room room1, @NonNull Room room2, @NonNull Direction direction) {
        // Create entrance from room1 to room2
        Entrance entrance1to2 = new Entrance(
                "Door to " + getDirectionName(direction),
                true,
                direction,
                OpenCondition.MANUAL);

        // Create entrance from room2 to room1 (opposite direction)
        Direction oppositeDirection = getOppositeDirection(direction);
        Entrance entrance2to1 = new Entrance(
                "Door to " + getDirectionName(oppositeDirection),
                true,
                oppositeDirection,
                OpenCondition.MANUAL);

        // Add entrances to respective rooms
        room1.getDoors().put(direction, entrance1to2);
        room2.getDoors().put(oppositeDirection, entrance2to1);

        LOGGER.info("Connected rooms with doors: {} direction from room1, {} direction from room2",
                direction, oppositeDirection);
    }

    /**
     * Assigns traps to various rooms in the map. Randomly places traps
     * throughout the dungeon.
     *
     * @param map the map to populate with traps
     */
    public void assignTraps(@NonNull Map map) {
        Room[][] grid = map.getWorldGrid();
        int trapsAssigned = 0;
        int totalRooms = map.getXSize() * map.getYSize();
        int trapCount = Math.max(1, totalRooms / 5);
        for (int i = 0; i < map.getXSize(); i++) {
            for (int j = 0; j < map.getYSize(); j++) {
                if (i == 0 && j == 0)
                    continue; // Mai trappole nello spawn
                Room room = grid[i][j];
                if (room != null && trapsAssigned < trapCount && random.nextDouble() < 0.3) {
                    Trap trap = createRandomTrap();
                    room.setTrap(trap);
                    trapsAssigned++;
                    LOGGER.debug("Assigned trap '{}' to room at position [{}, {}]", trap.getName(), i, j);
                }
            }
        }
        LOGGER.info("Assigned {} traps to the map", trapsAssigned);
    }

    /**
     * Assigns chests to various rooms in the map. Randomly places treasure
     * chests throughout the dungeon.
     *
     * @param map the map to populate with chests
     */
    public void assignChests(@NonNull Map map) {
        Room[][] grid = map.getWorldGrid();
        int chestsAssigned = 0;
        int totalRooms = map.getXSize() * map.getYSize();
        int chestCount = Math.max(1, totalRooms / 4);
        for (int i = 0; i < map.getXSize(); i++) {
            for (int j = 0; j < map.getYSize(); j++) {
                if (i == 0 && j == 0)
                    continue; // Mai forzieri nello spawn
                Room room = grid[i][j];
                if (room != null && chestsAssigned < chestCount && random.nextDouble() < 0.35) {
                    int chestsInRoom = random.nextInt(3) + 1;
                    List<Chest> roomChests = new ArrayList<>();
                    for (int c = 0; c < chestsInRoom; c++) {
                        Chest chest = createRandomChest();
                        roomChests.add(chest);
                    }
                    room.setChests(roomChests);
                    chestsAssigned += chestsInRoom;
                    LOGGER.debug("Assigned {} chests to room at position [{}, {}]", chestsInRoom, i, j);
                }
            }
        }
        LOGGER.info("Assigned {} total chests to the map", chestsAssigned);
    }

    /**
     * Assigns secret doors to various rooms in the map. Creates hidden passages
     * between rooms.
     *
     * @param map the map to populate with secret doors
     */
    public void assignSecretDoors(@NonNull Map map) {
        Room[][] grid = map.getWorldGrid();
        int secretDoorsAssigned = 0;

        // Determine number of secret doors based on map size
        int totalRooms = map.getXSize() * map.getYSize();
        int secretDoorCount = Math.max(1, totalRooms / 8); // Approximately 12.5% connections are secret

        for (int i = 0; i < map.getXSize(); i++) {
            for (int j = 0; j < map.getYSize(); j++) {
                Room room = grid[i][j];
                if (room != null && secretDoorsAssigned < secretDoorCount) {
                    // Try to create secret passages to adjacent rooms
                    if (i < map.getXSize() - 1 && grid[i + 1][j] != null && random.nextDouble() < 0.15) {
                        createSecretPassage(room, grid[i + 1][j], Direction.EAST);
                        secretDoorsAssigned++;
                    }
                    if (j < map.getYSize() - 1 && grid[i][j + 1] != null && random.nextDouble() < 0.15) {
                        createSecretPassage(room, grid[i][j + 1], Direction.SOUTH);
                        secretDoorsAssigned++;
                    }
                }
            }
        }

        LOGGER.info("Assigned {} secret doors to the map", secretDoorsAssigned);
    }

    /**
     * Spawns monsters in various rooms throughout the map. Populates the
     * dungeon with enemies.
     *
     * @param map the map to populate with monsters
     */
    public void spawnMonsters(@NonNull Map map) {
        Room[][] grid = map.getWorldGrid();
        int monstersSpawned = 0;
        int totalRooms = map.getXSize() * map.getYSize();
        int monsterRoomCount = Math.max(1, totalRooms / 3); // Approximately 33% of rooms have monsters
        for (int i = 0; i < map.getXSize(); i++) {
            for (int j = 0; j < map.getYSize(); j++) {
                if (i == 0 && j == 0)
                    continue; // Mai mostri nello spawn
                Room room = grid[i][j];
                if (room != null && monstersSpawned < monsterRoomCount && random.nextDouble() < 0.4) {
                    int monsterCount = random.nextInt(4) + 1;
                    List<Entity> entities = room.getEntities();
                    for (int m = 0; m < monsterCount; m++) {
                        Monster monster = createRandomMonster(i, j);
                        entities.add(monster);
                        monstersSpawned++;
                    }
                    LOGGER.debug("Spawned {} monsters in room at position [{}, {}]", monsterCount, i, j);
                }
            }
        }
        LOGGER.info("Spawned {} total monsters on the map", monstersSpawned);
    }

    // === HELPER METHODS ===
    /**
     * Gets the opposite direction.
     *
     * @param direction the original direction
     * @return the opposite direction
     */
    private Direction getOppositeDirection(Direction direction) {
        return switch (direction) {
            case NORTH ->
                Direction.SOUTH;
            case SOUTH ->
                Direction.NORTH;
            case EAST ->
                Direction.WEST;
            case WEST ->
                Direction.EAST;
            default ->
                direction;
        };
    }

    /**
     * Gets a human-readable name for a direction.
     *
     * @param direction the direction
     * @return the direction name
     */
    private String getDirectionName(Direction direction) {
        return direction.name().toLowerCase();
    }

    /**
     * Creates a random trap.
     *
     * @return a randomly generated trap
     */
    private Trap createRandomTrap() {
        String[] trapNames = { "Spike Pit", "Poison Dart", "Fire Trap", "Ice Trap", "Boulder Trap" };
        String[] trapDescriptions = {
                "Hidden spikes emerge from the floor",
                "Poisonous darts shoot from the walls",
                "Flames burst from hidden vents",
                "Freezing mist fills the area",
                "A massive boulder rolls through"
        };
        EntityStatusEffect[] effects = {
                EntityStatusEffect.NORMAL,
                EntityStatusEffect.POISONED,
                EntityStatusEffect.BURNING,
                EntityStatusEffect.FROZEN,
                EntityStatusEffect.STUNNED
        };

        int index = random.nextInt(trapNames.length);
        return new Trap(
                trapNames[index],
                trapDescriptions[index],
                10 + random.nextInt(20), // 10-29 damage
                effects[index]);
    }

    /**
     * Creates a random chest with loot.
     *
     * @return a randomly generated chest
     */
    private Chest createRandomChest() {
        Chest chest = new Chest(random.nextBoolean()); // 50% chance to be locked
        chest.getContent().setCoins(random.nextInt(100) + 10);

        // Add 1-3 random items to chest inventory
        int itemCount = 1 + random.nextInt(3);
        List<Item> items = new ArrayList<>();
        for (int i = 0; i < itemCount; i++) {
            items.add(RandomizerService.randomizeItem(Rarity.COMMON, Rarity.RARE));
        }
        chest.getContent().setItems(items);

        return chest;
    }

    /**
     * Creates a secret passage between two rooms.
     *
     * @param room1     the first room
     * @param room2     the second room
     * @param direction the direction from room1 to room2
     */
    private void createSecretPassage(Room room1, Room room2, Direction direction) {
        // Create secret entrance from room1 to room2
        SecretEntrance secret1to2 = new SecretEntrance(
                "Hidden passage",
                false, // Initially closed
                direction,
                OpenCondition.MANUAL,
                DiscoverDifficulty.values()[random.nextInt(DiscoverDifficulty.values().length)]);

        // Create secret entrance from room2 to room1
        Direction oppositeDirection = getOppositeDirection(direction);
        SecretEntrance secret2to1 = new SecretEntrance(
                "Hidden passage",
                false, // Initially closed
                oppositeDirection,
                OpenCondition.MANUAL,
                DiscoverDifficulty.values()[random.nextInt(DiscoverDifficulty.values().length)]);

        room1.getDoors().put(direction, secret1to2);
        room2.getDoors().put(oppositeDirection, secret2to1);
    }

    /**
     * Creates a random monster.
     *
     * @param x the x position in the map
     * @param y the y position in the map
     * @return a randomly generated monster
     */
    private Monster createRandomMonster(int x, int y) {
        String[] monsterNames = { "Goblin", "Orc", "Skeleton", "Zombie", "Giant Spider" };
        String[] monsterRaces = { "Goblinoid", "Orcish", "Undead", "Undead", "Arachnid" };

        int index = random.nextInt(monsterNames.length);

        return new Monster(
                monsterNames[index],
                20 + random.nextInt(30), // 20-49 health
                monsterRaces[index],
                new Point(x, y),
                5 + random.nextInt(10), // 5-14 initiative
                new Inventory(),
                EntityStatusEffect.NORMAL,
                0,
                5 + random.nextInt(10), // 5-14 damage
                "A " + monsterNames[index].toLowerCase() + " lurks here");
    }
}
