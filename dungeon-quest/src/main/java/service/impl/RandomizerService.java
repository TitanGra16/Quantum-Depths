package service.impl;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.Armor;
import datamodel.Chest;
import datamodel.ConsumableItem;
import datamodel.Entity;
import datamodel.GameConstants;
import datamodel.Inventory;
import datamodel.Item;
import datamodel.Merchant;
import datamodel.Monster;
import datamodel.Player;
import datamodel.Quest;
import datamodel.QuestObjective;
import datamodel.RangedWeapon;
import datamodel.Room;
import datamodel.Spell;
import datamodel.Trap;
import datamodel.Weapon;
import datamodel.enums.EntityStatusEffect;
import datamodel.enums.ObjectiveType;
import datamodel.enums.Rarity;
import lombok.NonNull;
import service.ItemService;
import service.utils.PlayerSpellUtility;

/**
 * Service class responsible for managing randomization operations in the game.
 * Provides methods for generating random items, monsters, and other game
 * elements using balanced constants from GameConstants.
 *
 * <p>
 * Refactored: keeps Javadoc, uses java.util.Random, respects existing
 * constants, improves readability, logging, and input validation.
 * </p>
 *
 * @author [Marco Marinanza]
 */
public class RandomizerService {

    /**
     * Logger for the RandomizerService class.
     */
    private static final Logger LOGGER = LogManager.getLogger(RandomizerService.class);

    /**
     * Random instance for all randomization operations.
     */
    private static final Random RANDOM = new Random();

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private RandomizerService() {
    }

    /**
     * Randomizes the stats of the given player using balanced values.
     *
     * @param player the player whose stats are to be randomized
     */
    public static void randomizeStats(@NonNull Player player) {
        int strength = 1 + RANDOM.nextInt(GameConstants.MAX_PLAYER_STAT);
        int defense = 1 + RANDOM.nextInt(GameConstants.MAX_PLAYER_STAT);
        player.setStrength(strength);
        player.setDefense(defense);
        LOGGER.info("Randomized stats for player {}: strength={}, defense={}", player.getName(), strength, defense);
    }

    /**
     * Generates a random item based on the provided rarity range. Items are
     * created with balanced stats using rarity multipliers.
     *
     * @param minimumRarity the minimum rarity of the item to generate
     * @param maximumRarity the maximum rarity of the item to generate
     * @return a randomly generated item with appropriate stats
     * @throws IllegalArgumentException if minimumRarity > maximumRarity
     */
    public static Item randomizeItem(@NonNull Rarity minimumRarity, @NonNull Rarity maximumRarity) {
        if (minimumRarity.ordinal() > maximumRarity.ordinal()) {
            throw new IllegalArgumentException("minimumRarity must be <= maximumRarity");
        }
        int rarityIndex = minimumRarity.ordinal()
                          + RANDOM.nextInt(maximumRarity.ordinal() - minimumRarity.ordinal() + 1);
        Rarity randomRarity = Rarity.values()[rarityIndex];
        return createItemWithRarity(randomRarity);
    }

    /**
     * Creates an item with the specified rarity using appropriate multipliers
     * and random type.
     *
     * @param rarity the rarity of the item to create
     * @return a randomly generated item of the specified rarity
     */
    private static Item createItemWithRarity(@NonNull Rarity rarity) {
        double multiplier = rarity.getRarityMultiplier();
        int weaponValue = (int) (GameConstants.BASE_WEAPON_VALUE * multiplier);
        int weaponDamage = (int) (GameConstants.BASE_WEAPON_DAMAGE * multiplier);
        int armorValue = (int) (GameConstants.BASE_ARMOR_VALUE * multiplier);
        int armorDefense = (int) (GameConstants.BASE_ARMOR_DEFENSE * multiplier);
        int itemValue = (int) (GameConstants.BASE_ITEM_VALUE * multiplier);
        int itemType = RANDOM.nextInt(4); // 0: weapon, 1: armor, 2: ranged weapon, 3: consumable
        return switch (itemType) {
        case 0 ->
                createWeaponWithRarity(rarity, weaponValue, weaponDamage);
        case 1 ->
                createArmorWithRarity(rarity, armorValue, armorDefense);
        case 2 ->
                createRangedWeaponWithRarity(rarity, weaponValue);
        case 3 ->
                createConsumableWithRarity(rarity, itemValue);
            default ->
            createWeaponWithRarity(rarity, weaponValue, weaponDamage);
        };
    }

