package service.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.GameConstants;
import datamodel.Monster;
import datamodel.Player;
import datamodel.PlayerClass;
import datamodel.enums.EntityStatusEffect;
import lombok.NonNull;
import service.DeadEntityException;
import service.UnableToAttackException;
import service.impl.PlayerServiceImpl;

/**
 * Utility class for managing player combat actions.
 */
public class PlayerCombatUtility {

    /**
     * Logger for the PlayerCombatUtility class.
     */
    private static final Logger LOGGER = LogManager.getLogger(PlayerCombatUtility.class);

    private PlayerCombatUtility() {
    }

    /**
     * Attacks a monster with a melee weapon.
     *
     * @param target   the monster to attack
     * @param attacker the attacking player
     * @return true if attack succeeds, false if player is incapacitated
     * @throws DeadEntityException if player is dead
     */
    public static boolean attack(@NonNull Monster target, @NonNull Player attacker) throws DeadEntityException {
        try {
            PlayerServiceImpl.getInstance().attack(target, attacker);
            return true;
        } catch (UnableToAttackException e) {
            LOGGER.warn("Attack failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Attacks a monster with a ranged weapon.
     *
     * @param target   the monster to attack
     * @param attacker the attacking player
     * @return true if attack succeeds, false if player is incapacitated
     * @throws DeadEntityException if player is dead
     */
    public static boolean attackWithRangedWeapon(@NonNull Monster target, @NonNull Player attacker)
            throws DeadEntityException {
        return PlayerServiceImpl.attackWithRangedWeapon(target, attacker);
    }

    /**
     * Uses the player's special ability.
     *
     * @param player the player using the ability
     * @return true if ability was used successfully
     */
    public static boolean useSpecialAbility(@NonNull Player player) {
        if (player.getHealth() <= 0) {
            LOGGER.warn("Player {} is dead and cannot use special ability.", player.getName());
            return false;
        }

        PlayerClass playerClass = player.getPlayerClass();
        if (playerClass == null) {
            LOGGER.warn("Player {} has no class defined.", player.getName());
            return false;
        }

        if (playerClass.getSpecialAbility() == null) {
            LOGGER.warn("Player {} has no special ability available.", player.getName());
            return false;
        }

        boolean success = playerClass.getSpecialAbility().activate(player);
        if (success) {
            playerClass.setSpecialAbilityCooldown(GameConstants.SPECIAL_ABILITY_COOLDOWN);
            LOGGER.info("Player {} used special ability successfully.", player.getName());
        } else {
            LOGGER.warn("Player {} failed to use special ability.", player.getName());
        }
        return success;
    }

    /**
     * Uses the player's ultimate ability.
     *
     * @param player the player using the ability
     * @return true if ability was used successfully
     */
    public static boolean useUltimateAbility(@NonNull Player player) {
        if (player.getHealth() <= 0 || !PlayerProgressionUtility.canUseUltimateAbility(player)) {
            if (player.getHealth() > 0) {
                LOGGER.warn("Player {} cannot use ultimate ability (requirements not met).", player.getName());
            } else {
                LOGGER.warn("Player {} is dead and cannot use ultimate ability.", player.getName());
            }
            return false;
        }

        if (player.getStatusEffect() == EntityStatusEffect.STUNNED) {
            LOGGER.warn("Player {} is stunned and cannot use ultimate ability.", player.getName());
            return false;
        }

        PlayerClass playerClass = player.getPlayerClass();
        if (playerClass == null) {
            LOGGER.warn("Player {} has no class defined.", player.getName());
            return false;
        }

        if (playerClass.getUltimateAbility() == null) {
            LOGGER.warn("Player {} has no ultimate ability available.", player.getName());
            return false;
        }

        boolean success = playerClass.getUltimateAbility().activate(player);
        if (success) {
            playerClass.setUltimateAbilityCooldown(GameConstants.ULTIMATE_ABILITY_COOLDOWN);
            LOGGER.info("Player {} used ultimate ability successfully.", player.getName());
        } else {
            LOGGER.warn("Player {} failed to use ultimate ability.", player.getName());
        }

        return success;
    }

    /**
     * Inspects a monster to reveal its statistics.
     *
     * @param monster The monster to inspect.
     * @return true if the inspection was performed.
     */
    public static boolean inspect(@NonNull Monster monster) {
        String inspection = String.format(
                "=== MONSTER INSPECTION ===\n" +
                        "Name: %s\nRace: %s\nHealth: %d\nDamage: %d\n" +
                        "Initiative: %d\nStatus: %s\nDescription: %s\n" +
                        "Items: %d\nCoins: %d\n==========================",
                monster.getName(), monster.getRace(), monster.getHealth(),
                monster.getDamage(), monster.getInitiative(), monster.getStatusEffect(),
                monster.getDescription(),
                monster.getInventory() != null ? monster.getInventory().getItems().size() : 0,
                monster.getInventory() != null ? monster.getInventory().getCoins() : 0);

        LOGGER.info("Monster inspection:\n{}", inspection);
        return true;
    }
    // HELPER METHODS

}