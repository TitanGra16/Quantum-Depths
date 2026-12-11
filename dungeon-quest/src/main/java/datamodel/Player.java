package datamodel;

import java.awt.Point;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonProperty;

import datamodel.enums.EntityStatusEffect;

/**
 * Player entity with stats, equipment, and spells.
 *
 * @author [Giuseppe Maglione]
 */
public class Player extends Entity {

    /**
     * Player's strength (affects physical damage).
     */
    private Integer strength;
    /**
     * Player's defense (reduces received damage).
     */
    private Integer defense;
    /**
     * Mana points for casting spells.
     */
    private Integer mana;
    /**
     * Accumulated experience points.
     */
    private Integer experience;

    /**
     * Set of spells known by the player.
     */
    private Set<Spell> knownSpells;

    /**
     * Equipped melee weapon.
     */
    private Weapon weapon;
    /**
     * Equipped ranged weapon.
     */
    private RangedWeapon rangedWeapon;

    /**
     * Player's class (warrior, mage, etc.).
     */
    @JsonProperty("class")
    private PlayerClass playerClass;

    /**
     * Default constructor. Initializes a player with default values and an
     * empty set of spells.
     */
    public Player() {
        super();
        this.knownSpells = new HashSet<>();
        this.setInventory(new Inventory());
    }

    /**
     * Constructor to initialize a player with specific stats.
     *
     * @param name                 Name of the player
     * @param health               Player's health points
     * @param race                 Player's race
     * @param position             Player's position
     * @param initiative           Initiative value for turns
     * @param inventory            Player's inventory
     * @param statusEffect         Player's status effect
     * @param statusEffectDuration Duration of the status effect (if any)
     * @param strength             Strength value
     * @param defense              Defense value
     * @param mana                 Mana points available
     * @param experience           Initial experience points
     * @param playerClass          Player's class (warrior, mage, etc.)
     */
    public Player(String name, Integer health, String race, Point position,
                  Integer initiative, Inventory inventory, EntityStatusEffect statusEffect,
                  Integer statusEffectDuration, Integer strength, Integer defense,
                  Integer mana, Integer experience, PlayerClass playerClass) {
        super(name, health, race, position, initiative, inventory, statusEffect, statusEffectDuration);
        this.strength = strength;
        this.defense = defense;
        this.mana = mana;
        this.experience = experience;
        this.playerClass = playerClass;
        this.knownSpells = new HashSet<>();
    }

    /**
     * Returns the player's strength value.
     *
     * @return strength value
     */
    public Integer getStrength() {
        return strength;
    }

    /**
     * Sets the player's strength value.
     *
     * @param playerStrength new strength value
     */
    public void setStrength(Integer playerStrength) {
        this.strength = playerStrength;
    }

    /**
     * Returns the player's defense value.
     *
     * @return defense value
     */
    public Integer getDefense() {
        return defense;
    }

    /**
     * Sets the player's defense value.
     *
     * @param playerDefense new defense value
     */
    public void setDefense(Integer playerDefense) {
        this.defense = playerDefense;
    }

    /**
     * Returns the player's mana points.
     *
     * @return available mana points
     */
    public Integer getMana() {
        return mana;
    }

    /**
     * Sets the player's mana points.
     *
     * @param playerMana new mana points
     */
    public void setMana(Integer playerMana) {
        this.mana = playerMana;
    }

    /**
     * Returns the player's experience points.
     *
     * @return accumulated experience points
     */
    public Integer getExperience() {
        return experience;
    }

    /**
     * Sets the player's experience points.
     *
     * @param playerExperience new experience points
     */
    public void setExperience(Integer playerExperience) {
        this.experience = playerExperience;
    }

    /**
     * Returns the set of spells known by the player.
     *
     * @return set of known spells
     */
    public Set<Spell> getKnownSpells() {
        return knownSpells;
    }

    /**
     * Sets the set of spells known by the player.
     *
     * @param spells new set of known spells
     */
    public void setKnownSpells(Set<Spell> spells) {
        this.knownSpells = spells;
    }

    /**
     * Returns the equipped melee weapon.
     *
     * @return equipped weapon or null if not equipped
     */
    public Weapon getWeapon() {
        return weapon;
    }

    /**
     * Equips a melee weapon.
     *
     * @param playerWeapon weapon to equip
     */
    public void setWeapon(Weapon playerWeapon) {
        this.weapon = playerWeapon;
    }

    /**
     * Returns the equipped ranged weapon.
     *
     * @return equipped ranged weapon or null if not equipped
     */
    public RangedWeapon getRangedWeapon() {
        return rangedWeapon;
    }

    /**
     * Equips a ranged weapon.
     *
     * @param playerRangedWeapon ranged weapon to equip
     */
    public void setRangedWeapon(RangedWeapon playerRangedWeapon) {
        this.rangedWeapon = playerRangedWeapon;
    }

    /**
     * Returns the player's class.
     *
     * @return player class
     */
    public PlayerClass getPlayerClass() {
        return playerClass;
    }

    /**
     * Sets the player's class.
     *
     * @param playerClassValue new player class
     */
    public void setPlayerClass(PlayerClass playerClassValue) {
        this.playerClass = playerClassValue;
    }

    /**
     * Returns the player's inventory.
     *
     * @return player inventory
     */
    @Override
    public Inventory getInventory() {
        return super.getInventory();
    }

    /**
     * Sets the inventory of the player
     *
     * @param inventoryValue new inventory for the player
     */
    @Override
    public void setInventory(Inventory inventoryValue) {
        super.setInventory(inventoryValue);
    }
}
