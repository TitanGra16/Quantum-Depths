package service.utils;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.Item;
import datamodel.Player;
import datamodel.RangedWeapon;
import datamodel.Weapon;
import lombok.NonNull;
import service.AbstractEntityService;
import service.DeadEntityException;

/**
 * Class that handles the equipment for player.
 * Provides utility methods for equipping and unequipping items.
 */
public class PlayerEquipUtility {

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private PlayerEquipUtility() {
        // Utility class should not be instantiated
    }

    /**
     * Logger for the PlayerEquipUtility
     */
    private static final Logger LOGGER = LogManager.getLogger(PlayerEquipUtility.class);

    /**
     * Checks if a player is dead and logs an appropriate warning message.
     *
     * @param player the player to check
     * @param action the action that cannot be performed (e.g., "equip a weapon",
     *               "trade")
     * @return true if the player is dead, false if alive
     */
    private static boolean checkPlayerDead(@NonNull Player player, @NonNull String action) {
        if (AbstractEntityService.isDead(player)) {
            LOGGER.warn("Player {} is dead and cannot {}.", player.getName(), action);
            return true;
        }
        return false;
    }

    /**
     * Generic helper method to check if a player is dead and log an appropriate
     * message.
     * This method can be used by other utility classes to avoid code duplication.
     *
     * @param player the player to check
     * @param action the action that cannot be performed (e.g., "equip a weapon",
     *               "trade", "cast spells")
     * @param logger the logger to use for the warning message
     * @return true if the player is dead, false if alive
     */
    public static boolean isPlayerDeadWithLogging(@NonNull Player player, @NonNull String action,
            @NonNull Logger logger) {
        if (AbstractEntityService.isDead(player)) {
            logger.warn("Player {} is dead and cannot {}.", player.getName(), action);
            return true;
        }
        return false;
    }

    /**
     * Generic helper method to check if a player is dead, log an appropriate
     * message, and throw an exception.
     * This method can be used by other utility classes when they need to throw a
     * DeadEntityException.
     *
     * @param player the player to check
     * @param action the action that cannot be performed (e.g., "restore mana",
     *               "cast spells")
     * @param logger the logger to use for the warning message
     * @throws DeadEntityException if the player is dead
     */
    public static void checkPlayerDeadWithException(@NonNull Player player, @NonNull String action,
            @NonNull Logger logger) throws DeadEntityException {
        if (AbstractEntityService.isDead(player)) {
            logger.warn("Player {} is dead and cannot {}.", player.getName(), action);
            throw new DeadEntityException("Player " + player.getName() + " is dead, you can't " + action);
        }
    }

    /**
     * Equips a melee weapon
     *
     * @param weapon the melee weapon to be equipped
     * @param player the player equipping the weapon
     * @return true if successfull, false otherwise
     */
    public static boolean equipWeapon(@NonNull Weapon weapon, @NonNull Player player) {
        if (checkPlayerDead(player, "equip a weapon")) {
            return false;
        }
        player.setWeapon(weapon);
        LOGGER.info("Player {} equipped weapon {}.", player.getName(), weapon.getName());
        return true;
    }

    /**
     * Equips a ranged weapon
     *
     * @param weapon the ranged weapon to be equipped
     * @param player the player equipping the weapon
     * @return true if successfull, false otherwise
     */
    public static boolean equipRangedWeapon(@NonNull RangedWeapon weapon, @NonNull Player player) {
        if (checkPlayerDead(player, "equip a ranged weapon")) {
            return false;
        }
        player.setRangedWeapon(weapon);
        LOGGER.info("Player {} equipped ranged weapon {}.", player.getName(), weapon.getName());
        return true;
    }

    /**
     * Unequip all weapons
     *
     * @param player the player
     * @return true if successfull, false otherwise
     */
    public static boolean unequipAll(Player player) {
        if (checkPlayerDead(player, "unequip weapons")) {
            return false;
        }
        if (player.getWeapon() != null) {
            player.setWeapon(null);
        }
        if (player.getRangedWeapon() != null) {
            player.setRangedWeapon(null);
        }
        LOGGER.info("Player {} unequipped every weapon.", player.getName());
        return true;
    }

    /**
     * Get player's equipped items
     *
     * @param player the player to be inspected
     * @return a list of equipped items
     */
    public static List<Item> getEquippedItems(Player player) {
        List<Item> equippeditems = new ArrayList<>();
        if (player.getWeapon() != null) {
            equippeditems.add(player.getWeapon());
        }
        if (player.getRangedWeapon() != null) {
            equippeditems.add(player.getRangedWeapon());
        }
        return equippeditems;
    }
}
