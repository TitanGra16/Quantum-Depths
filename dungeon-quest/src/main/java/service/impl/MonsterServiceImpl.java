package service.impl;

import java.util.Random;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.Entity;
import datamodel.GameConstants;
import datamodel.Item;
import datamodel.Monster;
import datamodel.Player;
import datamodel.enums.EntityStatusEffect;
import lombok.NonNull;
import service.AbstractEntityService;
import service.DeadEntityException;
import service.ICombatService;
import service.UnableToAttackException;
import service.utils.CombatServiceUtility;

/**
 * Service class responsible for managing monsters actions. Provides methods
 * about monster's attacks and runs.
 *
 * @author [Marco Marinanza]
 */
public class MonsterServiceImpl extends AbstractEntityService implements ICombatService<Player, Monster> {

    /**
     * Instance for the MonsterService
     */
    private static MonsterServiceImpl instance = new MonsterServiceImpl();

    /**
     * Logger for the MonsterService class.
     */
    private static final Logger LOGGER = LogManager.getLogger(MonsterServiceImpl.class);

    /**
     * 3 number generator for predictable testing.
     */
    private static final Random RANDOM = new Random();

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private MonsterServiceImpl() {

    }

    /**
     * Returns the singleton instance of MonsterService.
     *
     * @return the MonsterService instance
     */
    public static MonsterServiceImpl getInstance() {
        instance = (instance != null) ? instance : new MonsterServiceImpl();
        return instance;
    }

    /**
     * Sets the seed for the random number generator (useful for testing).
     *
     * @param seed the seed value
     */
    public static void setRandomSeed(long seed) {
        RANDOM.setSeed(seed);
    }

    /**
     * Determines the monster's attack.
     *
     * @param player   the player that suffers the attack.
     * @param attacker the monster that does the attack.
     * @throws DeadEntityException     if the monster is dead and cannot attack
     * @throws UnableToAttackException if the monster cannot attack due to status
     *                                 effects
     */
    @Override
    public void attack(@NonNull Player player, @NonNull Monster attacker)
            throws DeadEntityException, UnableToAttackException {
        if (isDead(attacker)) {
            LOGGER.error("The monster {} is dead and cannot attack.", attacker.getName());
            throw new DeadEntityException("The monster " + attacker.getName() + " is dead and cannot attack.");
        }

        // Check if the monster is stunned
        // By definition, a stunned monster can't attack
        if (attacker.getStatusEffect() == EntityStatusEffect.STUNNED) {
            LOGGER.warn("The monster {} is stunned and cannot attack.", attacker.getName());
            throw new UnableToAttackException("Monster" + attacker.getName() + "can't attack because it's stunned!");
        }

        int finalDamage = calculateDamage(player, attacker);
        try {
            CombatServiceUtility.applyDamage(player, finalDamage);
        } catch (DeadEntityException ignored) {
            /* already dead safeguard */
        }

        // The attack was successful
    }

    @Override
    public Integer calculateDamage(@NonNull Player subject, @NonNull Monster attacker) {
        // You can't deal negative damage
        int finalDamage = attacker.getDamage();
        finalDamage *= (attacker.getStatusEffect() == EntityStatusEffect.CURSED)
                ? GameConstants.CURSED_DAMAGE_MULTIPLIER
                : 1;

        // Apply player's defense reduction
        finalDamage -= subject.getDefense();

        return Math.max(GameConstants.MIN_MONSTER_DAMAGE, finalDamage);
    }

    @Override
    public void revive(@NonNull Entity entity) {
        reviveTo(entity, GameConstants.MAX_MONSTER_HEALTH);
    }

    @Override
    public void throwItem(Item item, Player subject, Monster attacker) throws DeadEntityException {
        throw new UnsupportedOperationException("Not supported yet. A monster can't throw items right now");
    }

}