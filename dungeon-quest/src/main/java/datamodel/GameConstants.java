package datamodel;

import datamodel.enums.EntityStatusEffect;

/**
 * Central configuration class containing all game balance constants.
 * This class provides a single point of configuration for all numerical
 * values used throughout the game, making balance adjustments easier.
 *
 * @author [Giuseppe Maglione]
 */
public final class GameConstants {

    // ============================================================================================
    // PLAYER CONSTANTS
    // ============================================================================================

    /**
     * Maximum stat value for player randomization.
     * Used for strength, defense, and other player attributes.
     */
    public static final int MAX_PLAYER_STAT = 100;

    /**
     * Maximum stat value for player health.
     */
    public static final int MAX_PLAYER_HEALTH = 150;

    /**
     * Maximum stat value for player mana.
     * Used for spellcasting and abilities.
     */
    public static final int MAX_PLAYER_MANA = 100;

    // ============================================================================================
    // WEAPON CONSTANTS (BASE VALUES)
    // ============================================================================================

    /**
     * Base value (in coins) for weapons.
     * This value is multiplied by rarity multipliers to get final price.
     */
    public static final int BASE_WEAPON_VALUE = 15;

    /**
     * Base damage dealt by weapons.
     * This value is multiplied by rarity multipliers to get final damage.
     */
    public static final int BASE_WEAPON_DAMAGE = 12;

    // ============================================================================================
    // ARMOR CONSTANTS (BASE VALUES)
    // ============================================================================================

    /**
     * Base value (in coins) for armor pieces.
     * This value is multiplied by rarity multipliers to get final price.
     */
    public static final int BASE_ARMOR_VALUE = 12;

    /**
     * Base defense provided by armor pieces.
     * This value is multiplied by rarity multipliers to get final defense.
     */
    public static final int BASE_ARMOR_DEFENSE = 8;

    // ============================================================================================
    // SPELL MANA COSTS
    // ============================================================================================

    /**
     * Mana cost for Fireball spell.
     * Offensive spell with moderate cost and burning effect.
     */
    public static final int FIREBALL_MANA_COST = 6;

    /**
     * Mana cost for Ice Shard spell.
     * Control spell that freezes enemies, balanced for utility.
     */
    public static final int ICE_SHARD_MANA_COST = 7;

    /**
     * Mana cost for Lightning Bolt spell.
     * High-impact spell with stunning effect, higher cost.
     */
    public static final int LIGHTNING_BOLT_MANA_COST = 9;

    /**
     * Mana cost for Healing Light spell.
     * Essential healing spell with low cost for sustainability.
     */
    public static final int HEALING_LIGHT_MANA_COST = 4;

    /**
     * Mana cost for Blessing of Vitality spell.
     * Beneficial status effect with moderate cost.
     */
    public static final int BLESSING_MANA_COST = 8;

    /**
     * Mana cost for Poison Blast spell.
     * Damage-over-time spell with reasonable cost.
     */
    public static final int POISON_BLAST_MANA_COST = 5;

    /**
     * Mana cost for Curse of Weakness spell.
     * Debuff spell with high cost due to powerful effect.
     */
    public static final int CURSE_MANA_COST = 10;

    // ============================================================================================
    // CONSUMABLE ITEM CONSTANTS
    // ============================================================================================


    // CHECK IN ITEM SERVICE FOR THE EFFECTS OF THE ITEMS
    /**
     * Consumable item names used for random generation.
     */
    public static String[] ITEM_NAME = {
        "Health Potion", "Mana Potion", "Strengh Potion", "Potion of Defense",
        "Blessing Scroll", "Curse Scroll", "Fire Scroll",
        "Scroll of Heal",
    };

    /**
     * Descriptions for consumable items corresponding to ITEM_NAME array.
     * Provides atmospheric flavor text for each consumable item.
     */
    public static String[] ITEM_DESCRIPTIONS = {
        "A crimson elixir that restores vitality to the wounded.",
        "A shimmering blue liquid that replenishes magical energy.",
        "A potent brew that temporarily enhances physical power.",
        "A thick, amber potion that fortifies against incoming attacks.",
        "Ancient parchment inscribed with protective divine words.",
        "Dark scroll emanating malevolent energy and forbidden magic.",
        "A scroll crackling with elemental fire magic.",
        "Sacred text containing powerful healing incantations.",
    };

