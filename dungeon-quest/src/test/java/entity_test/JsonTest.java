package entity_test;

import java.awt.Point;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.fasterxml.jackson.databind.ObjectMapper;

import datamodel.ConsumableItem;
import datamodel.EffectType;
import datamodel.Inventory;
import datamodel.Player;
import datamodel.PlayerClass;
import datamodel.Spell;
import datamodel.SpellEffect;
import datamodel.enums.EntityStatusEffect;
import datamodel.enums.Rarity;
import service.impl.InventoryService;
import service.impl.PlayerServiceImpl;

public class JsonTest {

    @TempDir
    Path tempDirectory;

    /**
     * Tests that a Player object can be serialized to JSON and deserialized back correctly.
     */
    @Test
    public void testPlayerJsonSerializationAndDeserialization() throws Exception {

        // By default it sets everything to 0
        PlayerClass c = new PlayerClass();


        Player player = new Player(
            "Elias",
            100,
            "Racoon",
            new Point(2, 3),
            10,
            new Inventory(),
            EntityStatusEffect.NORMAL,
            0,
            15,
            8,
            20,
            100,
            c
        );

        // create a spell effect (it's a nothing spell)
        SpellEffect sp = (caster, target) -> {
            System.out.println("This spell is useless!");
            return true;
        };

        // Create the effective spell
        Spell fireball = new Spell("NothingBall!", "Wizard's worst spell", 0, sp);

        // make him learn a spell
        PlayerServiceImpl.learnSpell(fireball, player);



        // Create a dumb effect
        EffectType effect = (t) -> {
            System.out.println("The potion doesn't do anything!");
            return true;
        };



        ConsumableItem testItem = new ConsumableItem("Potion of nothing", "It doesn't do nothing", Rarity.COMMON, 20, false,false,3, effect);
        InventoryService.addItem(player.getInventory(), testItem);

        ObjectMapper mapper = new ObjectMapper();

        Path path = tempDirectory.resolve("player_test.json");

        mapper.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), player);

        Player deserialized = mapper.readValue(path.toFile(), Player.class);

        assertEquals(player.getName(), deserialized.getName());
        assertEquals(player.getHealth(), deserialized.getHealth());
        assertEquals(player.getRace(), deserialized.getRace());
        assertEquals(player.getPosition(), deserialized.getPosition());
        assertEquals(player.getInitiative(), deserialized.getInitiative());
        assertEquals(player.getExperience(), deserialized.getExperience());
        assertEquals(1, deserialized.getKnownSpells().size());
        assertEquals(fireball.getName(), deserialized.getKnownSpells().iterator().next().getName());
        assertEquals(1, deserialized.getInventory().getItems().size());
        assertEquals(testItem.getName(), deserialized.getInventory().getItems().get(0).getName());
    }
}
