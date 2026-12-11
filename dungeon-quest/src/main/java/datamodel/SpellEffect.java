package datamodel;

/**
 * Interface representing a spell effect that can be cast by a player on a
 * target entity.
 */
@FunctionalInterface
public interface SpellEffect {

    /**
     * Casts the spell effect from the caster to the target.
     *
     * @param caster the player casting the spell
     * @param target the entity being targeted by the spell
     * @return true if the spell was successfully cast, false otherwise
     */
    boolean cast(Player caster, Entity target);
}