    private static Item createConsumableWithRarity(@NonNull Rarity rarity, int value) {
        Integer randomIndexName = RANDOM.nextInt(0, GameConstants.ITEM_NAME.length);

        ConsumableItem newItem = new ConsumableItem();
        newItem.setName(GameConstants.ITEM_NAME[randomIndexName]);

        // Set appropriate description based on the randomly selected item
        newItem.setDescription(GameConstants.ITEM_DESCRIPTIONS[randomIndexName]);

        // Apply rarity to the item
        newItem.setRarity(rarity);

        // Set sellable and throwable properties
        newItem.setSellable(true);

        // Consumables are not throwable
        newItem.setThrowable(false);

        // Set a random number of uses between 1 and 4
        newItem.setRemainingUses(RANDOM.nextInt(1, 5));

        // Load consumable effects and set value
        ItemService.loadConsumableEffectFor(newItem);
        newItem.setValue(value);

        return newItem;
    }

    /**
     * Creates a weapon with the specified rarity, value, and damage.
     *
     * @param rarity the rarity of the weapon
     * @param value  the value of the weapon
     * @param damage the damage of the weapon
     * @return a randomly generated weapon
     */
    private static Weapon createWeaponWithRarity(@NonNull Rarity rarity, int value, int damage) {
        int rarityIdx = rarity.ordinal();
        String[] weaponNames = GameConstants.WEAPON_NAMES[rarityIdx];
        String[] weaponDescriptions = GameConstants.WEAPON_DESCRIPTIONS[rarityIdx];
        int index = RANDOM.nextInt(weaponNames.length);

        boolean isThrowable = RANDOM.nextBoolean();
        boolean isSellable = RANDOM.nextBoolean();

        return new Weapon(weaponNames[index], weaponDescriptions[index], rarity, value, isSellable, isThrowable,
                          damage);
    }

    /**
     * Creates an armor with the specified rarity, value, and defense.
     *
     * @param rarity  the rarity of the armor
     * @param value   the value of the armor
     * @param defense the defense of the armor
     * @return a randomly generated armor
     */
    private static Armor createArmorWithRarity(@NonNull Rarity rarity, int value, int defense) {
        String[] armorNames = GameConstants.ARMOR_NAMES[rarity.ordinal()];
        String[] armorDescriptions = GameConstants.ARMOR_DESCRIPTIONS[rarity.ordinal()];
        int index = RANDOM.nextInt(armorNames.length);
        return new Armor(armorNames[index], armorDescriptions[index], rarity, value, true, false, defense);
    }

    /**
     * Creates a ranged weapon with the specified rarity and value.
     *
     * @param rarity the rarity of the ranged weapon
     * @param value  the value of the ranged weapon
     * @return a randomly generated ranged weapon
     */
    private static RangedWeapon createRangedWeaponWithRarity(@NonNull Rarity rarity, int value) {
        String[] rangedNames = GameConstants.RANGED_NAMES[rarity.ordinal()];
        String[] rangedDescriptions = GameConstants.RANGED_DESCRIPTIONS[rarity.ordinal()];
        int index = RANDOM.nextInt(rangedNames.length);
        int damage = (int) (GameConstants.BASE_WEAPON_DAMAGE * rarity.getRarityMultiplier());

        boolean isThrowable = RANDOM.nextBoolean();
        boolean isSellable = RANDOM.nextBoolean();

        return new RangedWeapon(rangedNames[index], rangedDescriptions[index], rarity, value, isSellable, isThrowable,
                                true, damage);
    }

    /**
     * Generates a random spell with balanced effects and mana costs.
     *
     * @return a randomly generated spell
     */
    public static Spell randomizeSpell() {
        int[] manaCosts = {
            GameConstants.FIREBALL_MANA_COST,
            GameConstants.ICE_SHARD_MANA_COST,
            GameConstants.LIGHTNING_BOLT_MANA_COST,
            GameConstants.HEALING_LIGHT_MANA_COST,
            GameConstants.BLESSING_MANA_COST,
            GameConstants.POISON_BLAST_MANA_COST,
            GameConstants.CURSE_MANA_COST
        };

        int index = RANDOM.nextInt(GameConstants.SPELL_NAMES.length);
        String name = GameConstants.SPELL_NAMES[index];
        String description = GameConstants.SPELL_DESCRIPTIONS[index];
        int manaCost = manaCosts[index];

        // Special effect is set to null because it will be set later
        // by PlayerSpellUtility.unlockSpellEffectFor(spell)

        Spell spell = new Spell(name, description, manaCost, null);
        PlayerSpellUtility.loadSpellEffectFor(spell);

        return spell;
    }