    /**
     * Base coin value for generic items (pre-rarity multiplier).
     */
    public static final int BASE_ITEM_VALUE = 10;


    // ============================================================================================
    // SPELL EFFECTS VALUES
    // ============================================================================================

    /**
     * Direct damage dealt by Fireball spell.
     * Balanced against weapon damage for spell viability.
     */
    public static final int FIREBALL_DAMAGE = 14;

    /**
     * Direct damage dealt by Lightning Bolt spell.
     * Higher damage justifies higher mana cost.
     */
    public static final int LIGHTNING_BOLT_DAMAGE = 18;

    /**
     * Amount of health restored by Healing Light spell.
     * Balanced to be useful without being overpowered.
     */
    public static final int HEALING_LIGHT_AMOUNT = 16;

    /**
     * Health restored per turn by Blessing of Vitality.
     * Gradual healing over time effect.
     */
    public static final int BLESSING_HEAL_PER_TURN = 5;

    /**
     * Damage dealt per turn by Poison effect.
     * Consistent damage-over-time value.
     */
    public static final int POISON_DAMAGE_PER_TURN = 3;

    // ============================================================================================
    // SPELLS CONSTANTS
    // ============================================================================================

    /**
     * Available spell names for random generation.
     * Provides variety in spell types encountered by players.
     */
    public static final String[] SPELL_NAMES = {
        "Fireball", "Ice Shard", "Lightning Bolt", "Healing Light",
        "Bless", "Poison Blast", "Curse of Weakness"
    };

    /**
     * Descriptions for each spell type.
     * Provides atmospheric flavor text for spells.
     */
    public static final String[] SPELL_DESCRIPTIONS = {
        "A fiery explosion that burns the target.",
        "A shard of ice that freezes the enemy.",
        "A bolt of lightning that stuns the enemy.",
        "A light that heals an ally.",
        "A blessing that heals an ally each turn.",
        "A blast that poisons the enemy.",
        "A curse that weakens the enemy."
    };

    /**
     * Spell effects based on type.
     * Used to apply effects in combat.
     * (these are not the same as EntityStatusEffect, but rather the effects of the
     * spells themselves)
     * Used in a switch statement to apply the effects in combat.
     */
    public final static String[] SPELL_EFFECTS = {
        "fireball", "ice", "lightning", "heal", "bless", "poison", "curse"
    };

    // ============================================================================================
    // MERCHANT CONSTANTS
    // ============================================================================================

    /**
     * Maximum health points for a merchant.
     */
    public static final int MAX_MERCHANT_HEALTH = 80;

    /**
     * Minimum number of items a merchant's shop can contain.
     * Ensures merchants always have some inventory.
     */
    public static final int MIN_MERCHANT_ITEMS = 4;

    /**
     * Maximum number of items a merchant's shop can contain.
     * Prevents overwhelming player choice while maintaining variety.
     */
    public static final int MAX_MERCHANT_ITEMS = 10;

    /**
     * Minimum number of dialogue options a merchant can have.
     * Ensures basic merchant interaction.
     */
    public static final int MIN_MERCHANT_DIALOGUES = 3;

    /**
     * Maximum number of dialogue options a merchant can have.
     * Provides variety without excessive repetition.
     */
    public static final int MAX_MERCHANT_DIALOGUES = 6;

    /**
     * Probability weight for common items in merchant shops (0.0 to 1.0).
     * Higher value means more common items in shops.
     */
    public static final double MERCHANT_COMMON_ITEM_WEIGHT = 0.6; // 60%

    /**
     * Probability weight for uncommon items in merchant shops (0.0 to 1.0).
     * Moderate availability of better items.
     */
    public static final double MERCHANT_UNCOMMON_ITEM_WEIGHT = 0.3; // 30%

    /**
     * Probability weight for rare items in merchant shops (0.0 to 1.0).
     * Rare items should be genuinely rare in shops.
     */
    public static final double MERCHANT_RARE_ITEM_WEIGHT = 0.1; // 10%

    // ============================================================================================
    // CHEST CONSTANTS
    // ============================================================================================

    /**
     * Minimum number of items a chest can contain.
     * Allows for empty chests to add variety.
     */
    public static final int MIN_CHEST_ITEMS = 0;

