import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import datamodel.enums.EntityStatusEffect;
import datamodel.enums.Rarity;
import service.impl.GameStateService;
import datamodel.Armor;
import datamodel.Chest;
import datamodel.Entrance;
import datamodel.GameState;
import datamodel.Inventory;
import datamodel.Map;
import datamodel.Monster;
import datamodel.Party;
import datamodel.Player;
import datamodel.PlayerClass;
import datamodel.Quest;
import datamodel.RangedWeapon;
import datamodel.Room;
import datamodel.Spell;
import datamodel.Trap;
import datamodel.Weapon;
import datamodel.enums.Direction;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class GameStateTest {

    private static final String TEST_SAVE_NAME = "test_save";
    @TempDir
    private Path tempDirectory;

    private GameState createSampleGameState() {
        Player player = new Player();
        player.setName("TestPlayer");
        player.setHealth(100);
        Set<Player> players = new HashSet<>();
        players.add(player);
        Party party = new Party(players);
        Map map = new Map(2, 2);
        GameState state = new GameState();
        state.setParty(party);
        state.setCurrentMap(map);
        return state;
    }

    @Test
    void testSaveAndLoadGameState() {
        GameState state = createSampleGameState();
        boolean saveResult = GameStateService.saveGameStateWithName(state, TEST_SAVE_NAME, tempDirectory);
        assertTrue(saveResult, "Game state should be saved successfully");
        GameState loadedState = GameStateService.loadGameStateWithName(TEST_SAVE_NAME, tempDirectory);
        assertNotNull(loadedState, "Loaded game state should not be null");
        assertNotNull(loadedState.getParty(), "Loaded party should not be null");
        assertEquals(1, loadedState.getParty().getPlayers().size(), "Loaded party should have one player");
        assertEquals("TestPlayer", loadedState.getParty().getPlayers().iterator().next().getName(),
                "Player name should match");
    }

    @Test
    void testListSaveFiles() {
        GameState state = createSampleGameState();
        // Save the game state
        GameStateService.saveGameStateWithName(state, TEST_SAVE_NAME, tempDirectory);
        String[] saves = GameStateService.listSaveFiles(tempDirectory);
        assertNotNull(saves, "Save files list should not be null");
        boolean found = false;
        for (String name : saves) {
            if (name.equals(TEST_SAVE_NAME)) {
                found = true;
                break;
            }
        }
        assertTrue(found, "The test save file should be listed");
    }

    @Test
    void testSaveAndLoadFullGameState() {
        Player player = new Player();
        player.setName("FullPlayer");
        player.setHealth(150);
        Set<Player> players = new HashSet<>();
        players.add(player);
        Party party = new Party(players);
        Map map = new Map(3, 3);
        Quest quest = new Quest();
        quest.setName("Main Quest");
        quest.setDescription("Complete the main objective.");
        GameState state = new GameState();
        state.setParty(party);
        state.setCurrentMap(map);
        state.setMissionObjective(quest);
        boolean saveResult = GameStateService.saveGameStateWithName(state, "full_test_save", tempDirectory);
        assertTrue(saveResult, "Full GameState should be saved successfully");
        GameState loadedState = GameStateService.loadGameStateWithName("full_test_save", tempDirectory);
        assertNotNull(loadedState);
        assertEquals("Main Quest", loadedState.getMissionObjective().getName());
    }

    @Test
    void testSaveAndLoadFullyPopulatedGameState() {
        // Create a fully populated Player
        Player player = new Player();
        player.setName("FullPlayer");
        player.setHealth(150);
        player.setRace("Human");
        player.setPosition(new java.awt.Point(1, 2));
        player.setInitiative(7);
        player.setStrength(12);
        player.setDefense(8);
        player.setMana(30);
        player.setExperience(100);
        player.setStatusEffect(EntityStatusEffect.NORMAL);
        player.setStatusEffectDuration(0);
        // Inventory with items
        Weapon weapon = new Weapon("Sword", "A sharp blade", Rarity.COMMON, 100, true, false, 15);
        RangedWeapon rangedWeapon = new RangedWeapon("Bow", "A long bow", Rarity.UNCOMMON, 120, true, true, true, 10);
        player.getInventory().setCoins(250);
        player.getInventory().setCapacity(10);
        player.getInventory().getItems().add(weapon);
        player.getInventory().getItems().add(rangedWeapon);
        player.setWeapon(weapon);
        player.setRangedWeapon(rangedWeapon);
        // Known spells
        Spell spell = new Spell("Fireball", "Deals fire damage", 10, (caster, target) -> true);
        player.getKnownSpells().add(spell);
        // Player class
        PlayerClass playerClass = new PlayerClass();
        playerClass.setLevel(5);
        playerClass.setDescription("WARRIOR");
        player.setPlayerClass(playerClass);
        // Party
        Set<Player> players = new HashSet<>();
        players.add(player);
        Party party = new Party(players);
        // Map with rooms, chests, traps, doors
        Map map = new Map(2, 2);
        Room[][] grid = new Room[2][2];
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                Room room = new Room();
                // Add a monster to each room
                Monster monster = new Monster();
                monster.setName("Goblin");
                monster.setHealth(30);
                room.getEntities().add(monster);
                // Add a chest
                Chest chest = new Chest();
                chest.setLocked(false);
                Inventory chestInv = new Inventory();
                chestInv.setCoins(50);
                chest.setContent(chestInv);
                room.getChests().add(chest);
                // Add a trap
                Trap trap = new Trap();
                trap.setName("Pitfall");
                trap.setDamage(10);
                room.setTrap(trap);
                // Add a door
                room.getDoors().put(Direction.NORTH, new Entrance());
                grid[i][j] = room;
            }
        }
        map.setWorldGrid(grid);
        // Quest
        Quest quest = new Quest();
        quest.setName("Main Quest");
        quest.setDescription("Complete the main objective.");
        Inventory reward = new Inventory();
        reward.setCoins(100);
        Armor armor = new Armor("Shield", "A sturdy shield", Rarity.RARE, 200, true, false, 20);
        reward.getItems().add(armor);
        quest.setReward(reward);
        quest.setCompleted(false);
        // Assemble GameState
        GameState state = new GameState();
        state.setParty(party);
        state.setCurrentMap(map);
        state.setMissionObjective(quest);
        boolean saveResult = GameStateService.saveGameStateWithName(state, "fully_populated_test_save", tempDirectory);
        assertTrue(saveResult, "Fully populated GameState should be saved successfully");
        GameState loadedState = GameStateService.loadGameStateWithName("fully_populated_test_save", tempDirectory);
        assertNotNull(loadedState);
        assertEquals(1, loadedState.getParty().getPlayers().size());
        assertTrue(loadedState.getCurrentMap().getWorldGrid()[0][0].getEntities().get(0) instanceof Monster);
        assertTrue(loadedState.getParty().getPlayers().iterator().next().getInventory().getItems().get(0)
                instanceof Weapon);
    }

    @Test
    void testRejectsSaveNamesThatCouldEscapeTheSaveDirectory() {
        GameState state = createSampleGameState();
        assertFalse(GameStateService.saveGameStateWithName(state, "../outside", tempDirectory));
        assertNull(GameStateService.loadGameStateWithName("../outside", tempDirectory));
        assertFalse(GameStateService.deleteSave("../outside", tempDirectory));
    }

    @Test
    void testRoundTripsSaveNamesWithSpacesAndUnicodeLetters() {
        GameState state = createSampleGameState();
        String saveName = "\u00C9quipe de Test";

        assertTrue(GameStateService.saveGameStateWithName(state, saveName, tempDirectory));
        GameState loadedState = GameStateService.loadGameStateWithName(saveName, tempDirectory);

        assertNotNull(loadedState);
        assertEquals("TestPlayer", loadedState.getParty().getPlayers().iterator().next().getName());
        assertArrayEquals(new String[] { saveName }, GameStateService.listSaveFiles(tempDirectory));
    }

    @Test
    void testDeletesSaveFromSuppliedDirectory() {
        GameState state = createSampleGameState();
        assertTrue(GameStateService.saveGameStateWithName(state, TEST_SAVE_NAME, tempDirectory));
        assertTrue(GameStateService.deleteSave(TEST_SAVE_NAME, tempDirectory));
        assertArrayEquals(new String[0], GameStateService.listSaveFiles(tempDirectory));
    }
}