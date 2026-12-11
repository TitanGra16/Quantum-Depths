package item_test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.*;

import datamodel.ConsumableItem;
import datamodel.EffectType;
import datamodel.Player;
import datamodel.Weapon;
import datamodel.enums.Rarity;

public class ItemTest {

    public ConsumableItem item;

    /**
     * Tests that a consumable item correctly heals a player when used.
     */
    @Test
    void testConsumableItem() {
        // Create a new player with the particular health set to 10
        Player p = new Player();
        p.setHealth(10);

        // Createating the effect for the item
        EffectType heal = (player) -> {
            player.setHealth(player.getHealth() + 50);
            return true;
        };

        // Create a consumable item with the healing effect
        item = new ConsumableItem("Potion of heal", "Heals 50 HP", Rarity.COMMON, 100, true, false, 5, heal);

        // Apply the effect to the player
        item.getEffect().use(p);

        // Side note: The item is not removed from the inventory in this test,
        // but in a real scenario, you might want to remove it after use or decrement its uses.
        item.setRemainingUses(item.getRemainingUses() - 1);

        // Verify that the player's health has been updated correctly
        // The player should now have 60 health (10 + 50)
        assertEquals(60, p.getHealth());
    }

    /**
     * Tests that weapon item properties (getters and setters) work as expected.
     */
    @Test
    void testWeaponItemProperties() {
        Weapon weapon = new Weapon("Sword", "A sharp blade", Rarity.COMMON, 100, true, false, 15);
        // Test costruttore e getter
        assertEquals("Sword", weapon.getName());
        assertEquals("A sharp blade", weapon.getDescription());
        assertEquals(Rarity.COMMON, weapon.getRarity());
        assertEquals(100, weapon.getValue());
        assertTrue(weapon.isSellable());
        assertFalse(weapon.isThrowable());
        assertEquals(15, weapon.getDamage());

        // Test setter
        weapon.setName("Axe");
        weapon.setDescription("A heavy axe");
        weapon.setRarity(Rarity.RARE);
        weapon.setValue(200);
        weapon.setSellable(false);
        weapon.setThrowable(true);
        weapon.setDamage(25);

        assertEquals("Axe", weapon.getName());
        assertEquals("A heavy axe", weapon.getDescription());
        assertEquals(Rarity.RARE, weapon.getRarity());
        assertEquals(200, weapon.getValue());
        assertFalse(weapon.isSellable());
        assertTrue(weapon.isThrowable());
        assertEquals(25, weapon.getDamage());
    }

}