    /**
     * Maximum number of items a chest can contain.
     * Balanced to make chests rewarding without being overpowered.
     */
    public static final int MAX_CHEST_ITEMS = 5;

    /**
     * Minimum amount of coins a chest can contain.
     * Ensures chests provide some economic value.
     */
    public static final int MIN_CHEST_COINS = 8;

    /**
     * Maximum amount of coins a chest can contain.
     * Balanced reward for exploration.
     */
    public static final int MAX_CHEST_COINS = 120;

    /**
     * Maximum inventory capacity of a chest.
     * Reasonable storage limit for dungeon chests.
     */
    public static final int CHEST_INVENTORY_CAPACITY = 12;

    /**
     * Probability that a generated chest is locked (0.0 to 1.0).
     * Balanced to make locks meaningful but not overly frustrating.
     */
    public static final double CHEST_LOCK_PROBABILITY = 0.35; // 35%

    // ============================================================================================
    // MONSTER CONSTANTS
    // ============================================================================================

    /**
     * Minimum health points for randomly generated monsters.
     * Ensures monsters provide reasonable challenge.
     */
    public static final int MIN_MONSTER_HEALTH = 40;

    /**
     * Maximum health points for randomly generated monsters.
     * Balanced against player damage output for engaging combat.
     */
    public static final int MAX_MONSTER_HEALTH = 120;

    /**
     * Minimum initiative value for monsters.
     * Ensures monsters can act in turn-based combat.
     */
    public static final int MIN_MONSTER_INITIATIVE = 1;

    /**
     * Maximum initiative value for monsters.
     * Allows for varied turn order dynamics.
     */
    public static final int MAX_MONSTER_INITIATIVE = 25;

    /**
     * Minimum base damage dealt by monsters.
     * Ensures monsters pose a threat to players.
     */
    public static final int MIN_MONSTER_DAMAGE = 6;

    /**
     * Maximum base damage dealt by monsters.
     * Balanced against player health and armor.
     */
    public static final int MAX_MONSTER_DAMAGE = 22;

    /**
     * Minimum inventory capacity for monster loot.
     * Allows for monsters with no loot.
     */
    public static final int MIN_MONSTER_INVENTORY_SIZE = 0;

    /**
     * Maximum inventory capacity for monster loot.
     * Reasonable loot rewards without overwhelming drops.
     */
    public static final int MAX_MONSTER_INVENTORY_SIZE = 4;

    /**
     * Minimum coins dropped by defeated monsters.
     * Basic economic reward for combat.
     */
    public static final int MIN_MONSTER_COINS = 3;

    /**
     * Maximum coins dropped by defeated monsters.
     * Balanced economic reward for monster encounters.
     */
    public static final int MAX_MONSTER_COINS = 18;

    /**
     * Available monster names for random generation.
     * Classic fantasy monsters with varied characteristics.
     */
    public static final String[] MONSTER_NAMES = {
        "Goblin", "Orc", "Skeleton", "Zombie", "Giant Spider",
        "Dire Wolf", "Troll", "Bandit", "Dark Mage", "Minotaur"
    };

    /**
     * Monster race mappings corresponding to MONSTER_NAMES array.
     * Provides lore-appropriate racial classifications.
     */
    public static final String[] MONSTER_RACES = {
        "Goblinoid", "Orcish", "Undead", "Undead", "Arachnid",
        "Beast", "Giant", "Human", "Human", "Minotaur"
    };

    /**
     * Monster descriptions corresponding to MONSTER_NAMES array.
     * Provides atmospheric flavor text for each monster type.
     */
    public static final String[] MONSTER_DESCRIPTIONS = {
        "A small, green-skinned creature known for its cunning and mischief.",
        "A brutish, green-skinned warrior known for its strength and aggression.",
        "An animated skeleton, driven by dark magic and hatred for the living.",
        "A reanimated corpse, slow but relentless in its pursuit of living flesh.",
        "A large, hairy spider with venomous fangs, lurking in dark corners.",
        "A massive wolf with glowing eyes and razor-sharp claws.",
        "A towering humanoid with incredible strength and regenerative abilities.",
        "A desperate outlaw who preys on travelers and merchants.",
        "A corrupted spellcaster who wields forbidden magical arts.",
        "A bull-headed humanoid warrior with incredible physical prowess."
    };