    /**
     * Generates a random merchant with balanced inventory and dialogues.
     *
     * @return a randomly generated merchant
     */
    public static Merchant randomizeMerchant() {
        Merchant merchant = new Merchant();

        int itemCount = GameConstants.MIN_MERCHANT_ITEMS + RANDOM.nextInt(GameConstants.MAX_MERCHANT_ITEMS
                        - GameConstants.MIN_MERCHANT_ITEMS + 1);

        List<Item> sellableItems = new ArrayList<>();

        for (int i = 0; i < itemCount; i++) {
            Rarity minRarity = getWeightedMerchantRarity();
            Rarity maxRarity = getMaxRarityForMerchant(minRarity);
            Item randomItem = randomizeItem(minRarity, maxRarity);

            if (randomItem != null) {
                sellableItems.add(randomItem);
            }
        }

        merchant.setSellableItems(sellableItems);
        merchant.setDialogues(DialogueService.generateMerchantDialogues());

        LOGGER.info("Generated merchant with {} items and {} dialogues",
                    sellableItems.size(), merchant.getDialogues().size());

        return merchant;
    }

    /**
     * Generates a random chest with balanced content.
     *
     * @return a randomly generated chest
     */
    public static Chest randomizeChest() {
        Chest chest = new Chest();
        chest.setLocked(RANDOM.nextDouble() < GameConstants.CHEST_LOCK_PROBABILITY);

        Inventory chestInventory = new Inventory();
        chestInventory.setCapacity(GameConstants.CHEST_INVENTORY_CAPACITY);

        int itemCount = GameConstants.MIN_CHEST_ITEMS + RANDOM.nextInt(GameConstants.MAX_CHEST_ITEMS
                        - GameConstants.MIN_CHEST_ITEMS + 1);

        List<Item> items = new ArrayList<>();
        for (int i = 0; i < itemCount; i++) {
            Item randomItem = randomizeItem(Rarity.COMMON, Rarity.LEGENDARY);
            if (randomItem != null) {
                items.add(randomItem);
            }
        }

        chestInventory.setItems(items);

        int coins = GameConstants.MIN_CHEST_COINS + RANDOM.nextInt(GameConstants.MAX_CHEST_COINS
                    - GameConstants.MIN_CHEST_COINS + 1);
        chestInventory.setCoins(coins);

        chest.setContent(chestInventory);

        LOGGER.info("Generated chest with {} items, {} coins, locked: {}",
                    items.size(), coins, chest.isLocked());

        return chest;
    }

    /**
     * Generates a random monster with balanced stats and loot.
     *
     * @return a randomly generated monster
     */
    public static Monster randomizeMonster() {
        Monster monster = new Monster();

        int monsterIndex = RANDOM.nextInt(GameConstants.MONSTER_NAMES.length);

        monster.setName(GameConstants.MONSTER_NAMES[monsterIndex]);
        monster.setRace(GameConstants.MONSTER_RACES[monsterIndex]);
        monster.setDescription(GameConstants.MONSTER_DESCRIPTIONS[monsterIndex]);

        monster.setHealth(GameConstants.MIN_MONSTER_HEALTH
                          + RANDOM.nextInt(GameConstants.MAX_MONSTER_HEALTH
                                           - GameConstants.MIN_MONSTER_HEALTH + 1));

        monster.setInitiative(GameConstants.MIN_MONSTER_INITIATIVE
                              + RANDOM.nextInt(GameConstants.MAX_MONSTER_INITIATIVE
                                               - GameConstants.MIN_MONSTER_INITIATIVE + 1));

        int damage = GameConstants.MIN_MONSTER_DAMAGE
                     + RANDOM.nextInt(GameConstants.MAX_MONSTER_DAMAGE
                                      - GameConstants.MIN_MONSTER_DAMAGE + 1);
        monster.setDamage(damage);

        monster.setPosition(new Point(
                                RANDOM.nextInt(GameConstants.MAX_ROOM_X_COORDINATE),
                                RANDOM.nextInt(GameConstants.MAX_ROOM_Y_COORDINATE)));

        monster.setInventory(generateMonsterInventory());

        monster.setStatusEffect(EntityStatusEffect.NORMAL);
        monster.setStatusEffectDuration(0);

        LOGGER.info("Generated {} ({}) with {} health, {} damage, {} initiative",
                    monster.getName(), monster.getRace(), monster.getHealth(),
                    damage, monster.getInitiative());

        return monster;
    }

