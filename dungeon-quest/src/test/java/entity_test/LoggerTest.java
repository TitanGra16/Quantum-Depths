package entity_test;

import java.awt.Point;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import datamodel.Inventory;
import datamodel.Player;
import datamodel.PlayerClass;
import datamodel.enums.EntityStatusEffect;
import service.utils.PlayerProgressionUtility;

public class LoggerTest {

    /**
     * Tests that logger outputs info and error messages to the console.
     */
    @Test
    void testLogger() {
        Logger logger = LogManager.getLogger(LoggerTest.class);
        logger.info("Questo è un messaggio di test INFO da log4j.");
        logger.error("Questo è un messaggio di test ERROR da log4j.");
    }

    /**
     * Tests that logger outputs info and error messages to a file.
     */
    @Test
    void testLoggerToFile() {

        Logger logger = LogManager.getLogger(LoggerTest.class);
        // Logger logger = LogManager.getLogger("FileLoggerTest");
        logger.info("Questo è un messaggio di test INFO che dovrebbe andare su file.");
        logger.error("Questo è un messaggio di test ERROR che dovrebbe andare su file.");

        // Di default, il percorso e il nome del file di log sono definiti nella configurazione di log4j (es. log4j2.xml o log4j2.properties).
        // Per cambiare il percorso o il nome del file di log, modifica la proprietà 'fileName' nell'appender di tipo File o RollingFile.
        // Esempio di configurazione log4j2.xml:
        // <File name="MyFile" fileName="logs/miofile.log" ...>
        //     ...
        // </File>
        // In assenza di configurazione, log4j potrebbe non scrivere su file oppure usare la configurazione di default (di solito nella cartella di esecuzione).
    }

    /**
     * Tests that player experience gain and level up are logged and processed correctly.
     */
    @Test
    void testPlayerLogger() {
        // Logger logger = LogManager.getLogger("PlayerLoggerTest");
        // logger.info("Questo è un messaggio di test INFO per il logger del player.");
        // logger.error("Questo è un messaggio di test ERROR per il logger del player.");
        // Il codice sopra è commentato perché non c'è una classe specifica per il player nel contesto attuale.
        // Se esiste una classe Player, puoi sostituire "PlayerLoggerTest" con il nome della classe.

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
            new PlayerClass()
        );

        player.getPlayerClass().setLevel(1); // Set initial level to 1
        // Log the player's information
        // The logger is inside the method

        // if you want to level up more just increment the experience
        PlayerProgressionUtility.gainExperience(player, 200);
        assertTrue(player.getPlayerClass().getLevel() > 1, "The level should not be one");
    }

}
