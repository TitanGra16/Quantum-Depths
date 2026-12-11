package datamodel;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Spell with mana cost and effects.
 *
 * @author [Giuseppe Maglione]
 */
public class Spell {

    /**
     * Name of the spell.
     */
    private String name;
    /**
     * Description of the spell.
     */
    private String description;
    /**
     * Mana required to cast the spell.
     */
    private Integer manaRequired;
    /**
     * Specific effect of the spell.
     */
    @JsonIgnore
    private SpellEffect spellEffect;

    /**
     * Default constructor.
     * Initializes a spell without parameters.
     */
    public Spell() {
    }

    /**
     * Full constructor to initialize a spell with all parameters.
     *
     * @param name         name of the spell
     * @param description  description of the spell
     * @param manaRequired mana required to cast the spell
     * @param spellEffect  specific effect of the spell
     */
    public Spell(String name, String description, Integer manaRequired, SpellEffect spellEffect) {
        this.name = name;
        this.description = description;
        this.manaRequired = manaRequired;
        this.spellEffect = spellEffect;
    }

    /**
     * Returns the name of the spell.
     *
     * @return the spell's name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the spell.
     *
     * @param name the new name of the spell
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the description of the spell.
     *
     * @return the spell's description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of the spell.
     *
     * @param description the new description of the spell
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the mana required to cast the spell.
     *
     * @return the mana required
     */
    public Integer getManaRequired() {
        return manaRequired;
    }

    /**
     * Sets the mana required to cast the spell.
     *
     * @param manaRequired the new mana requirement
     */
    public void setManaRequired(Integer manaRequired) {
        this.manaRequired = manaRequired;
    }

    /**
     * Returns the specific effect of the spell.
     *
     * @return the spell's effect
     */
    public SpellEffect getSpellEffect() {
        return spellEffect;
    }

    /**
     * Sets the specific effect of the spell.
     *
     * @param spellEffect the new effect of the spell
     */
    public void setSpellEffect(SpellEffect spellEffect) {
        this.spellEffect = spellEffect;
    }
}