    /**
     * Generates a balanced inventory for a monster.
     *
     * @return a randomly generated monster inventory
     */
    private static Inventory generateMonsterInventory() {
        Inventory inventory = new Inventory();

        int capacity = GameConstants.MIN_MONSTER_INVENTORY_SIZE
                       + RANDOM.nextInt(GameConstants.MAX_MONSTER_INVENTORY_SIZE
                                        - GameConstants.MIN_MONSTER_INVENTORY_SIZE + 1);

        inventory.setCapacity(capacity);

        List<Item> items = new ArrayList<>();
        for (int i = 0; i < capacity; i++) {
            Item randomItem = randomizeItem(Rarity.COMMON, Rarity.RARE);
            if (randomItem != null) {
                items.add(randomItem);
            }
        }

        inventory.setItems(items);

        int coins = GameConstants.MIN_MONSTER_COINS
                    + RANDOM.nextInt(GameConstants.MAX_MONSTER_COINS
                                     - GameConstants.MIN_MONSTER_COINS + 1);
        inventory.setCoins(coins);

        return inventory;
    }

    /**
     * Gets a weighted rarity for merchant items based on configured
     * probabilities.
     *
     * @return a weighted rarity for merchant inventory
     */
    private static Rarity getWeightedMerchantRarity() {
        double rand = RANDOM.nextDouble();
        if (rand < GameConstants.MERCHANT_COMMON_ITEM_WEIGHT) {
            return Rarity.COMMON;
        } else if (rand < GameConstants.MERCHANT_COMMON_ITEM_WEIGHT
                   + GameConstants.MERCHANT_UNCOMMON_ITEM_WEIGHT) {
            return Rarity.UNCOMMON;
        } else {
            return Rarity.RARE;
        }
    }

    /**
     * Gets an appropriate maximum rarity for merchant items.
     *
     * @param minRarity the minimum rarity
     * @return an appropriate maximum rarity
     */
    private static Rarity getMaxRarityForMerchant(Rarity minRarity) {
        int maxOrdinal = Math.min(minRarity.ordinal() + 2, Rarity.EPIC.ordinal());
        return Rarity.values()[maxOrdinal];
    }

    /**
     * Generates a random trap.
     *
     * @return a random trap.
     */
    public static Trap randomizeTrap() {

        Trap trap = new Trap();
        // Set random trap type
        int trapIndex = RANDOM.nextInt(GameConstants.TRAP_NAMES.length);

        trap.setName(GameConstants.TRAP_NAMES[trapIndex]);
        trap.setDescription(GameConstants.TRAP_DESCRIPTIONS[trapIndex]);

        // Set random damage
        int damage = GameConstants.MIN_TRAP_DAMAGE
                     + RANDOM.nextInt(GameConstants.MAX_TRAP_DAMAGE
                                      - GameConstants.MIN_TRAP_DAMAGE + 1);
        trap.setDamage(damage);

        // Set effect based on trap type
        EntityStatusEffect effect = GameConstants.TRAP_EFFECTS[trapIndex];
        trap.setEffect(effect);
        return trap;
    }

    /**
     * Generates a random room with a chance to contain a trap, a chest, and a
     * monster. The room will never contain a Player.
     *
     * @return a randomly generated room
     */
    public static Room randomizeRoom() {
        Room room = new Room();
        // 50% chance to add a trap
        if (RANDOM.nextBoolean()) {
            Trap trap = randomizeTrap();
            room.setTrap(trap);
        }
        // 50% chance to add a chest
        if (RANDOM.nextBoolean()) {
            Chest chest = randomizeChest();
            List<Chest> chests = room.getChests();
            if (chests != null) {
                chests.add(chest);
            }
        }
        // 50% chance to add a monster
        if (RANDOM.nextBoolean()) {
            Monster monster = randomizeMonster();
            List<Entity> entities = room.getEntities();
            if (entities != null) {
                entities.add(monster);
            }
        }
        return room;
    }