    // ============================================================================================
    // TRAPS CONSTANTS
    // ============================================================================================
    /**
     * Available trap names for random generation.
     * Provides variety in trap types encountered by players.
     */
    public static final String[] TRAP_NAMES = { "Spike Pit", "Poison Dart", "Fire Trap", "Ice Trap", "Boulder Trap" };
    /**
     * Descriptions for each trap type.
     * Provides atmospheric flavor text for traps.
     */
    public static final String[] TRAP_DESCRIPTIONS = {
        "Hidden spikes emerge from the floor",
        "Poisonous darts shoot from the walls",
        "Flames burst from hidden vents",
        "Freezing mist fills the area",
        "A massive boulder rolls through"
    };

    /**
     * Trap effects based on type
     *
     */
    public static final EntityStatusEffect[] TRAP_EFFECTS = {
        EntityStatusEffect.NORMAL, EntityStatusEffect.POISONED, EntityStatusEffect.BURNING,
        EntityStatusEffect.FROZEN, EntityStatusEffect.STUNNED
    };

    /**
     * Minimum damage dealt by traps.
     * Ensures traps are a significant threat to players.
     */
    public static final int MIN_TRAP_DAMAGE = 5;
    /**
     * Maximum damage dealt by traps.
     * Balanced against player health and armor for fair challenge.
     */
    public static final int MAX_TRAP_DAMAGE = 30;

    // ============================================================================================
    // COMBAT BALANCE CONSTANTS
    // ============================================================================================

    /**
     * Percentage damage reduction applied to cursed monsters (0.0 to 1.0).
     * Curse effect makes monsters deal less damage.
     */
    public static final double CURSED_DAMAGE_MULTIPLIER = 0.85; // 15% reduction

    /**
     * Percentage damage increase for blessed entities (0.0 to 1.0).
     * Blessing effect enhances combat effectiveness.
     */
    public static final double BLESSED_DAMAGE_MULTIPLIER = 1.15; // 15% increase

    // ============================================================================================
    // WORLD GENERATION CONSTANTS
    // ============================================================================================

    /**
     * Maximum X coordinate for entity positioning in rooms.
     * Defines the horizontal bounds of room coordinates.
     */
    public static final int MAX_ROOM_X_COORDINATE = 100;

    /**
     * Maximum Y coordinate for entity positioning in rooms.
     * Defines the vertical bounds of room coordinates.
     */
    public static final int MAX_ROOM_Y_COORDINATE = 100;

    /**
     * Private constructor to prevent instantiation.
     * This is a utility class containing only constants.
     */
    private GameConstants() {
        throw new UnsupportedOperationException(
            "GameConstants is a utility class and should not be instantiated");
    }

    // ============================================================================================
    // PLAYER COMBAT SERVICE (SOME OF THESE ARE USED IN COMBAT BALANCE CONSTANTS)
    // ============================================================================================

    /**
     * Multiplier for the strength attribute to calculate damage.
     */
    public static final double STRENGTH_DAMAGE_MULTIPLIER = 0.1;

    /**
     * Base damage when no weapon is equipped.
     */
    public static final int BASE_UNARMED_DAMAGE = 5;

    /**
     * Cooldown for special abilities after use.
     */
    public static final int SPECIAL_ABILITY_COOLDOWN = 3;

    /**
     * Cooldown for ultimate abilities after use.
     */
    public static final int ULTIMATE_ABILITY_COOLDOWN = 10;

    // ============================================================================================
    // PLAYER TRADING SERVICE (SOME OF THESE ARE USED IN MERCHANT CONSTANTS)
    // ============================================================================================

    /**
     * Merchant's selling price multiplier (merchants sell at 100% value).
     */
    public static final double MERCHANT_SELL_PRICE_MULTIPLIER = 1.0;

    /**
     * Merchant's buying price multiplier (merchants buy at 60% of item value).
     */
    public static final double MERCHANT_BUY_PRICE_MULTIPLIER = 0.6;

    // ============================================================================================
    // DIALOGUE SERVICE
    // ============================================================================================

