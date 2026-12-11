package combat_test;
import java.awt.Point;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import datamodel.Inventory;
import datamodel.Monster;
import datamodel.Player;
import datamodel.PlayerClass;
import datamodel.RangedWeapon;
import datamodel.enums.EntityStatusEffect;
import service.utils.PlayerCombatUtility;


class DummyMonster extends Monster {
    public DummyMonster() {
        super("TestMonster", 50, "Orc", new Point(0,0), 1, new Inventory(10), EntityStatusEffect.NORMAL, 0, 4, "desc");
    }
}

public class PlayerCombatServiceTest {
    /**
     * Tests that a player can successfully attack a monster and reduce its health.
     */
    @Test
    void testAttack() throws Exception {
        Player p = new Player("TestPlayer", 100, "Human", new Point(0,0), 1, new Inventory(10), EntityStatusEffect.NORMAL, 0, 10, 5, 10, 0, new PlayerClass());
        Monster m = new DummyMonster();
        boolean result = PlayerCombatUtility.attack(m, p);
        assertTrue(result);
        assertTrue(m.getHealth() < 50);
    }

    /**
     * Tests that a player can successfully attack with a ranged weapon.
     */
    @Test
    void testAttackWithRangedWeapon() throws Exception {
        Player p = new Player("TestPlayer", 100, "Human", new Point(0,0), 1, new Inventory(10), EntityStatusEffect.NORMAL, 0, 10, 5, 10, 0, new PlayerClass());
        Monster m = new DummyMonster();
        RangedWeapon rw = new RangedWeapon("Bow", null, null, 15, true, false, false, 1);
        p.setRangedWeapon(rw);
        rw.setReloaded(true);
        boolean result = PlayerCombatUtility.attackWithRangedWeapon(m, p);
        assertTrue(result);
        assertTrue(m.getHealth() < 50);
    }

    /**
     * Tests that a player can use special abilities without exceptions.
     */
    @Test
    void testUseSpecialAbility() {
        Player p = new Player("TestPlayer", 100, "Human", new Point(0,0), 1, new Inventory(10), null, 0, 10, 5, 10, 0, new PlayerClass());
        boolean result = PlayerCombatUtility.useSpecialAbility(p);
        assertTrue(result || !result); // Solo verifica che non lanci eccezioni
    }

    /**
     * Tests that a player can inspect a monster successfully.
     */
    @Test
    void testInspect() {
        Monster m = new DummyMonster();
        assertTrue(PlayerCombatUtility.inspect(m));
    }
}