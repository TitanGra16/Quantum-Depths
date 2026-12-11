package datamodel;

/**
 * Interface representing a special ability that can be used by a player.
 */
@FunctionalInterface
public interface SpecialAbility {

    /**
     * Activates the special ability for the given player.
     *
     * @param caster the player activating the ability
     * @return true if the ability was successfully activated, false otherwise
     */
    boolean activate(Player caster);
}
