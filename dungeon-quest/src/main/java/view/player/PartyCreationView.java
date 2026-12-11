package view.player;

import java.awt.Point;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import datamodel.Inventory;
import datamodel.Party;
import datamodel.Player;
import datamodel.PlayerClass;
import datamodel.enums.EntityStatusEffect;
import datamodel.Item;
import datamodel.Spell;
import datamodel.enums.Rarity;
import service.impl.PlayerServiceImpl;
import service.impl.RandomizerService;
import view.game.GameView;
import view.game.MenuView;
import view.utils.ConsoleColors;
import view.utils.GameInputManager;

/**
 * View class responsible for managing party creation and player setup.
 * Handles the console interface for creating multiple players and forming a
 * party.
 */
public class PartyCreationView {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private PartyCreationView() {
        // Utility class
    }

    /**
     * Creates a new party by guiding the user through player creation.
     *
     * @return a newly created Party with the specified number of players
     */
    public static Party createNewParty() {
        GameView.clearPrint();
        System.out.println(
                ConsoleColors.THEME_TITLE + "===============================================" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TITLE + "           PARTY CREATION" + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_TITLE + "===============================================" + ConsoleColors.RESET);
        System.out.println();

        // Get number of players
        int numPlayers = getNumberOfPlayers();

        // Create players
        Set<Player> players = new HashSet<>();
        for (int i = 1; i <= numPlayers; i++) {
            System.out.println();
            System.out.println(
                    ConsoleColors.THEME_HIGHLIGHT + "Creating Player " + i + " of " + numPlayers + ConsoleColors.RESET);
            System.out.println(
                    ConsoleColors.THEME_INFO + "-------------------------------------------" + ConsoleColors.RESET);

            Player player = createPlayer(i);
            if (player != null) {
                players.add(player);
                System.out.println(ConsoleColors.THEME_SUCCESS + "Player '" + player.getName()
                        + "' created successfully!" + ConsoleColors.RESET);
            } else {
                System.out.println(ConsoleColors.THEME_ERROR + "Failed to create player " + i
                        + ". Using default player." + ConsoleColors.RESET);
                players.add(createDefaultPlayer(i));
            }
        }

        Party party = new Party(players);
        return party;
    }

    /**
     * Gets the number of players for the party from user input.
     *
     * @return number of players (1-4)
     */
    private static int getNumberOfPlayers() {
        return MenuView.showPartySizeMenu();
    }

    /**
     * Creates a single player through user input.
     *
     * @param playerNumber the number of the player being created
     * @return a newly created Player object
     */
    private static Player createPlayer(int playerNumber) {
        try {
            // Get player name
            String name = GameInputManager.readNonEmptyString("-> Enter player name: ");
            if (name == null || name.trim().isEmpty()) {
                name = "Player" + playerNumber;
            }

            // Get player race
            String race = selectRace();

            // Get player class
            PlayerClass playerClass = selectPlayerClass();

            // Create player with balanced starting stats
            Player player = new Player(
                    name,
                    100, // Starting health
                    race,
                    new Point(0, 0), // Starting position
                    10, // Base initiative
                    new Inventory(20), // Starting inventory with 20 slots
                    EntityStatusEffect.NORMAL, // No status effects
                    0, // No status effect duration
                    15, // Starting strength
                    10, // Starting defense
                    20, // Starting mana
                    0, // Starting experience
                    playerClass);

            // Use RandomizerService to randomize player stats for variety
            RandomizerService.randomizeStats(player);

            // Give the player 1-3 random spells to start with
            int numSpells = 1 + new Random().nextInt(3); // 1-3 spells
            for (int i = 0; i < numSpells; i++) {
                Spell randomSpell = RandomizerService.randomizeSpell();
                PlayerServiceImpl.learnSpell(randomSpell, player);
            }

            // Give the player random starting equipment
            player.setWeapon(RandomizerService.randomizeWeapon());
            player.getInventory().getItems().add(RandomizerService.randomizeArmor());

            // Add some random consumable items to inventory
            for (int i = 0; i < 3; i++) {
                Item randomItem = RandomizerService.randomizeItem(
                        Rarity.COMMON, Rarity.UNCOMMON);
                if (randomItem != null) {
                    player.getInventory().getItems().add(randomItem);
                }
            }

            return player;

        } catch (Exception e) {
            System.out.println(
                    ConsoleColors.THEME_ERROR + "Error creating player: " + e.getMessage() + ConsoleColors.RESET);
            return null;
        }
    }

    /**
     * Allows the user to select a race for their character.
     *
     * @return the selected race name
     */
    private static String selectRace() {
        int choice = MenuView.showRaceSelectionMenu();

        return switch (choice) {
            case 1 -> "Human";
            case 2 -> "Elf";
            case 3 -> "Dwarf";
            case 4 -> "Halfling";
            case 5 -> "Orc";
            default -> "Human";
        };
    }

    /**
     * Allows the user to select a class for their character.
     *
     * @return a PlayerClass object representing the selected class
     */
    private static PlayerClass selectPlayerClass() {
        int choice = MenuView.showClassSelectionMenu();

        return switch (choice) {
            case 1 -> new PlayerClass("WARRIOR", 1, "A strong melee fighter with high damage and defense");
            case 2 -> new PlayerClass("MAGE", 1, "A powerful spellcaster with high mana and magical abilities");
            case 3 ->
                new PlayerClass("ROGUE", 1, "A stealthy and agile fighter with high initiative and critical hits");
            case 4 -> new PlayerClass("PALADIN", 1, "A holy warrior combining combat skills with divine magic");
            case 5 -> new PlayerClass("CLERIC", 1, "A healer and support character with divine spells and healing");
            default -> new PlayerClass("WARRIOR", 1, "A strong melee fighter with high damage and defense");
        };
    }

    /**
     * Creates a default player when player creation fails.
     *
     * @param playerNumber the number of the player being created
     * @return a default Player object
     */
    private static Player createDefaultPlayer(int playerNumber) {
        Player player = new Player(
                "Player" + playerNumber,
                100,
                "Human",
                new Point(0, 0),
                10,
                new Inventory(20),
                EntityStatusEffect.NORMAL,
                0,
                15,
                10,
                20,
                0,
                new PlayerClass("WARRIOR", 1, "A strong melee fighter with high damage and defense"));

        // Use RandomizerService for default players too
        RandomizerService.randomizeStats(player);

        // Give the default player some random spells
        int numSpells = 1 + new Random().nextInt(2); // 1-2 spells for default
        for (int i = 0; i < numSpells; i++) {
            Spell randomSpell = RandomizerService.randomizeSpell();
            PlayerServiceImpl.learnSpell(randomSpell, player);
        }

        // Give default equipment
        player.setWeapon(RandomizerService.randomizeWeapon());
        player.getInventory().getItems().add(RandomizerService.randomizeArmor());

        // Add some basic items
        Item basicItem = RandomizerService.randomizeItem(
                Rarity.COMMON, Rarity.COMMON);
        if (basicItem != null) {
            player.getInventory().getItems().add(basicItem);
        }

        return player;
    }

    /**
     * Displays a summary of the created party.
     *
     * @param party the party to summarize
     */
    // Removed verbose party summary output to keep startup concise
}
