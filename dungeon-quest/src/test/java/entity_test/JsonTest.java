package entity_test;

import java.awt.Point;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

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

        // This is the path where the JSON file will be saved
        // Let's say that it's indipendant from the architecture that you are using
        Path path = Paths.get("src", "test", "data", "player_test.json");
        File file = new File(path.toString());

        // Serialize the Player object to JSON and write it to a file
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, player);

        // Deserialize the JSON back to a Player object
        // This will read the JSON file and convert it back to a Player object
        Player deserialized = mapper.readValue(file, Player.class);

        assertEquals(player.getName(), deserialized.getName());
        assertEquals(player.getHealth(), deserialized.getHealth());
        assertEquals(player.getRace(), deserialized.getRace());
        assertEquals(player.getPosition(), deserialized.getPosition());
        assertEquals(player.getInitiative(), deserialized.getInitiative());
        assertEquals(player.getExperience(), deserialized.getExperience());
        // You can add more asserts for other fields if necessary

        // WARNING: This test will create a file in the src/test/data directory.
        // Make sure to clean up the file after the test if necessary
        // WARNING : If you want to see the file, just comment the line below
        //file.delete();
        // This is optional, but it's a good practice to clean up after tests
    }
}
