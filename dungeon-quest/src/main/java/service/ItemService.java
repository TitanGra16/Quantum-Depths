package service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.ConsumableItem;
import datamodel.GameConstants;
import datamodel.Item;
import datamodel.RangedWeapon;
import datamodel.Treasure;
import datamodel.Weapon;
import datamodel.enums.EntityStatusEffect;
import lombok.NonNull;

/**
 * Service for managing item actions.
 *
 * @author [Marco Marinanza]
 */
public class ItemService {

    /**
     * Private constructor.
     */
    private ItemService() {
    }

    /**
     * Logger for the ItemService class.
     */
    private static final Logger LOGGER = LogManager.getLogger(ItemService.class);

    /**
     * Reloads a ranged weapon if it needs reloading.
     *
     * @param rangedWeapon the weapon to reload
     */
    public static void reload(@NonNull RangedWeapon rangedWeapon) {
        if (!rangedWeapon.isReloaded()) {
            rangedWeapon.setReloaded(true);
            LOGGER.info("Ranged weapon {} has been reloaded.", rangedWeapon.getName());
        } else {
            LOGGER.warn("Ranged weapon {} was already reloaded.", rangedWeapon.getName());
        }
    }

    /**
     * Returns the true value of a treasure.
     *
     * @param treasure the treasure whose value's provided.
     * @return the value of the treasure.
     *
     */
    public static Integer getTrueValueOf(@NonNull Treasure treasure) {
        return (int) (treasure.getValue() * treasure.getRarity().getRarityMultiplier());
    }

    /**
     * Determines if an item is consumable or not.
     *
     * @param item the item to be checked.
     * @return true if the item is consumable, false otherwise.
     *
     */
    public static boolean isConsumable(@NonNull Item item) {
        return item instanceof ConsumableItem;
    }

    /**
     * Inspects an item and returns its details.
     *
     * @param item the item to be inspected.
     * @return a string containing the item's details.
     */
    public static String inspect(@NonNull Item item) {
        return String.format("Name: %s\nDescription: %s\nRarity: %s\nValue: %d\nSellable: %b\nThrowable: %b",
                item.getName(), item.getDescription(), item.getRarity(),
                item.getValue(), item.isSellable(), item.isThrowable());
    }

    /**
     * Checks if a consumable item can still be consumed (has remaining uses).
     *
     * @param item the consumable item to check.
     * @return true if the item has remaining uses, false otherwise.
     */
    public static boolean canBeConsumed(@NonNull ConsumableItem item) {
        return item.getRemainingUses() != 0;
    }

    /**
     * Loads the effect for a consumable item based on its name.
     *
     * @param item the consumable item to load the effect for.
     */
    public static void loadConsumableEffectFor(@NonNull ConsumableItem item) {

        if (item.getEffect() != null) {
            LOGGER.warn("Consumable item {} already has an effect defined.", item.getName());
            return;
        }

        String itemName = item.getName().toLowerCase();

        // Setting effects based on item name (normalized to lowercase for
        // case-insensitive comparison)
        // Using GameConstants for balanced values instead of magic numbers
        // Starting from the potions - comprehensive potion effects
        if (itemName.contains("potion")) {
            if (itemName.contains("health")) {
                item.setEffect(p -> {
                    int healAmount = GameConstants.MAX_PLAYER_HEALTH / 5; // 20% of max health
                    p.setHealth(Math.min(GameConstants.MAX_PLAYER_HEALTH, p.getHealth() + healAmount));
                    return true;
                });
            } else if (itemName.contains("mana")) {
                item.setEffect(p -> {
                    int manaAmount = GameConstants.MAX_PLAYER_MANA / 4; // 25% of max mana
                    p.setMana(Math.min(GameConstants.MAX_PLAYER_MANA, p.getMana() + manaAmount));
                    return true;
                });
            } else if (itemName.contains("strength") || itemName.contains("strenght")) {
                item.setEffect(p -> {
                    p.setStrength(p.getStrength() + GameConstants.STRENGTH_PER_LEVEL * 2); // Equivalent to 2 levels
                    return true;
                });
            } else if (itemName.contains("defense")) {
                item.setEffect(p -> {
                    p.setDefense(p.getDefense() + GameConstants.DEFENSE_PER_LEVEL * 3); // Equivalent to 3 levels
                    return true;
                });
            } else if (itemName.contains("antidote")) {
                item.setEffect(p -> {
                    p.setStatusEffectDuration(0);
                    p.setStatusEffect(EntityStatusEffect.NORMAL);
                    return true;
                });
            } else if (itemName.contains("experience") || itemName.contains("exp")) {
                item.setEffect(p -> {
                    service.utils.PlayerProgressionUtility.gainExperience(p, GameConstants.EXP_BASE_MULTIPLIER);
                    return true;
                });
            } else if (itemName.contains("berserker") || itemName.contains("rage")) {
                item.setEffect(p -> {
                    p.setStrength(p.getStrength() + 10);
                    p.setDefense(Math.max(1, p.getDefense() - 2)); // Trade defense for strength
                    return true;
                });
            } else if (itemName.contains("regeneration") || itemName.contains("regen")) {
                item.setEffect(p -> {
                    p.setStatusEffect(EntityStatusEffect.BLESSED); // Use blessed for regen effect
                    p.setStatusEffectDuration(3);
                    return true;
                });
            }
        }

        // Then for the scrolls - enhanced scroll effects with balanced values
        if (itemName.contains("scroll")) {
            if (itemName.contains("health")) {
                item.setEffect(p -> {
                    int manaAmount = GameConstants.MAX_PLAYER_MANA / 2; // 50% of max mana for scrolls
                    p.setMana(Math.min(GameConstants.MAX_PLAYER_MANA, p.getMana() + manaAmount));
                    return true;
                });
            } else if (itemName.contains("restoration")) {
                item.setEffect(p -> {
                    p.setStatusEffectDuration(0);
                    p.setStatusEffect(EntityStatusEffect.NORMAL);
                    p.setHealth(GameConstants.MAX_PLAYER_HEALTH);
                    return true;
                });
            } else if (itemName.contains("blessing")) {
                item.setEffect(p -> {
                    p.setStatusEffect(EntityStatusEffect.BLESSED);
                    p.setStatusEffectDuration(GameConstants.SPECIAL_ABILITY_COOLDOWN + 2); // Longer duration
                    return true;
                });
            } else if (itemName.contains("curse")) {
                item.setEffect(p -> {
                    p.setStatusEffect(EntityStatusEffect.CURSED);
                    p.setStatusEffectDuration(GameConstants.SPECIAL_ABILITY_COOLDOWN + 2); // Longer duration
                    return true;
                });
            } else if (itemName.contains("fire") || itemName.contains("flame")) {
                item.setEffect(p -> {
                    Weapon w = p.getWeapon();
                    if (w == null) {
                        return false;
                    }
                    int damageBonus = GameConstants.STRENGTH_PER_LEVEL * 10; // Significant weapon enhancement
                    w.setDamage(w.getDamage() + damageBonus);
                    return true;
                });
            } else if (itemName.contains("protection") || itemName.contains("shield")) {
                item.setEffect(p -> {
                    int defenseBonus = GameConstants.DEFENSE_PER_LEVEL * 5; // Major defense boost
                    p.setDefense(p.getDefense() + defenseBonus);
                    return true;
                });
            } else if (itemName.contains("wisdom") || itemName.contains("knowledge")) {
                item.setEffect(p -> {
                    service.utils.PlayerProgressionUtility.gainExperience(p, GameConstants.EXP_BASE_MULTIPLIER * 2);
                    return true;
                });
            }
        }
    }
}
