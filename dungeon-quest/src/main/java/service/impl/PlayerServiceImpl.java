package service.impl;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.ConsumableItem;
import datamodel.Entity;
import datamodel.GameConstants;
import datamodel.Item;
import datamodel.Merchant;
import datamodel.Monster;
import datamodel.Player;
import datamodel.PlayerClass;
import datamodel.RangedWeapon;
import datamodel.Room;
import datamodel.Spell;
import datamodel.Weapon;
import datamodel.enums.EntityStatusEffect;
import lombok.NonNull;
import service.AbstractEntityService;
import service.DeadEntityException;
import service.ICombatService;
import service.ItemService;
import service.MaxLevelException;
import service.NotEnoughExperienceException;
import service.UnableToAttackException;
import service.utils.CombatServiceUtility;
import service.utils.PlayerCombatUtility;
import service.utils.PlayerEquipUtility;
import service.utils.PlayerProgressionUtility;
import service.utils.PlayerSpellUtility;
import service.utils.PlayerTradingUtility;

/**
 * Centralized service for all player-related operations.
 * Provides static methods for combat, progression, trading, magic, equipment,
 * and dialogue.
 *
 */
public class PlayerServiceImpl extends AbstractEntityService implements ICombatService<Monster, Player> {

    /**
     * Private constructor for singleton pattern.
     */
    private PlayerServiceImpl() {
    }

    /**
     * Logger for this class.
     */
    private static final Logger LOGGER = LogManager.getLogger(PlayerServiceImpl.class);

    /**
     * Singleton instance.
     */
    private static PlayerServiceImpl instance = new PlayerServiceImpl();

    /**
     * Returns the singleton instance of PlayerService.
     *
     * @return the singleton instance
     */
    public static PlayerServiceImpl getInstance() {
        instance = (instance != null) ? instance : new PlayerServiceImpl();
        return instance;
    }

    @Override
    public void revive(@NonNull Entity entity) {
        reviveTo(entity, GameConstants.MAX_PLAYER_HEALTH);
    }

    /**
     * Performs a melee attack from player to monster.
     * Calculates damage based on weapon, strength, class, and status effects.
     *
     * @param subject  the monster being attacked
     * @param attacker the player performing the attack
     * @throws DeadEntityException     if the attacker is dead
     * @throws UnableToAttackException if the attacker is stunned
     */
    @Override
    public void attack(@NonNull Monster subject, @NonNull Player attacker)
            throws DeadEntityException, UnableToAttackException {
        if (isDead(attacker)) {
            LOGGER.error("The attacker {} is dead and it can't attack", attacker.getName());
            throw new DeadEntityException("Attacker " + attacker.getName() + " is dead, it can't attack");
        }

        if (attacker.getStatusEffect() == EntityStatusEffect.STUNNED) {
            LOGGER.error("The attacker {} is stunned and it can't attack", attacker.getName());
            throw new UnableToAttackException("Attacker " + attacker.getName() + " is stunned, it can't attack");
        }

        int damage = calculateDamage(subject, attacker);
        try {
            CombatServiceUtility.applyDamage(subject, damage);
        } catch (DeadEntityException ignored) {
        }
        if (isDead(subject)) {
            handleMonsterDefeat(subject, attacker);
        }

    }

    /**
     * Throws an item at a monster as an attack.
     * Damage is based on item rarity and class bonuses. The item is consumed.
     *
     * @param item     the item to throw
     * @param subject  the monster being attacked
     * @param attacker the player throwing the item
     * @throws DeadEntityException     if the attacker is dead
     * @throws UnableToAttackException if the attacker is stunned or lacks the item
     */
    @Override
    public void throwItem(@NonNull Item item, @NonNull Monster subject, @NonNull Player attacker)
            throws DeadEntityException, UnableToAttackException {

        if (isDead(attacker)) {
            LOGGER.error("The Player {} is dead and it can't attack", attacker.getName());
            throw new DeadEntityException("Attacker " + attacker.getName() + " is dead, it can't attack");
        }

        if (attacker.getStatusEffect() == EntityStatusEffect.STUNNED) {
            LOGGER.error("The attacker {} is stunned and it can't attack", attacker.getName());
            throw new UnableToAttackException("Attacker " + attacker.getName() + " is stunned, it can't attack");
        }

        if (!InventoryService.contains(attacker.getInventory(), item)) {
            LOGGER.error("The attacker {} Doesn't have that item!", attacker.getName());
            throw new UnableToAttackException("Attacker " + attacker.getName() + " Doesn't have that item ");
        }

        int finalDamage = getClassDamageBonus(attacker.getPlayerClass());
        finalDamage *= item.getRarity().getRarityMultiplier();

        try {
            CombatServiceUtility.applyDamage(subject, finalDamage);
        } catch (DeadEntityException ignored) {
        }
        InventoryService.removeItem(attacker.getInventory(), item);
        if (isDead(subject)) {
            LOGGER.info("{} has been killed by {} using item {}", subject.getName(), attacker.getName(),
                    item.getName());
            handleMonsterDefeat(subject, attacker);
        }
    }

