package service;

import datamodel.Entity;
import datamodel.Item;
import datamodel.enums.EntityStatusEffect;
import lombok.NonNull;

/**
 * Interface for combat services that handle combat operations between entities.
 * This interface defines methods for attacking, throwing items, and combat
 * calculations.
 *
 * @param <A> the type of entity that can be a subject/target of combat actions
 * @param <B> the type of entity that can perform combat actions (attacker)
 */
public interface ICombatService<A extends Entity, B extends Entity> {

    /**
     * Performs an attack from the attacker to the subject.
     *
     * @param subject  the entity being attacked (target)
     * @param attacker the entity performing the attack
     * @throws DeadEntityException     if the attacking entity is dead
     * @throws UnableToAttackException if the entity cannot perform the attack
     *                                 (e.g., stunned)
     */
    void attack(@NonNull A subject, @NonNull B attacker) throws DeadEntityException, UnableToAttackException;

    /**
     * Throws an item from the attacker to the subject as a combat action.
     *
     * @param item     the item to be thrown
     * @param subject  the target entity
     * @param attacker the entity throwing the item
     * @throws DeadEntityException     if the attacking entity is dead
     * @throws UnableToAttackException if the entity cannot perform the action
     */
    void throwItem(@NonNull Item item, @NonNull A subject, @NonNull B attacker)
            throws DeadEntityException, UnableToAttackException;

    /**
     * Calculates the damage that the attacker would deal to the subject.
     *
     * @param subject  the entity that would receive the damage
     * @param attacker the entity that would deal the damage
     * @return calculated damage that the attacker can deal to the subject (never
     *         negative)
     */
    Integer calculateDamage(@NonNull A subject, @NonNull B attacker);

    /**
     * Checks if the attacker can perform an attack action.
     * This method can be used to validate attack conditions without throwing
     * exceptions.
     *
     * @param attacker the entity attempting to attack
     * @return true if the attacker can attack, false otherwise
     */
    default boolean canAttack(@NonNull B attacker) {
        Integer ah = attacker.getHealth();
        return ah != null && ah > 0 &&
                attacker.getStatusEffect() != EntityStatusEffect.STUNNED;
    }

    /**
     * Checks if the next attack would be fatal to the subject.
     * This uses the current calculateDamage method to determine lethality.
     *
     * @param subject  the entity that would be attacked
     * @param attacker the entity that would perform the attack
     * @return true if the attack would be fatal, false otherwise
     */
    default boolean isFatalAttack(@NonNull A subject, @NonNull B attacker) {
        Integer sh = subject.getHealth();
        if (sh == null)
            return true; // treat null as no HP
        Integer dmg = calculateDamage(subject, attacker);
        int d = dmg == null ? 0 : dmg;
        return sh - d <= 0;
    }

    /**
     * Performs a complete attack sequence and returns whether the target was
     * defeated.
     * This is a convenience method that combines attack validation, execution, and
     * result checking.
     *
     * @param subject  the entity being attacked
     * @param attacker the entity performing the attack
     * @return true if the subject was defeated (killed), false otherwise
     * @throws DeadEntityException     if the attacking entity is dead
     * @throws UnableToAttackException if the entity cannot perform the attack
     */
    default boolean attackAndCheckDefeat(@NonNull A subject, @NonNull B attacker)
            throws DeadEntityException, UnableToAttackException {
        int healthBefore = subject.getHealth() == null ? 0 : subject.getHealth();
        attack(subject, attacker);
        Integer after = subject.getHealth();
        return (after == null || after <= 0) && healthBefore > 0;
    }
}