    /**
     * Array of possible merchant dialogues.
     * These dialogues are used to populate merchant conversations.
     */
    public static final String[] MERCHANT_DIALOGUES = {
        "Welcome to my shop, traveler! What can I get for you today?",
        "I've got the finest goods in all the land!",
        "Special prices for brave adventurers like yourself!",
        "Take a look around, I'm sure you'll find something useful.",
        "These items have served me well, they'll serve you better!",
        "Coins for goods, goods for coins - that's how business works!",
        "I've been expecting you... well, not YOU specifically, but someone.",
        "Fresh supplies just arrived from the capital!",
        "Quality guaranteed, or your money back!",
        "Don't let the competition fool you, I have the best prices!",
        "Every item tells a story... for the right price.",
        "Business has been slow lately, so I'll make you a deal!",
        "Ah, another customer! You look like someone with fine taste.",
        "Step right up! No need to be shy, everything here is for sale.",
        "I see you eyeing my wares - you've got a good eye for quality!",
        "Times are tough, but I always have what adventurers need.",
        "My grandfather started this business, and I keep the tradition alive!",
        "Between you and me, these are the best prices you'll find anywhere.",
        "Care to hear the story behind any of these items?",
        "I may look simple, but I know the value of everything I sell."
    };

    /**
     * Greeting dialogues for first encounters.
     */
    public static final String[] GREETING_DIALOGUES = {
        "Welcome to my shop, traveler! What can I get for you today?",
        "Ah, another customer! You look like someone with fine taste.",
        "Step right up! No need to be shy, everything here is for sale.",
        "I've been expecting you... well, not YOU specifically, but someone."
    };

    /**
     * Shop-focused dialogues.
     */
    public static final String[] SHOP_DIALOGUES = {
        "I've got the finest goods in all the land!",
        "Special prices for brave adventurers like yourself!",
        "Take a look around, I'm sure you'll find something useful.",
        "Fresh supplies just arrived from the capital!",
        "Quality guaranteed, or your money back!",
        "Business has been slow lately, so I'll make you a deal!"
    };

    /**
     * Storytelling dialogues.
     */
    public static final String[] STORY_DIALOGUES = {
        "These items have served me well, they'll serve you better!",
        "Every item tells a story... for the right price.",
        "My grandfather started this business, and I keep the tradition alive!",
        "Care to hear the story behind any of these items?"
    };

    // ============================================================================================
    // MONSTER SERVICE
    // ============================================================================================

    /**
     * Threshold percentage for monster escape attempts (10% of max health).
     */
    public static final double ESCAPE_HEALTH_THRESHOLD = 0.1;

    /**
     * Base probability of successful escape (1%).
     */
    public static final double BASE_ESCAPE_SUCCESS_RATE = 0.01;

    /**
     * Maximum escape probability (5%).
     */
    public static final double MAX_ESCAPE_PROBABILITY = 0.05;

    /**
     * Assumed maximum health for monsters.
     */
    public static final int ASSUMED_MAX_HEALTH = 100;

    /**
     * Desperation multiplier factor.
     */
    public static final int DESPERATION_FACTOR = 3;

    /**
     * Cursed escape chance multiplier.
     */
    public static final double CURSED_ESCAPE_MULTIPLIER = 0.3;

    /**
     * Poisoned escape chance multiplier.
     */
    public static final double POISONED_ESCAPE_MULTIPLIER = 1.2;

    /**
     * Burning escape chance multiplier.
     */
    public static final double BURNING_ESCAPE_MULTIPLIER = 1.1;

    // ============================================================================================
    // PLAYER PROGRESSION SERVICE
    // ============================================================================================

    /**
     * Amount of health gained per level up.
     */
    public static final int HEALTH_PER_LEVEL = 10;
    /**
     * Amount of mana gained per level up.
     */
    public static final int MANA_PER_LEVEL = 5;
    /**
     * Amount of strength gained per level up.
     */
    public static final int STRENGTH_PER_LEVEL = 2;
    /**
     * Amount of defense gained per level up.
     */
    public static final int DEFENSE_PER_LEVEL = 1;

    // Level requirements for ability unlocks
    /**
     * Level required to unlock the special ability.
     */
    public static final int SPECIAL_ABILITY_UNLOCK_LEVEL = 3;
    /**
     * Level required to unlock the ultimate ability.
     */
    public static final int ULTIMATE_ABILITY_UNLOCK_LEVEL = 10;

    /**
     * Maximum achievable player level.
     */
    public static final int MAX_LEVEL = 50;