    /**
     * Calculates total damage dealt by a player to a monster.
     * Includes weapon damage, strength bonus, class bonus, and status effects.
     *
     * @param subject  the monster being attacked
     * @param attacker the player dealing damage
     * @return the total calculated damage (minimum 0)
     */
    @Override
    public Integer calculateDamage(@NonNull Monster subject, @NonNull Player attacker) {
        int finalDamage = (attacker.getWeapon() != null) ? attacker.getWeapon().getDamage()
                : GameConstants.BASE_UNARMED_DAMAGE;

        int damageFromStrengthBonus = (int) (attacker.getStrength() * GameConstants.STRENGTH_DAMAGE_MULTIPLIER);
        finalDamage += damageFromStrengthBonus;
        finalDamage += getClassDamageBonus(attacker.getPlayerClass());

        finalDamage *= (attacker.getStatusEffect() == EntityStatusEffect.CURSED)
                ? GameConstants.CURSED_DAMAGE_MULTIPLIER
                : 1;

        return Math.max(0, finalDamage);
    }

    /**
     * Returns damage bonus for each player class.
     * Warriors: 5, Paladins: 4, Rogues: 3, Mages/Clerics: 1, Others: 0.
     *
     * @param playerClass the player's class
     * @return the damage bonus for the class
     */
    public static int getClassDamageBonus(@NonNull final PlayerClass playerClass) {
        return switch (playerClass.getName().toUpperCase()) {
            case "WARRIOR" -> 5;
            case "PALADIN" -> 4;
            case "ROGUE" -> 3;
            case "MAGE", "CLERIC" -> 1;
            default -> 0;
        };
    }

    /**
     * Handles monster defeat consequences: awards experience and transfers coins.
     * Note: Only handles coins automatically; item transfers need separate
     * handling.
     *
     * @param defeatedMonster the defeated monster
     * @param winner          the victorious player
     */
    public static void handleMonsterDefeat(@NonNull Monster defeatedMonster, @NonNull Player winner) {
        int experience = PlayerProgressionUtility.calculateMonsterExperience(defeatedMonster, winner);
        PlayerProgressionUtility.gainExperience(winner, experience);

        if (defeatedMonster.getInventory() != null && !defeatedMonster.getInventory().getItems().isEmpty()) {
            int currentCoins = winner.getInventory().getCoins();
            int monsterCoins = defeatedMonster.getInventory().getCoins();
            winner.getInventory().setCoins(currentCoins + monsterCoins);
        }
    }

    /**
     * Performs ranged attack with equipped ranged weapon.
     * Handles reloading: if weapon needs reload, turn is used for reloading.
     *
     * @param target   the monster being attacked
     * @param attacker the player performing the attack
     * @return true if attack performed, false if reloading or unable to attack
     * @throws DeadEntityException if the player is dead
     */
    public static boolean attackWithRangedWeapon(@NonNull Monster target, @NonNull Player attacker)
            throws DeadEntityException {
        if (attacker.getHealth() <= 0) {
            throw new DeadEntityException("Player " + attacker.getName() + " is dead and cannot attack.");
        }

        RangedWeapon rangedWeapon = attacker.getRangedWeapon();
        if (rangedWeapon == null) {
            LOGGER.warn("Can't attack without any equipped ranged weapon.");
            return false;
        }

        if (!rangedWeapon.isReloaded()) {
            ItemService.reload(rangedWeapon);
            return false;
        }

        if (isPlayerStunned(attacker)) {
            LOGGER.warn("Player {} is stunned, cannot attack.", attacker.getName());
            return false;
        }

        int baseDamage = rangedWeapon.getDamage();
        baseDamage += getClassDamageBonus(attacker.getPlayerClass());
        int totalDamage = applyDamageStatusEffect(attacker, baseDamage);
        int finalDamage = Math.max(0, totalDamage);

        try {
            CombatServiceUtility.applyDamage(target, finalDamage);
        } catch (DeadEntityException ignored) {
        }
        rangedWeapon.setReloaded(false);
        LOGGER.info("Player {} dealt {} ranged damage to {}", attacker.getName(), finalDamage, target.getName());
        if (isDead(target)) {
            LOGGER.info("{} has been killed by {} using ranged weapon", target.getName(), attacker.getName());
            handleMonsterDefeat(target, attacker);
        }

        return true;
    }

