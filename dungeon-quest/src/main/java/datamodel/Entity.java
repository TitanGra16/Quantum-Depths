package datamodel;

import java.awt.Point;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import datamodel.enums.EntityStatusEffect;

/**
 * Base class for game entities like players, monsters, and merchants.
 *
 * @author Daniplant
 */

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")

@JsonSubTypes({

    // Adding every class that exteds this class
    @JsonSubTypes.Type(value = Player.class, name = "Player"),
    @JsonSubTypes.Type(value = Merchant.class, name = "Merchant"),
    @JsonSubTypes.Type(value = Monster.class, name = "Monster")
})

public abstract class Entity {

    /**
     * The name of the entity.
     */
    private String name;

    /**
     * The health points of the entity.
     */
    private Integer health;

    /**
     * The race or species of the entity.
     */
    private String race;

    /**
     * The position of the entity on a 2D grid map.
     */
    private Point position;

    /**
     * The initiative value of the entity, used for turn order.
     */
    private Integer initiative;

    /**
     * The inventory of the entity.
     */
    private Inventory inventory = new Inventory();

    /**
     * Status effects applied to the entity.
     */
    @JsonProperty("status")
    private EntityStatusEffect statusEffect;

    /**
     * Duration of the status effect.
     */
    @JsonAlias("status-duration")
    private Integer statusEffectDuration;

    /**
     * Default constructor.
     */
    public Entity() {
        // Default values can be set here if needed
    }

    /**
     * Full constructor.
     *
     * @param name                 the entity name
     * @param health               the health points
     * @param race                 the entity race
     * @param position             the map position
     * @param initiative           the initiative value
     * @param inventory            the inventory
     * @param statusEffect         the status effect
     * @param statusEffectDuration the effect duration
     */
    public Entity(String name, Integer health, String race, Point position, Integer initiative, Inventory inventory,
                  EntityStatusEffect statusEffect, Integer statusEffectDuration) {
        this.name = name;
        this.health = health;
        this.race = race;
        this.position = position;
        this.initiative = initiative;
        this.inventory = inventory;
        this.statusEffect = statusEffect;
        this.statusEffectDuration = statusEffectDuration;
    }

    /**
     * Gets the name of the entity.
     *
     * @return the name of the entity
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the entity.
     *
     * @param name the new name of the entity
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the health points of the entity.
     *
     * @return the health points
     */
    public Integer getHealth() {
        return health;
    }

    /**
     * Sets the health points of the entity.
     *
     * @param health the new health points
     */
    public void setHealth(Integer health) {
        this.health = health;
    }

    /**
     * Gets the race or species of the entity.
     *
     * @return the race or species
     */
    public String getRace() {
        return race;
    }

    /**
     * Sets the race or species of the entity.
     *
     * @param race the new race or species
     */
    public void setRace(String race) {
        this.race = race;
    }

    /**
     * Gets the position of the entity on the map.
     *
     * @return the position as a Point
     */
    public Point getPosition() {
        return position;
    }

    /**
     * Sets the position of the entity on the map.
     *
     * @param position the new position as a Point
     */
    public void setPosition(Point position) {
        this.position = position;
    }

    /**
     * Gets the initiative value of the entity.
     *
     * @return the initiative value
     */
    public Integer getInitiative() {
        return initiative;
    }

    /**
     * Sets the initiative value of the entity.
     *
     * @param initiative the new initiative value
     */
    public void setInitiative(Integer initiative) {
        this.initiative = initiative;
    }

    /**
     * Gets the inventory of the entity.
     *
     * @return the inventory
     */
    public Inventory getInventory() {
        return inventory;
    }

    /**
     * Sets the inventory of the entity.
     *
     * @param inventory the new inventory
     */
    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    /**
     * Gets the status effect applied to the entity.
     *
     * @return the status effect
     */
    public EntityStatusEffect getStatusEffect() {
        return statusEffect;
    }

    /**
     * Sets the status effect applied to the entity.
     *
     * @param statusEffect the new status effect
     */
    public void setStatusEffect(EntityStatusEffect statusEffect) {
        this.statusEffect = statusEffect;
    }

    /**
     * Gets the duration of the status effect, if applicable.
     *
     * @return the duration of the status effect
     */
    public Integer getStatusEffectDuration() {
        return statusEffectDuration;
    }

    /**
     * Sets the duration of the status effect.
     *
     * @param statusEffectDuration the new duration of the status effect
     */
    public void setStatusEffectDuration(Integer statusEffectDuration) {
        this.statusEffectDuration = statusEffectDuration;
    }

}
