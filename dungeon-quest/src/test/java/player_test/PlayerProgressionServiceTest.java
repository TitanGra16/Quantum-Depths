package player_test;
import java.awt.Point;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import datamodel.Inventory;
import datamodel.Monster;
import datamodel.Player;
import datamodel.PlayerClass;
import service.utils.PlayerProgressionUtility;

public class PlayerProgressionServiceTest {
    /**
     * Tests that a player can gain experience points successfully.
     */
    @Test
    void testGainExperience() {
        Player p = new Player("Test", 100, "Human", new Point(0,0), 1, new Inventory(5), null, 0, 10, 5, 10, 0, new PlayerClass());
        boolean result = PlayerProgressionUtility.gainExperience(p, 100);
        assertTrue(result);
        assertTrue(p.getExperience() >= 100);
    }

    @Test
    void testGainExperienceCanAdvancePlayerLevel() {
        Player p = new Player("Test", 100, "Human", new Point(0,0), 1, new Inventory(5), null, 0, 10, 5, 10, 0,
                new PlayerClass());
        p.getPlayerClass().setLevel(1);

        assertTrue(PlayerProgressionUtility.gainExperience(p, 200));
        assertTrue(p.getPlayerClass().getLevel() > 1);
    }

    /**
     * Tests that a player can level up when they have sufficient experience.
     */
    @Test
    void testLevelUp() throws Exception {
        Player p = new Player("Test", 100, "Human", new Point(0,0), 1, new Inventory(5), null, 0, 10, 5, 10, 0, new PlayerClass());
        p.setExperience(10000); // Assicura esperienza sufficiente
        int oldLevel = p.getPlayerClass().getLevel();
        PlayerProgressionUtility.levelUp(p);
        assertTrue(p.getPlayerClass().getLevel() > oldLevel);
    }

    /**
     * Tests that a player can unlock special abilities.
     */
    @Test
    void testUnlockSpecialAbility() {
        Player p = new Player("Test", 100, "Human", new Point(0,0), 1, new Inventory(5), null, 0, 10, 5, 10, 0, new PlayerClass());
        p.getPlayerClass().setDescription("WARRIOR"); // Set the class description
        PlayerProgressionUtility.unlockSpecialAbility(p);
        assertEquals(0, p.getPlayerClass().getSpecialAbilityCooldown());
    }

    /**
     * Tests that a player can unlock ultimate abilities at high levels.
     */
    @Test
    void testUnlockUltimateAbility() {
        Player p = new Player("Test", 100, "Human", new Point(0,0), 1, new Inventory(5), null, 0, 10, 5, 10, 0, new PlayerClass());
        p.getPlayerClass().setDescription("WARRIOR"); // Set the class description
        p.getPlayerClass().setLevel(20); // Forza livello alto
        PlayerProgressionUtility.unlockUltimateAbility(p);
        assertTrue(p.getPlayerClass().canUseUltimateAbility());
    }

    /**
     * Tests that required experience for next level is calculated correctly.
     */
    @Test
    void testGetRequiredExperience() {
        Player p = new Player("Test", 100, "Human", new Point(0,0), 1, new Inventory(5), null, 0, 10, 5, 10, 0, new PlayerClass());
        Integer req = PlayerProgressionUtility.getRequiredExperience(p);
        assertNotNull(req);
    }

    /**
     * Tests that monster experience calculation returns a positive value.
     */
    @Test
    void testCalculateMonsterExperience() {
        Player p = new Player("Test", 100, "Human", new Point(0,0), 1, new Inventory(5), null, 0, 10, 5, 10, 0, new PlayerClass());
        Monster m = new Monster("Goblin", 30, "Goblin", new Point(0,0), 1, new Inventory(5), null, 0, 5, "desc");
        int exp = PlayerProgressionUtility.calculateMonsterExperience(m, p);
        assertTrue(exp >= 10);
    }

    /**
     * Tests that special ability usage check works correctly.
     */
    @Test
    void testCanUseSpecialAbility() {
        Player p = new Player("Test", 100, "Human", new Point(0,0), 1, new Inventory(5), null, 0, 10, 5, 10, 0, new PlayerClass());
        assertFalse(PlayerProgressionUtility.canUseSpecialAbility(p));
    }

    /**
     * Tests that ultimate ability usage check works correctly.
     */
    @Test
    void testCanUseUltimateAbility() {
        Player p = new Player("Test", 100, "Human", new Point(0,0), 1, new Inventory(5), null, 0, 10, 5, 10, 0, new PlayerClass());
        assertFalse(PlayerProgressionUtility.canUseUltimateAbility(p));
    }

    /**
     * Tests that progression information is returned correctly.
     */
    @Test
    void testGetProgressionInfo() {
        Player p = new Player("Test", 100, "Human", new Point(0,0), 1, new Inventory(5), null, 0, 10, 5, 10, 0, new PlayerClass());
        String info = PlayerProgressionUtility.getProgressionInfo(p);
        assertNotNull(info);
    }
}