    /**
     * Performs a melee attack against a monster using the PlayerCombatUtility.
     * This method is an alternative to the ICombatService attack method.
     *
     * @param target   The monster being attacked.
     * @param attacker The player performing the attack.
     * @return true if the attack was performed, false otherwise.
     * @throws DeadEntityException if the player is dead.
     */
    public static boolean meleeAttack(@NonNull Monster target, @NonNull Player attacker) throws DeadEntityException {
        return PlayerCombatUtility.attack(target, attacker);
    }

    /**
     * Performs a ranged attack using the PlayerCombatUtility.
     * This is an alternative implementation to the one above.
     *
     * @param target   The monster being attacked.
     * @param attacker The player performing the attack.
     * @return true if the attack was performed, false otherwise.
     * @throws DeadEntityException if the player is dead.
     */
    public static boolean rangedAttackUtility(@NonNull Monster target, @NonNull Player attacker)
            throws DeadEntityException {
        return PlayerCombatUtility.attackWithRangedWeapon(target, attacker);
    }

    /**
     * Uses the player's special ability using PlayerCombatUtility.
     * This is an alternative implementation that may have different logic.
     *
     * @param player The player using the special ability.
     * @return true if the ability was used, false otherwise.
     */
    public static boolean useSpecialAbilityUtility(@NonNull Player player) {
        return PlayerCombatUtility.useSpecialAbility(player);
    }

    /**
     * Uses the player's ultimate ability using PlayerCombatUtility.
     * This is an alternative implementation that may have different logic.
     *
     * @param player The player using the ultimate ability.
     * @return true if the ability was used, false otherwise.
     */
    public static boolean useUltimateAbilityUtility(@NonNull Player player) {
        return PlayerCombatUtility.useUltimateAbility(player);
    }

    // SPECIAL/ULTIMATE ABILITY SERVICE

    /**
     * Activates the player's special ability based on their class.
     * Checks prerequisites: alive, not stunned, ability available, cooldown
     * expired.
     *
     * @param player the player using the special ability
     * @throws DeadEntityException     if the player is dead
     * @throws UnableToAttackException if ability cannot be used
     */
    public static void useSpecialAbility(@NonNull Player player) throws DeadEntityException {
        if (isDead(player)) {
            LOGGER.error("Player {} is dead, you can't use the special ability.", player.getName());
            throw new DeadEntityException("Player " + player.getName() + " is dead, you can't use special ability");
        }

        if (!PlayerProgressionUtility.canUseSpecialAbility(player)) {
            LOGGER.error("Player {} you can't use the special ability.", player.getName());
            throw new UnableToAttackException("Player can't use special ability ");
        }

        if (player.getStatusEffect() == EntityStatusEffect.STUNNED) {
            LOGGER.error("Player {} you can't use the special ability, he's stunned! for {} turns", player.getName(),
                    player.getStatusEffectDuration());
            throw new UnableToAttackException(
                    "Player" + player.getName() + " can't use special ability because he's stunned");
        }

        PlayerClass playerClass = player.getPlayerClass();
        if (playerClass.getSpecialAbility() == null) {
            throw new NullPointerException(
                    "The player " + player.getName() + " doesn't have any special ability, it's set to null");
        }

        boolean success = playerClass.getSpecialAbility().activate(player);
        if (!success) {
            LOGGER.error("Something went wrong with the ability, you didn't respect his conditions!");
            throw new UnableToAttackException("Didn't respect the condition of the ability!");
        }

        playerClass.setSpecialAbilityCooldown(GameConstants.SPECIAL_ABILITY_COOLDOWN);
    }