    // Experience calculation constants
    /**
     * Base multiplier for experience points.
     */
    public static final int EXP_BASE_MULTIPLIER = 100;
    /**
     * Multiplier for monster damage to experience conversion.
     */
    public static final int MONSTER_EXP_MULTIPLIER = 10;
    /**
     * Level difference threshold for reduced experience.
     */
    public static final int LEVEL_DIFFERENCE_THRESHOLD = 5;
    /**
     * Minimum experience points awarded.
     */
    public static final int MINIMUM_EXPERIENCE = 10;

    // ============================================================================================
    // MERCHANT SERVICE
    // ============================================================================================

    /**
     * Minimum discount percentage.
     */
    public static final float MIN_DISCOUNT_PERCENTAGE = 0.05f; // 5%

    /**
     * Maximum discount percentage.
     */
    public static final float MAX_DISCOUNT_PERCENTAGE = 0.95f; // 95%

    /**
     * Special discount percentage for individual items.
     */
    public static final float SPECIAL_DISCOUNT_PERCENTAGE = 0.5f; // 50%

    // ============================================================================================
    // RANDOMIZER SERVICE
    // ============================================================================================

    /**
     * Weapon names by rarity. Each row corresponds to a rarity level.
     */
    public static final String[][] WEAPON_NAMES = {
        { "Iron Sword", "Steel Dagger", "Wooden Club", "Rusty Axe" }, // COMMON
        { "Fine Steel Blade", "Quality Mace", "Sharp Spear", "Balanced Hammer" }, // UNCOMMON
        { "Enchanted Blade", "Mystical Sword", "Runic Axe", "Silvered Mace" }, // RARE
        { "Flamebrand", "Frostbite", "Stormbreaker", "Soulrender" }, // EPIC
        { "Excalibur", "Durendal", "Gram", "Balmung" }, // LEGENDARY
        { "Worldender", "Godslayer", "Infinity Edge", "The Last Blade" } // UNIQUE
    };

    /**
     * Weapon descriptions by rarity. Each row corresponds to a rarity level.
     */
    public static final String[][] WEAPON_DESCRIPTIONS = {
        { "A basic iron sword.", "A simple steel dagger.", "A crude wooden club.", "A rusty old axe." },
        { "A finely crafted steel blade.", "A mace of decent quality.", "A sharp and balanced spear.", "A hammer with good balance." },
        { "A blade imbued with magic.", "A sword with mystical runes.", "An axe with runic engravings.", "A mace with a silver head." },
        { "A sword wreathed in flames.", "A blade cold as ice.", "A hammer that calls the storm.", "A sword that rends souls." },
        { "The legendary Excalibur.", "The fabled Durendal.", "The mythic Gram.", "The heroic Balmung." },
        { "A blade that ends worlds.", "A weapon for slaying gods.", "An edge without limit.", "The last blade ever forged." }
    };

    /**
     * Armor names by rarity. Each row corresponds to a rarity level.
     */
    public static final String[][] ARMOR_NAMES = {
        { "Leather Armor", "Padded Vest", "Iron Chainmail", "Studded Leather" },
        { "Reinforced Mail", "Quality Plate", "Steel Brigandine", "Hardened Leather" },
        { "Enchanted Plate", "Mystical Robes", "Runic Mail", "Blessed Armor" },
        { "Dragonscale Armor", "Phoenix Feather Cloak", "Titan Plate", "Voidmail" },
        { "Aegis of the Ancients", "Armor of Kings", "Divine Protection", "Immortal's Guard" },
        { "Worldshield", "Armor of Eternity", "The Absolute Defense", "Reality's Embrace" }
    };

    /**
     * Quest names categorized by objective type for varied quest generation.
     */
    public static final String[][] QUEST_NAMES = {
        // KILL_ENEMIES quests
        { "Goblin Extermination", "Clearing the Caves", "Monster Hunt", "The Culling" },
        // FIND_ITEM quests
        { "The Lost Artifact", "Treasure Hunt", "Sacred Relic Recovery", "The Missing Heirloom" },
        // EXPLORE_ROOM quests
        { "Mapping the Unknown", "Scout Mission", "Dungeon Survey", "Reconnaissance" },
        // DEFEAT_BOSS quests
        { "The Final Confrontation", "Legendary Challenge", "Boss Slayer", "Hero's Trial" }
    };

