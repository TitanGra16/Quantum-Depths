package datamodel;

/**
 * Interface representing an ultimate ability that can be used by a player.
 */
@FunctionalInterface
public interface UltimateAbility {

    /**
     * Activates the ultimate ability for the given player.
     *
     * @param caster the player activating the ability
     * @return true if the ability was successfully activated, false otherwise
     */
    boolean activate(Player caster);
}