    /**
     * Activates the player's ultimate ability based on their class.
     * Checks prerequisites: alive, not stunned, ability available, cooldown
     * expired.
     *
     * @param player the player using the ultimate ability
     * @throws DeadEntityException     if the player is dead
     * @throws UnableToAttackException if ability cannot be used
     */
    public static void useUltimateAbility(@NonNull Player player) throws DeadEntityException, UnableToAttackException {

        if (isDead(player)) {
            LOGGER.error("Player {} is dead, you can't use the ultimate ability.", player.getName());
            throw new DeadEntityException("Player " + player.getName() + " is dead, you can't use special ability");
        }

        if (!PlayerProgressionUtility.canUseUltimateAbility(player)) {
            LOGGER.error("Player {} you can't use the ultimate ability.", player.getName());
            throw new UnableToAttackException("Player can't use ultimate ability ");
        }

        if (player.getStatusEffect() == EntityStatusEffect.STUNNED) {
            LOGGER.error("Player {} you can't use the ultimate ability, he's stunned! for {} turns", player.getName(),
                    player.getStatusEffectDuration());
            throw new UnableToAttackException(
                    "Player" + player.getName() + " can't use ultimate ability because he's stunned");
        }

        PlayerClass playerClass = player.getPlayerClass();
        if (playerClass.getUltimateAbility() == null) {
            throw new NullPointerException(
                    "The player " + player.getName() + "doesn't have any ability, it's set to null");
        }

        boolean success = playerClass.getUltimateAbility().activate(player);
        if (!success) {
            LOGGER.error("Something went wrong with the ability, you didn't respect his conditions!");
            throw new UnableToAttackException("Didn't respect the condition of the ability!");
        }

        playerClass.setUltimateAbilityCooldown(GameConstants.ULTIMATE_ABILITY_COOLDOWN);
    }

    /**
     * Inspects a monster to reveal its statistics.
     *
     * @param monster The monster to inspect.
     * @return true if the inspection was performed.
     */
    public static boolean inspect(@NonNull Monster monster) {
        return PlayerCombatUtility.inspect(monster);
    }

    // HELPER METHODS

    /**
     * Applies damage modifiers based on player's status effects.
     * Blessed players deal increased damage, cursed players deal reduced damage.
     *
     * @param player     the player whose status effects to apply
     * @param baseDamage the base damage before modifiers
     * @return the modified damage after applying status effects
     */
    public static int applyDamageStatusEffect(@NonNull Player player, int baseDamage) {
        return switch (player.getStatusEffect()) {
            case BLESSED ->
                (int) (baseDamage * GameConstants.BLESSED_DAMAGE_MULTIPLIER);
            case CURSED ->
                (int) (baseDamage * GameConstants.CURSED_DAMAGE_MULTIPLIER);
            default ->
                baseDamage;
        };
    }

    // PROGRESSION UTILITY

    /**
     * Awards experience points to the player and handles level-ups automatically.
     *
     * @param player the player to award experience to
     * @param amount the amount of experience points to award
     * @return true if experience was successfully awarded, false otherwise
     */
    public static boolean gainExperience(@NonNull Player player, @NonNull Integer amount) {
        return PlayerProgressionUtility.gainExperience(player, amount);
    }

    /**
     * Advances the player to the next level if they have sufficient experience.
     *
     * @param player the player to level up
     * @throws MaxLevelException            if the player is already at max level
     * @throws NotEnoughExperienceException if player has insufficient experience
     */
    public static void levelUp(@NonNull Player player) throws MaxLevelException, NotEnoughExperienceException {
        PlayerProgressionUtility.levelUp(player);
    }

    /**
     * Unlocks the special ability for the specified player if they have reached
     * the required level.
     *
     * @param player the player whose special ability should be unlocked
     */
    public static void unlockSpecialAbility(@NonNull Player player) {
        PlayerProgressionUtility.unlockSpecialAbility(player);
    }

    /**
     * Unlocks the ultimate ability for the specified player if they have
     * reached the required level.
     *
     * @param player the player whose ultimate ability should be unlocked
     */
    public static void unlockUltimateAbility(@NonNull Player player) {
        PlayerProgressionUtility.unlockUltimateAbility(player);
    }

    /**
     * Gets experience required for player to reach next level.
     *
     * @param player the player to calculate experience for
     * @return experience needed for next level
     */
    public static Integer getRequiredExperience(@NonNull Player player) {
        return PlayerProgressionUtility.getRequiredExperience(player);
    }

    /**
     * Calculates experience to award for defeating a monster.
     *
     * @param monster the defeated monster
     * @param player  the player who defeated the monster
     * @return the calculated experience points
     */
    public static int calculateMonsterExperience(@NonNull Monster monster, @NonNull Player player) {
        return PlayerProgressionUtility.calculateMonsterExperience(monster, player);
    }