    /**
     * Generates a random entity (either a Monster or a Player, chosen
     * randomly).
     *
     * @return a randomly generated entity
     */
    public static Entity randomizeEntity() {
        if (RANDOM.nextBoolean()) {
            return randomizeMonster();
        } else {
            Player player = new Player();
            randomizeStats(player);
            return player;
        }
    }

    /**
     * Generates a random quest with random objective, name, description, and
     * rewards. Creates varied quest types for map-wide objectives that support
     * multiple player contributions. All quests are designed to be completed
     * across the entire dungeon, not limited to single rooms.
     *
     * @return a randomly generated quest with complete objective and reward
     */
    public static Quest randomizeQuest() {
        LOGGER.debug("Generating random quest for map-wide completion");

        ObjectiveType[] allowedTypes = new ObjectiveType[] { ObjectiveType.KILL_ENEMIES, ObjectiveType.EXPLORE_ROOM };
        ObjectiveType selectedType = allowedTypes[RANDOM.nextInt(allowedTypes.length)];
        int typeIndex = selectedType.ordinal();

        // Generate quest name and description based on objective type
        String questName = GameConstants.QUEST_NAMES[typeIndex][RANDOM
                           .nextInt(GameConstants.QUEST_NAMES[typeIndex].length)];
        String questDescription = GameConstants.QUEST_DESCRIPTIONS[typeIndex][RANDOM
                                  .nextInt(GameConstants.QUEST_DESCRIPTIONS[typeIndex].length)];

        // Create quest objective based on type (designed for map-wide completion)
        QuestObjective objective = createObjectiveForType(selectedType);

        // Create quest with basic info
        Quest quest = new Quest(questName, questDescription, objective);

        // Add random rewards to the quest (scaled for team completion)
        addRandomRewardToQuest(quest);

        LOGGER.debug("Generated map-wide quest: {} with objective: {}", questName, selectedType);
        return quest;
    }

    /**
     * Creates a quest objective based on the specified objective type. All
     * objectives are designed for map-wide completion and support multiple
     * player contributions.
     *
     * @param type the type of objective to create
     * @return a configured quest objective
     */
    private static QuestObjective createObjectiveForType(ObjectiveType type) {
        switch (type) {
        case KILL_ENEMIES:
            int enemiesToKill = RANDOM.nextInt(8) + 5; // Kill 5-12 enemies across the map
            return new QuestObjective(
                       type,
                       null, // Generic kill quest across entire dungeon
                       enemiesToKill,
                       "Eliminate " + enemiesToKill + " monsters throughout the dungeon (all players contribute)");

        case FIND_ITEM:
            int roomsAlt = RANDOM.nextInt(4) + 3;
            return new QuestObjective(
                       ObjectiveType.EXPLORE_ROOM,
                       null,
                       roomsAlt,
                       "Explore " + roomsAlt + " different areas of the dungeon (team effort)");

        case EXPLORE_ROOM:
            int roomsToExplore = RANDOM.nextInt(4) + 3; // Explore 3-6 rooms across the map
            return new QuestObjective(
                       type,
                       null, // Generic room exploration across the dungeon
                       roomsToExplore,
                       "Explore " + roomsToExplore + " different areas of the dungeon (team effort)");

        case DEFEAT_BOSS:
            int killsAlt = RANDOM.nextInt(8) + 5;
            return new QuestObjective(
                       ObjectiveType.KILL_ENEMIES,
                       null,
                       killsAlt,
                       "Eliminate " + killsAlt + " monsters throughout the dungeon (all players contribute)");

        default:
            // Fallback to kill enemies
            int fallbackKills = RANDOM.nextInt(8) + 5;
            return new QuestObjective(
                       ObjectiveType.KILL_ENEMIES,
                       null,
                       fallbackKills,
                       "Eliminate " + fallbackKills + " monsters throughout the dungeon");
        }
    }

