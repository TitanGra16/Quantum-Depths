package player_test;

import java.awt.Point;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import datamodel.Inventory;
import datamodel.Monster;
import datamodel.Player;
import datamodel.Spell;
import datamodel.SpellEffect;
import datamodel.enums.EntityStatusEffect;

public class SpellTest {

    /**
     * Tests that a spell can successfully reduce a monster's health when cast.
     */
    @Test
    public void testSpellLowersMonsterHealth() {
        // Create a simple spell effect that reduces health by 10
        // SpellEffect spellEffect = (caster, target) -> {
        //     caster.setMana(caster.getMana() - 5); // Deduct mana cost
        //     target.setHealth(target.getHealth() - 10); // Reduce target's health by 10
        //     target.setStatusEffect(EntityStatusEffect.BURNING); // Apply a status effect (optional)
        //     return true; // Indicate that the effect was applied successfully
        // };

        // Create a spell (is the same method as above, but it's more elegant)
        Spell fireball = generateSpell(
                             "Fireball",
                             "A fiery explosion that burns the target.",
                             5,
                             "fireball");

        // Create a player
        Player player = new Player(
            "Daniplant",
            100,
            "Human",
            new Point(0, 0),
            10,
            new Inventory(),
            EntityStatusEffect.NORMAL,
            0,
            10,
            0,
            100,
            20,
            null
        );

        // Create a monster
        Monster monster = new Monster(
            "Goblin",
            30,
            "Goblin",
            new Point(1, 1),
            5,
            new Inventory(),
            EntityStatusEffect.NORMAL,
            0,
            5,
            "A sneaky goblin"
        );

        int originalHealth = monster.getHealth();

        // Assert that the player's mana can be reduced
        if (player.getMana() >= fireball.getManaRequired()) {
            // Simulate casting the spell if player has enough mana
            fireball.getSpellEffect().cast(player, monster);
        }

        /**
         * * Note: In a real scenario, you would also want to check if the
         * spell was successfully cast, which might involve checking the return
         * value of the `cast` method. Here, we assume the spell is always cast
         * successfully if mana is sufficient.
         *
         * Also the responsability of checking if the spell was cast
         * successfully should be handled by the game logic, not directly in the
         * test.
         *
         * This is just a proof of concept for the spell effect.
         *
         * The "responsability" of checking if the spell was cast successfully
         * SHOULD BE OUTSIDE OF THE LAMBDA FUNCTION! THE LAMBDA FUNCTION SHOULD
         * ONLY CONTAIN THE EFFECT OF THE SPELL!
         */
        // Assert that the monster's health is lower than before
        assertTrue(monster.getHealth() < originalHealth, "Monster's health should be reduced after spell.");
    }

    /**
     * Tests that spell generation works correctly for different spell types.
     */
    @Test
    Spell generateSpell(String name, String description, int manaCost, String effect) {
        SpellEffect spellEffect;
        switch (effect) {
        case "fireball" ->
                spellEffect = (caster, target) -> {
                caster.setMana(caster.getMana() - manaCost);
                target.setHealth(target.getHealth() - 10);
                target.setStatusEffect(EntityStatusEffect.BURNING);
                return true;
            };
        case "heal" ->
                spellEffect = (caster, target) -> {
                caster.setMana(caster.getMana() - manaCost);
                target.setHealth(target.getHealth() + 10);
                return true;
            };
        case "poison" ->
                spellEffect = (caster, target) -> {
                caster.setMana(caster.getMana() - manaCost);
                target.setHealth(target.getHealth() - 5);
                target.setStatusEffect(EntityStatusEffect.POISONED);
                return true;
            };
            default ->
            spellEffect = null;
        }
        assertTrue(spellEffect != null, "Spell effect should not be null for valid effects.");
        return new Spell(name, description, manaCost, spellEffect);
    }

}