    /**
     * Checks if the player can currently use their special ability.
     *
     * @param player the player to check
     * @return true if the special ability is available for use
     */
    public static boolean canUseSpecialAbility(@NonNull Player player) {
        return PlayerProgressionUtility.canUseSpecialAbility(player);
    }

    /**
     * Checks if the player can currently use their ultimate ability.
     *
     * @param player the player to check
     * @return true if the ultimate ability is available for use
     */
    public static boolean canUseUltimateAbility(@NonNull Player player) {
        return PlayerProgressionUtility.canUseUltimateAbility(player);
    }

    /**
     * Gets player's progression status as formatted string.
     *
     * @param player the player to get progression info for
     * @return formatted string with level, experience, and abilities status
     */
    public static String getProgressionInfo(@NonNull Player player) {
        return PlayerProgressionUtility.getProgressionInfo(player);
    }

    // TRADING UTILITY

    /**
     * Allows a player to buy an item from a merchant's shop.
     *
     * @param itemName the name of the item to buy
     * @param seller   the merchant selling the item
     * @param buyer    the player buying the item
     * @return true if the transaction was successful, false otherwise
     */
    public static boolean buyItem(@NonNull String itemName, @NonNull Merchant seller, @NonNull Player buyer) {
        return PlayerTradingUtility.buyItem(itemName, seller, buyer);
    }

    /**
     * Allows a player to sell an item to a merchant.
     *
     * @param itemName the name of the item to sell
     * @param buyer    the merchant buying the item
     * @param seller   the player selling the item
     * @return true if the transaction was successful, false otherwise
     */
    public static boolean sellItem(@NonNull String itemName, @NonNull Merchant buyer, @NonNull Player seller) {
        return PlayerTradingUtility.sellItem(itemName, buyer, seller);
    }

    /**
     * Initiates dialogue interaction between player and merchant.
     *
     * @param merchant the merchant to talk to
     * @param player   the player initiating dialogue
     * @return true if dialogue interaction was successful, false otherwise
     */
    public static boolean talkTo(@NonNull Merchant merchant, @NonNull Player player) {
        return PlayerTradingUtility.talkTo(merchant, player);
    }

    /**
     * Gets a list of items that the player can afford from the merchant's shop.
     *
     * @param merchant the merchant whose items to check
     * @param player   the player checking affordability
     * @return list of affordable items, empty list if none or error
     */
    public static List<Item> getAffordableItems(@NonNull Merchant merchant, @NonNull Player player) {
        return PlayerTradingUtility.getAffordableItems(merchant, player);
    }

    // MAGIC UTILITY
    /**
     * Casts a spell from the player to the target entity.
     *
     * @param spell  The spell to be cast.
     * @param caster The player casting the spell.
     * @param target The target entity of the spell.
     * @throws DeadEntityException if the caster is dead.
     */
    public static void castSpell(@NonNull Spell spell, @NonNull Player caster, @NonNull Player target)
            throws DeadEntityException {
        PlayerSpellUtility.castSpell(spell, caster, target);
    }

    /**
     * Allows a player to learn a new spell.
     *
     * @param spell  The spell to be learned.
     * @param player The player learning the spell.
     * @return true if the spell was successfully learned, false if the player
     *         already knows the spell.
     */
    public static boolean learnSpell(@NonNull Spell spell, @NonNull Player player) {
        return PlayerSpellUtility.learnSpell(spell, player);
    }

    /**
     * Restores mana to a player.
     *
     * @param player     The player whose mana is being restored.
     * @param manaAmount The amount of mana to restore.
     * @throws DeadEntityException if the player is dead and cannot have mana
     *                             restored
     */
    public static void restoreMana(@NonNull Player player, int manaAmount) throws DeadEntityException {
        PlayerSpellUtility.restoreMana(player, manaAmount);
    }

    // EQUIPMENT UTILITY

    /**
     * Equips a melee weapon to the player.
     *
     * @param weapon the melee weapon to be equipped
     * @param player the player equipping the weapon
     * @return true if successful, false otherwise
     */
    public static boolean equipWeapon(@NonNull Weapon weapon, @NonNull Player player) {
        return PlayerEquipUtility.equipWeapon(weapon, player);
    }

    /**
     * Equips a ranged weapon to the player.
     *
     * @param weapon the ranged weapon to be equipped
     * @param player the player equipping the weapon
     * @return true if successful, false otherwise
     */
    public static boolean equipRangedWeapon(@NonNull RangedWeapon weapon, @NonNull Player player) {
        return PlayerEquipUtility.equipRangedWeapon(weapon, player);
    }

