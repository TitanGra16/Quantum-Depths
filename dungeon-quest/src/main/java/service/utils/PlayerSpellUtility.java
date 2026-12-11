package service.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.GameConstants;
import datamodel.Player;
import datamodel.Spell;
import datamodel.SpellEffect;
import datamodel.enums.EntityStatusEffect;
import lombok.NonNull;
import service.DeadEntityException;
import service.UnableToCastException;

/**
 * Service class for managing spell-related actions in the game.
 */
public class PlayerSpellUtility {

    /**
     * Logger for the SpellService class.
     */
    public static final Logger LOGGER = LogManager.getLogger(PlayerSpellUtility.class);

    private PlayerSpellUtility() {
        // Utility class should not be instantiated
    }

    /**
     * Casts a spell from the player to the target entity.
     *
     * @param spell  The spell to be cast.
     * @param caster The player casting the spell.
     * @param target The target entity of the spell.
     * @throws DeadEntityException   if the caster is dead.
     * @throws UnableToCastException if the caster can't cast his spell for some
     *                               reason
     */
    public static void castSpell(@NonNull Spell spell, @NonNull Player caster, @NonNull Player target)
            throws DeadEntityException, UnableToCastException {

        // Check if the caster is dead
        if (caster.getHealth() <= 0) {
            LOGGER.error("Player {} is dead and it can't cast a spell if it's dead!", caster.getName());
            throw new DeadEntityException("Player " + caster.getName() + " is dead and cannot cast spells.");
        }

        // Check if the caster knows the spell
        if (!caster.getKnownSpells().contains(spell)) {
            LOGGER.error("Player {} does not know spell {}", caster.getName(), spell.getName());
            throw new UnableToCastException("Player" + caster.getName() + "doesn't know the spell");
        }

        // Check if the caster has enough mana to cast the spell
        if (!hasEnoughMana(spell, caster)) {
            LOGGER.error("Player {} does not have enough mana to cast spell {}", caster.getName(), spell.getName());
            throw new UnableToCastException("Player" + caster.getName() + "doesn't have enough mana");
        }

        if (spell.getSpellEffect() == null) {
            LOGGER.error("Spell {} has no effect (null SpellEffect)", spell.getName());
            throw new UnableToCastException("Spell has no effect defined");
        }

        boolean spellCastSuccess = spell.getSpellEffect().cast(caster, target);

        // If the spell wasn't successfully cast, deduct the mana from the caster
        if (!spellCastSuccess) {
            LOGGER.warn("Spell {} failed to cast by player {} , it didn't follow the requirments", spell.getName(),
                    caster.getName());
            throw new UnableToCastException("Failed to cast " + spell.getName() + " by player " + caster.getName());
        }

        // If the spell was successfull, then pay the mana price
        caster.setMana(caster.getMana() - spell.getManaRequired());
    }

    /**
     * Checks if the player has enough mana to cast the spell.
     *
     * @param spell  The spell to be checked.
     * @param caster The player casting the spell.
     * @return true if the player has enough mana, false otherwise.
     */
    public static boolean hasEnoughMana(@NonNull Spell spell, @NonNull Player caster) {

        // Check if the player has enough mana to cast the spell
        return caster.getMana() >= spell.getManaRequired();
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

        // Check if the player already knows the spell
        if (player.getKnownSpells().contains(spell)) {
            LOGGER.warn("Player {} already knows spell {}", player.getName(), spell.getName());
            return false;
        }

        // Add the spell to the player's known spells
        player.getKnownSpells().add(spell);
        LOGGER.info("Player {} learned spell {}", player.getName(), spell.getName());
        return true;
    }

    /**
     * /**
     * Restores mana to a player.
     *
     * @param player     The player whose mana is being restored.
     * @param manaAmount The amount of mana to restore.
     * @throws DeadEntityException if the player is dead and cannot have mana
     *                             restored
     */
    public static void restoreMana(@NonNull Player player, int manaAmount) throws DeadEntityException {

        // Check if the player is dead
        PlayerEquipUtility.checkPlayerDeadWithException(player, "restore mana", LOGGER);

        // Check if the player already has maximum mana
        if (player.getMana() >= GameConstants.MAX_PLAYER_MANA) {
            LOGGER.warn("Player {} already has maximum mana.", player.getName());
            return;
        }

        // Restore mana, ensuring it does not exceed the maximum limit
        if (player.getMana() + manaAmount > GameConstants.MAX_PLAYER_MANA) {
            player.setMana(GameConstants.MAX_PLAYER_MANA);
        } else {
            player.setMana(player.getMana() + manaAmount);
        }

        LOGGER.info("Player {} restored {} mana. Current mana: {}", player.getName(), manaAmount, player.getMana());
    }

    /**
     * Loads and assigns the appropriate spell effect to a spell based on its name.
     *
     * @param spell The spell to load the effect for.
     */
    public static void loadSpellEffectFor(@NonNull Spell spell) {
        // This method can be used to set specific effects for the spell if needed
        String effect = spell.getName().toLowerCase();

        // Define the spell effect based on the spell name
        SpellEffect spellEffect = switch (effect) {
            case "fireball" ->
                (caster, target) -> {
                    caster.setMana(caster.getMana() - GameConstants.FIREBALL_MANA_COST);
                    target.setHealth(target.getHealth()
                            - GameConstants.FIREBALL_DAMAGE);
                    target.setStatusEffect(EntityStatusEffect.BURNING);
                    target.setStatusEffectDuration(3);
                    return true;
                };
            case "ice shard" ->
                (caster, target) -> {
                    caster.setMana(caster.getMana() - GameConstants.ICE_SHARD_MANA_COST);
                    target.setStatusEffect(EntityStatusEffect.FROZEN);
                    target.setStatusEffectDuration(3);
                    return true;
                };
            case "lightning bolt" ->
                (caster, target) -> {
                    caster.setMana(caster.getMana() - GameConstants.LIGHTNING_BOLT_MANA_COST);
                    target.setHealth(target.getHealth()
                            - GameConstants.LIGHTNING_BOLT_DAMAGE);
                    target.setStatusEffect(EntityStatusEffect.STUNNED);
                    target.setStatusEffectDuration(1);
                    return true;
                };
            case "heal" ->
                (caster, target) -> {
                    caster.setMana(caster.getMana() - GameConstants.HEALING_LIGHT_AMOUNT);
                    target.setHealth(target.getHealth()
                            + GameConstants.HEALING_LIGHT_AMOUNT);
                    return true;
                };
            case "bless" ->
                (caster, target) -> {
                    caster.setMana(caster.getMana() - GameConstants.BLESSING_MANA_COST);
                    target.setStatusEffect(EntityStatusEffect.BLESSED);
                    target.setStatusEffectDuration(3);
                    return true;
                };
            case "poison blast" ->
                (caster, target) -> {
                    caster.setMana(caster.getMana() - GameConstants.POISON_BLAST_MANA_COST);
                    target.setStatusEffect(EntityStatusEffect.POISONED);
                    target.setStatusEffectDuration(3);
                    return true;
                };
            case "curse of weakness" ->
                (caster, target) -> {
                    caster.setMana(caster.getMana() - GameConstants.CURSE_MANA_COST);
                    target.setStatusEffect(EntityStatusEffect.CURSED);
                    target.setStatusEffectDuration(3);
                    return true;
                };
            default ->
                null; // No effect defined for this spell
        };

        if (spellEffect == null) {
            LOGGER.error("No effect defined for spell: {}", spell.getName());
            return;
        }

        spell.setSpellEffect(spellEffect);
    }
}
