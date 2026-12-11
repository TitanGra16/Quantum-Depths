package datamodel;

import java.awt.Point;

import datamodel.enums.EntityStatusEffect;

/**
 * Monster entity with combat attributes.
 *
 * @author [Giuseppe Maglione]
 */
public class Monster extends Entity {

    /**
     * The base damage dealt by the monster in attacks.
     */
    private Integer damage;
    /**
     * Detailed description of the monster.
     */
    private String description;

    /**
     * Default constructor.
     */
    public Monster() {
        super();
    }

    /**
     * Full constructor to initialize a monster with all parameters.
     *
     * @param name                 the name of the monster
     * @param health               the health points of the monster
     * @param race                 the race of the monster
     * @param position             the position of the monster
     * @param initiative           the initiative value for combat turns
     * @param inventory            the inventory of the monster
     * @param statusEffect         the status effect applied to the monster
     * @param statusEffectDuration duration of the status effect (if applicable)
     * @param baseDamage           the base damage dealt by the monster
     * @param monsterDescription   detailed description of the monster
     */
    public Monster(String name, Integer health, String race, Point position,
                   Integer initiative, Inventory inventory, EntityStatusEffect statusEffect,
                   Integer statusEffectDuration, Integer baseDamage, String monsterDescription) {
        super(name, health, race, position, initiative, inventory, statusEffect, statusEffectDuration);
        damage = baseDamage;
        description = monsterDescription;
    }

    /**
     * Gets the base damage of the monster.
     *
     * @return the damage value
     */
    public Integer getDamage() {
        return damage;
    }

    /**
     * Sets the base damage of the monster.
     *
     * @param baseDamage the new damage value
     */
    public void setDamage(Integer baseDamage) {
        this.damage = baseDamage;
    }

    /**
     * Gets the detailed description of the monster.
     *
     * @return the description
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * Sets the detailed description of the monster.
     *
     * @param monsterDescription the new description
     */
    public void setDescription(String monsterDescription) {
        this.description = monsterDescription;
    }
}