    /**
     * Quest descriptions categorized by objective type.
     */
    public static final String[][] QUEST_DESCRIPTIONS = {
        // KILL_ENEMIES descriptions - map-wide objectives
        {
            "Eliminate goblins throughout the dungeon to secure all areas.",
            "Clear out monster infestations across the entire map.",
            "Hunt down dangerous creatures roaming the dungeon levels.",
            "Reduce the monster population across all dungeon areas."
        },
        // FIND_ITEM descriptions - map-wide search
        {
            "Search the entire dungeon to locate a powerful artifact.",
            "Explore all areas to find hidden treasure.",
            "Recover a sacred relic lost somewhere in the dungeon.",
            "Find the family's lost heirloom hidden within the dungeon."
        },
        // EXPLORE_ROOM descriptions - map exploration
        {
            "Map all unexplored areas of the dungeon complex.",
            "Scout and explore different sections of the dungeon.",
            "Survey the complete dungeon layout and report findings.",
            "Explore multiple areas to gather intelligence on the dungeon."
        },
        // DEFEAT_BOSS descriptions - major threats
        {
            "Locate and defeat the dungeon's most dangerous inhabitant.",
            "Find and challenge the legendary creature ruling this dungeon.",
            "Hunt down and defeat the boss terrorizing the entire area.",
            "Complete the ultimate trial by defeating the dungeon master."
        }
    };

    /**
     * Special item names for FIND_ITEM quests.
     */
    public static final String[] SPECIAL_ITEMS = {
        "Ancient Tome", "Crystal Orb", "Golden Chalice", "Mystic Scroll",
        "Dragon Scale", "Phoenix Feather", "Star Fragment", "Moonstone"
    };

    /**
     * Armor descriptions by rarity. Each row corresponds to a rarity level.
     */
    public static final String[][] ARMOR_DESCRIPTIONS = {
        { "Basic leather protection.", "Simple padded clothing.", "Standard iron chainmail.", "Leather with metal studs." },
        { "Sturdy reinforced mail.", "Well-crafted plate armor.", "Flexible steel protection.", "Tough, hardened leather." },
        { "Magically enhanced armor.", "Robes woven with power.", "Mail inscribed with runes.", "Armor blessed by the divine." },
        { "Armor crafted from dragon scales.", "A cloak of phoenix feathers.", "Plate forged by titans.", "Mail from the void itself." },
        { "Divine protection from the gods.", "Armor worn by ancient kings.", "Protection blessed by deities.", "The guard of immortals." },
        { "Armor that shields from everything.", "Protection that lasts forever.", "The ultimate defensive gear.", "Armor woven from reality itself." }
    };

    /**
     * Ranged weapon names by rarity. Each row corresponds to a rarity level.
     */
    public static final String[][] RANGED_NAMES = {
        { "Short Bow", "Light Crossbow", "Hunting Bow", "Simple Sling" },
        { "Composite Bow", "Steel Crossbow", "Recurve Bow", "Heavy Crossbow" },
        { "Enchanted Bow", "Mystical Crossbow", "Elven Longbow", "Runic Shortbow" },
        { "Stormbow", "Voidshot", "Starfall Bow", "Dragonhunter" },
        { "Godslayer Bow", "Artemis' Gift", "The Eternal Bow", "Heaven's Arrow" },
        { "Reality Piercer", "The Final Shot", "Infinity Bow", "Worldbreaker Crossbow" }
    };

    /**
     * Ranged weapon descriptions by rarity. Each row corresponds to a rarity level.
     */
    public static final String[][] RANGED_DESCRIPTIONS = {
        { "A basic wooden bow.", "A simple mechanical crossbow.", "A bow used for hunting.", "A crude projectile weapon." },
        { "A well-made composite bow.", "A crossbow of fine steel.", "A curved bow for accuracy.", "A powerful crossbow." },
        { "A bow enhanced with magic.", "A crossbow humming with power.", "A bow crafted by elves.", "A bow inscribed with runes." },
        { "A bow that channels storms.", "A weapon that fires into the void.", "A bow that calls down stars.", "The bow that slays dragons." },
        { "A bow capable of slaying gods.", "The goddess of hunt's own bow.", "A bow that never misses.", "An arrow fired from heaven." },
        { "A bow that pierces reality itself.", "The last shot ever needed.", "A bow of infinite range.", "A crossbow that breaks worlds." }
    };

}