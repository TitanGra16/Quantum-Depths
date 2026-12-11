package combat_test;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.awt.Point;

import datamodel.Entity;
import datamodel.Inventory;
import datamodel.Player;
import datamodel.PlayerClass;
import datamodel.Weapon;
import datamodel.enums.Rarity;
import service.utils.CombatServiceUtility;

class DummyPlayer extends Player {
    public DummyPlayer() {
        super("TestPlayer", 100, "Human", new Point(0,0), 1, new Inventory(10), null, 0, 10, 5, 10, 0, new PlayerClass());
        getPlayerClass().setDescription("WARRIOR");
    }
}
class DummyEntity extends Entity {
    public DummyEntity() {
        super("TestEntity", 50, "Orc", new Point(0,0), 1, new Inventory(10), null, 0);
    }
}
class DummyWeapon extends Weapon {
    public DummyWeapon() {
        super("TestSword", "A sword", Rarity.COMMON, 10, true, true, 20);
    }
}

public class CombatServiceTest {
    /**
     * Tests that damage calculation for a player returns a positive value.
     */
    @Test
    void testCalculateDamage() {
        Player p = new DummyPlayer();
        int damage = CombatServiceUtility.calculateDamage(p);
        assertTrue(damage > 0);
    }

    /**
     * Tests that applying damage to an entity reduces its health correctly.
     */
    @Test
    void testApplyDamage() throws Exception {
        Entity e = new DummyEntity();
        int oldHealth = e.getHealth();
        CombatServiceUtility.applyDamage(e, 10);
        assertEquals(oldHealth - 10, e.getHealth());
    }

    /**
     * Tests that a player can throw an item at an entity successfully.
     */
    @Test
    void testThrowItem() {
        Player p = new DummyPlayer();
        Entity e = new DummyEntity();
        Weapon w = new DummyWeapon();
        p.getInventory().getItems().add(w);
        boolean result = CombatServiceUtility.throwItem(w, e, p);
        assertTrue(result);
    }
}