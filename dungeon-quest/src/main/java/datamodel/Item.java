package datamodel;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import datamodel.enums.Rarity;

/**
 * Base class for game items.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({

    // Adding every class that exteds this class
    @JsonSubTypes.Type(value = ConsumableItem.class, name = "ConsumableItem"),
    @JsonSubTypes.Type(value = Weapon.class, name = "Weapon"),
    @JsonSubTypes.Type(value = RangedWeapon.class, name = "RangedWeapon"),
    @JsonSubTypes.Type(value = Key.class, name = "Key"),
    @JsonSubTypes.Type(value = Armor.class, name = "Armor"),
    @JsonSubTypes.Type(value = Treasure.class, name = "Treasure")
})
public abstract class Item {

    /**
     * The name of the item.
     */
    protected String name;

    /**
     * The value of the item expressed in golden coins.
     */
    protected Integer value;

    /**
     * Whether the item can be sold to a merchant.
     */
    protected boolean sellable;

    /**
     * Whether the item can be thrown.
     */
    protected boolean throwable;

    /**
     * The rarity of the item.
     */
    protected Rarity rarity;

    /**
     * The description of the item.
     */
    protected String description;

    /**
     * Full constructor for Item.
     *
     * @param itemName        the name of the item
     * @param itemDescription the description of the item
     * @param itemRarity      the rarity of the item
     * @param itemValue       the value of the item in golden coins
     * @param isSellable      whether the item can be sold
     * @param isThrowable     whether the item can be thrown
     */
    public Item(final String itemName, final String itemDescription, final Rarity itemRarity, final Integer itemValue,
                final boolean isSellable, final boolean isThrowable) {
        this.name = itemName;
        this.value = itemValue;
        this.sellable = isSellable;
        this.throwable = isThrowable;
        this.rarity = itemRarity;
        this.description = itemDescription;
    }

    /**
     * Default constructor for Item. Initializes all fields to default values.
     */
    public Item() {
        this.name = null;
        this.value = null;
        this.rarity = null;
        this.description = null;
    }

    /**
     * Returns the name of the item.
     *
     * @return item name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the item.
     *
     * @param itemName new name to assign
     */
    public void setName(String itemName) {
        this.name = itemName;
    }

    /**
     * Returns the description of the item.
     *
     * @return item description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of the item.
     *
     * @param description new textual description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the rarity of the item.
     *
     * @return item rarity
     */
    public Rarity getRarity() {
        return rarity;
    }

    /**
     * Sets the rarity of the item.
     *
     * @param rarity new rarity to assign
     */
    public void setRarity(Rarity rarity) {
        this.rarity = rarity;
    }

    /**
     * Returns the value of the item in golden coins.
     *
     * @return item value in coins
     */
    public Integer getValue() {
        return value;
    }

    /**
     * Sets the value of the item in golden coins.
     *
     * @param value new value in coins
     */
    public void setValue(Integer value) {
        this.value = value;
    }

    /**
     * Checks if the item can be sold.
     *
     * @return true if the item is sellable, false otherwise
     */
    public boolean isSellable() {
        return sellable;
    }

    /**
     * Sets whether the item can be sold.
     *
     * @param sellable true to make it sellable, false otherwise
     */
    public void setSellable(boolean sellable) {
        this.sellable = sellable;
    }

    /**
     * Checks if the item can be thrown.
     *
     * @return true if throwable, false otherwise
     */
    public boolean isThrowable() {
        return throwable;
    }

    /**
     * Sets whether the item can be thrown.
     *
     * @param throwable true to make it throwable, false otherwise
     */
    public void setThrowable(boolean throwable) {
        this.throwable = throwable;
    }
}