    /**
     * Unequips all weapons from the player.
     *
     * @param player the player
     * @return true if successful, false otherwise
     */
    public static boolean unequipAllWeapons(@NonNull Player player) {
        return PlayerEquipUtility.unequipAll(player);
    }

    /**
     * Gets all equipped items for the player.
     *
     * @param player the player to be inspected
     * @return a list of equipped items
     */
    public static List<Item> getEquippedItems(@NonNull Player player) {
        return PlayerEquipUtility.getEquippedItems(player);
    }

    // DIALOGUE UTILITY

    /**
     * Gets a random dialogue from a merchant.
     * This is a convenience method that can be used when the player interacts with
     * merchants.
     *
     * @param merchant the merchant whose dialogue is requested
     * @return a random dialogue string
     */
    public static String getMerchantDialogue(@NonNull Merchant merchant) {
        return DialogueService.talkTo(merchant);
    }

    /**
     * Gets all dialogues from a merchant.
     * This is a convenience method for accessing merchant dialogue collections.
     *
     * @param merchant the merchant whose dialogues are requested
     * @return a set of all dialogues
     */
    public static Set<String> getMerchantDialogues(@NonNull Merchant merchant) {
        return DialogueService.getDialogues(merchant);
    }

    /**
     * Gets a specific type of dialogue from a merchant.
     * This is a convenience method for getting typed dialogues.
     *
     * @param merchant     the merchant whose dialogue is requested
     * @param dialogueType the type of dialogue (e.g., "greeting", "shop", "story")
     * @return a dialogue string of the specified type
     */
    public static String getMerchantDialogueByType(@NonNull Merchant merchant, @NonNull String dialogueType) {
        return DialogueService.getDialogueByType(merchant, dialogueType);
    }

    /**
     * Centralized method for using consumable items.
     * Replaces the duplicate logic in TurnService.executeItemUsage().
     *
     * @param item   The item to use
     * @param player The player using the item
     * @return true if the item was used successfully, false otherwise
     */
    public static boolean useItem(@NonNull Item item, @NonNull Player player) {
        // Only handle consumables here; equipment handled elsewhere
        if (!ItemService.isConsumable(item)) {
            return false; // Not a consumable
        }

        ConsumableItem consumableItem = (ConsumableItem) item;

        // Lazy-load effect if missing
        if (consumableItem.getEffect() == null) {
            service.ItemService.loadConsumableEffectFor(consumableItem);
        }

        // Cannot be consumed (no remaining uses)
        if (!ItemService.canBeConsumed(consumableItem)) {
            return false;
        }

        boolean success;
        try {
            success = consumableItem.getEffect().use(player);
        } catch (Exception e) {
            return false; // Effect failed
        }

        if (success) {
            // Decrement remaining uses and remove if depleted
            Integer uses = consumableItem.getRemainingUses();
            if (uses != null) {
                consumableItem.setRemainingUses(uses - 1);
                if (consumableItem.getRemainingUses() != null && consumableItem.getRemainingUses() <= 0) {
                    try {
                        InventoryService.removeItem(player.getInventory(), item);
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return success;
    }

    // UTILITY METHODS

    /**
     * Checks if the player is stunned.
     *
     * @param player The player to check.
     * @return true if the player is stunned, false otherwise.
     */
    public static boolean isPlayerStunned(@NonNull Player player) {
        EntityStatusEffect status = player.getStatusEffect();
        return status == EntityStatusEffect.STUNNED;
    }

    /**
     * Attempts to flee from combat.
     * Considers initiative and provides a success chance based on initiative
     * difference.
     *
     * @param player      The player attempting to flee.
     * @param currentRoom The room where the combat is taking place.
     * @return true if the flee attempt was successful, false otherwise.
     */
    public static boolean attemptFlee(@NonNull Player player, @NonNull Room currentRoom) {
        List<Monster> monsters = RoomService.getAliveEntities(currentRoom).stream()
                .filter(e -> e instanceof Monster)
                .map(e -> (Monster) e)
                .collect(Collectors.toList());
        if (monsters.isEmpty()) {
            return true; // nothing to flee from
        }
        // Dynamic chance based on initiative comparison (fallback to 50%).
        double avgMonsterInit = monsters.stream().mapToInt(Monster::getInitiative).average().orElse(0);
        double playerInit = player.getInitiative();
        double base = 0.50 + (playerInit - avgMonsterInit) * 0.03; // 3% per initiative difference
        base = Math.max(0.15, Math.min(0.90, base));
        return Math.random() < base;
    }
}