    /**
     * Adds random rewards to a quest's inventory. Rewards are scaled
     * appropriately for map-wide quests that may involve multiple players.
     *
     * @param quest the quest to add rewards to
     */
    private static void addRandomRewardToQuest(Quest quest) {
        Inventory rewards = quest.getReward();

        // Add base coin reward (higher for map-wide quests)
        int coinReward = (RANDOM.nextInt(300) + 200); // 200-500 coins for map-wide completion
        rewards.setCoins(coinReward);

        // Add 2-4 random items as rewards (more generous for team quests)
        int numRewards = RANDOM.nextInt(3) + 2;

        for (int i = 0; i < numRewards; i++) {
            // Randomly decide reward type (35% weapon, 35% armor, 30% consumable item)
            int rewardType = RANDOM.nextInt(10);

            if (rewardType < 3) {
                // Add weapon reward (higher chance for better rarity)
                Rarity minRarity = RANDOM.nextBoolean() ? Rarity.COMMON : Rarity.UNCOMMON;
                Rarity maxRarity = RANDOM.nextBoolean() ? Rarity.RARE : Rarity.EPIC;
                Item weapon = randomizeItem(minRarity, maxRarity);
                rewards.getItems().add(weapon);
            } else if (rewardType < 6) {
                // Add armor reward (higher chance for better rarity)
                Rarity minRarity = RANDOM.nextBoolean() ? Rarity.COMMON : Rarity.UNCOMMON;
                Rarity maxRarity = RANDOM.nextBoolean() ? Rarity.RARE : Rarity.EPIC;
                Item armor = randomizeItem(minRarity, maxRarity);
                rewards.getItems().add(armor);
            } else {
                // Add consumable item reward (healing potions, etc.)
                ConsumableItem consumable = new ConsumableItem();
                String[] potionNames = { "Health Potion", "Mana Potion", "Strength Elixir", "Defense Brew" };
                String[] potionDescs = {
                    "Restores health when consumed",
                    "Restores mana when consumed",
                    "Temporarily increases strength",
                    "Temporarily increases defense"
                };
                int potionIndex = RANDOM.nextInt(potionNames.length);
                consumable.setName(potionNames[potionIndex]);
                consumable.setDescription(potionDescs[potionIndex]);
                consumable.setValue((RANDOM.nextInt(30) + 20) * 5); // 100-250 gold value
                consumable.setRarity(RANDOM.nextBoolean() ? Rarity.COMMON : Rarity.UNCOMMON);
                consumable.setSellable(true);
                consumable.setThrowable(false);
                consumable.setRemainingUses(RANDOM.nextInt(3) + 2); // 2-4 uses
                rewards.getItems().add(consumable);
            }
        }

        LOGGER.debug("Added {} coin reward and {} item rewards to map-wide quest", coinReward, numRewards);
    }

    /**
     * Generates a random weapon with random rarity.
     *
     * @return a randomly generated weapon
     */
    public static Weapon randomizeWeapon() {
        Rarity rarity = Rarity.values()[RANDOM.nextInt(Rarity.values().length)];
        int value = (int) (GameConstants.BASE_WEAPON_VALUE * rarity.getRarityMultiplier());
        int damage = (int) (GameConstants.BASE_WEAPON_DAMAGE * rarity.getRarityMultiplier());
        return createWeaponWithRarity(rarity, value, damage);
    }

    /**
     * Generates a random ranged weapon with random rarity.
     *
     * @return a randomly generated ranged weapon
     */
    public static RangedWeapon randomizeRangedWeapon() {
        Rarity rarity = Rarity.values()[RANDOM.nextInt(Rarity.values().length)];
        int value = (int) (GameConstants.BASE_WEAPON_VALUE * rarity.getRarityMultiplier());
        return createRangedWeaponWithRarity(rarity, value);
    }

    /**
     * Generates a random armor with random rarity.
     *
     * @return a randomly generated armor
     */
    public static Armor randomizeArmor() {
        Rarity rarity = Rarity.values()[RANDOM.nextInt(Rarity.values().length)];
        int value = (int) (GameConstants.BASE_ARMOR_VALUE * rarity.getRarityMultiplier());
        int defense = (int) (GameConstants.BASE_ARMOR_DEFENSE * rarity.getRarityMultiplier());
        return createArmorWithRarity(rarity, value, defense);
    }
}
