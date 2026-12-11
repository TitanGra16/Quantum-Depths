package datamodel;

/**
 * Interface representing a special effect type that can be used by a player on
 * a consumable item.
 */
@FunctionalInterface
public interface EffectType {

    /**
     * Uses the effect on the specified target.
     *
     * @param consumer the player using the effect
     * @return true if the effect was successfully used, false otherwise
     */
    boolean use(Player consumer);
}
