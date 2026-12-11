package service.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.Entity;
import datamodel.Player;
import datamodel.Merchant;
import datamodel.Weapon;
import lombok.NonNull;
import service.AbstractEntityService;
import service.DeadEntityException;
import service.impl.PlayerServiceImpl;

/**
 * Service for managing combat system.
 */
public class CombatServiceUtility {

    private static final double STRENGTH_ATTRIBUTE_DAMAGE_MULTIPLIER = 0.1;

    /**
     * Logger for the CombatService class.
     */
    public static final Logger LOGGER = LogManager.getLogger(CombatServiceUtility.class);

    /**
     * Private constructor.
     */
    private CombatServiceUtility() {
    }

    /**
     * Calculates attack damage based on weapon, strength, and class bonus.
     *
     * @param attacker the attacking player
     * @return the calculated damage
     */
    public static Integer calculateDamage(@NonNull Player attacker) {
        int baseDamage = 0;
        Weapon weapon = attacker.getWeapon();
        if (weapon != null && weapon.getDamage() != null) {
            baseDamage = weapon.getDamage();
        } else {
            baseDamage = 10; // Default unarmed damage
        }
        int strength = attacker.getStrength() != null ? attacker.getStrength() : 0;
        if (attacker.getPlayerClass() != null) {
            baseDamage += PlayerServiceImpl.getClassDamageBonus(attacker.getPlayerClass());
        }
        return (int) (baseDamage + (strength * STRENGTH_ATTRIBUTE_DAMAGE_MULTIPLIER));
    }

    /**
     * Applies damage to an entity.
     *
     * @param target     the targeted entity
     * @param baseDamage the damage to apply
     * @throws DeadEntityException if the entity is already dead
     */
    public static void applyDamage(@NonNull Entity target, @NonNull Integer baseDamage) throws DeadEntityException {
        // Non-combatant: Merchants cannot be damaged
        if (target instanceof Merchant) {
            LOGGER.info("Ignored damage to merchant {} (non-combatant).", target.getName());
            return;
        }
        Integer th = target.getHealth();
        if (th == null || th <= 0) {
            LOGGER.error("The entity {} is dead and cannot take any damage.", target.getName());
            throw new DeadEntityException(
                    "The entity " + target.getName() + " is dead and cannot take any damage");
        }
        int newHealth = th - baseDamage;
        target.setHealth(Math.max(0, newHealth));
        LOGGER.info("Applied {} damage to {}. Remaining health: {}", baseDamage, target.getName(), target.getHealth());
        if (target.getHealth() != null && target.getHealth() == 0) {
            // Ensure consistent defeat handling (status reset etc.)
            AbstractEntityService.kill(target);
            LOGGER.info("{} has been defeated!", target.getName());
        }
    }

    /**
     * Throws a weapon to a target as an attack. Applies weapon damage, removes the
     * weapon from the player's inventory, and logs the result.
     *
     * @param weapon  the thrown weapon
     * @param target  the target
     * @param thrower the player throwing the weapon
     * @return true if the throw is successful, false otherwise
     */
    public static boolean throwItem(@NonNull Weapon weapon, @NonNull Entity target, @NonNull Player thrower) {
        if (!weapon.isThrowable()) {
            LOGGER.error("Can't throw an unthrowable item: {} is not throwable.", weapon.getName());
            return false;
        }
        try {
            int damage = weapon.getDamage();
            applyDamage(target, damage);
            if (thrower.getInventory() != null && thrower.getInventory().getItems().contains(weapon)) {
                thrower.getInventory().getItems().remove(weapon);
                LOGGER.info("{} threw {} at {} and it was removed from inventory.", thrower.getName(), weapon.getName(),
                        target.getName());
            } else {
                LOGGER.warn("{} tried to throw {}, but it was not in their inventory.", thrower.getName(),
                        weapon.getName());
            }
            return true;
        } catch (DeadEntityException e) {
            LOGGER.error("Cannot throw at dead entity: {}", target.getName());
            return false;
        }
    }
}
