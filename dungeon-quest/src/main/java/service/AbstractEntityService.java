package service;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.ConsumableItem;
import datamodel.Entity;
import datamodel.Item;
import datamodel.Player;
import datamodel.enums.EntityStatusEffect;
import lombok.NonNull;
import service.impl.InventoryService;

/**
 * Abstract base class for entity services. Provides common functionality for
 * entity-related service classes.
 */
public abstract class AbstractEntityService {

    /**
     * Default constructor for AbstractEntityService.
     */
    public AbstractEntityService() {
    }

    /**
     * Logger for the IEntityService class.
     */
    public static Logger LOGGER = LogManager.getLogger(AbstractEntityService.class);

    /**
     * Method to kills a entity in the game. It doesn't log the kill
     *
     * @param entity The entity to kill.
     */
    public static void kill(@NonNull Entity entity) {
        entity.setHealth(0);
        entity.setStatusEffect(EntityStatusEffect.NORMAL);
        entity.setStatusEffectDuration(0);
    }

    /**
     * Method to revive an entity in the game.
     *
     * @param entity The entity to revive.
     */
    public abstract void revive(@NonNull Entity entity);

    /**
     * Helper used by concrete services to revive an entity to a specific max health
     * while clearing status effects. Avoids duplicate revive logic across services.
     * No effect if entity is already alive.
     *
     * @param entity target entity
     * @param health health value to restore to (clamped to >=0)
     */
    protected static void reviveTo(@NonNull Entity entity, int health) {
        if (entity.getHealth() <= 0) {
            entity.setHealth(Math.max(0, health));
            resetStatusEffect(entity);
        }
    }

    /**
     * Method to apply a status effect to an entity with configurable duration.
     *
     * @param entity       The entity to apply the status effect to.
     * @param statusEffect The status effect to apply.
     * @throws DeadEntityException if the entity is dead it can't have a status
     *                             effect.
     */
    public static void applyStatusEffect(@NonNull Entity entity, @NonNull EntityStatusEffect statusEffect)
            throws DeadEntityException {
        applyStatusEffect(entity, statusEffect, getDefaultDurationForStatusEffect(statusEffect));
    }

    /**
     * Method to apply a status effect to an entity with specific duration.
     *
     * @param entity       The entity to apply the status effect to.
     * @param statusEffect The status effect to apply.
     * @param duration     The duration of the status effect in turns.
     * @throws DeadEntityException if the entity is dead it can't have a status
     *                             effect.
     */
    public static void applyStatusEffect(@NonNull Entity entity, @NonNull EntityStatusEffect statusEffect, int duration)
            throws DeadEntityException {
        if (isDead(entity)) {
            LOGGER.error("Cannot apply status effect to a dead entity: {}", entity.getName());
            throw new DeadEntityException("Cannot apply status effect to a dead entity.");
        }

        // Apply the status effect to the entity
        entity.setStatusEffect(statusEffect);
        entity.setStatusEffectDuration(duration);

        LOGGER.info("Applied status effect {} to {} for {} turns", statusEffect, entity.getName(), duration);
    }

    /**
     * Gets the default duration for a specific status effect based on game
     * balance.
     *
     * @param statusEffect The status effect to get duration for.
     * @return The default duration in turns for the status effect.
     */
    private static int getDefaultDurationForStatusEffect(@NonNull EntityStatusEffect statusEffect) {
        return switch (statusEffect) {
            case BURNING, POISONED ->
                3; // Damage over time effects last longer
            case FROZEN, STUNNED ->
                2; // Incapacitating effects are shorter
            case BLESSED, CURSED ->
                4; // Buff/debuff effects last longer
            case NORMAL ->
                0; // Normal state has no duration
            default ->
                2; // Default duration for any new effects
        };
    }

    /**
     * Method to check if an entity is dead.
     *
     * @param entity The entity to check.
     * @return true if the entity is dead, false otherwise.
     */
    public static boolean isDead(@NonNull Entity entity) {
        Integer h = entity.getHealth();
        if (h == null)
            return true; // treat null health as not alive
        return h <= 0;
    }

    /**
     * Method to check if an entity has a stuatus effect other than NORMAL.
     *
     * @param entity The entity to check.
     * @return true if the entity has the specified status effect, false
     *         otherwise.
     * @throws DeadEntityException if the entity is dead and cannot have status
     *                             effects.
     */
    public static boolean hasAnyStatusEffect(@NonNull Player entity) throws DeadEntityException {
        if (isDead(entity)) {
            LOGGER.error("Cannot check status effects on a dead entity: {}", entity.getName());
            throw new DeadEntityException("Cannot check status effects on a dead entity.");
        }
        return entity.getStatusEffect() != EntityStatusEffect.NORMAL;
    }

    /**
     * Method to calculate the initiative of an entity and set it in the entity.
     *
     * @param entity The entity to check.
     * @throws DeadEntityException if the entity is dead it can't have
     * @return the initiative value of the entity. initiative.
     */
    public static Integer calculateInitiative(@NonNull Player entity) throws DeadEntityException {
        if (isDead(entity)) {
            LOGGER.error("Cannot calculate initiative for a dead entity: {}", entity.getName());
            throw new DeadEntityException("Cannot calculate initiative for a dead entity.");
        }

        // The initiative is a random number between 1 and 5
        entity.setInitiative(1 + (int) (Math.random() * 5));
        return entity.getInitiative();
    }

    /**
     * Method to loot all items from an entity.
     *
     * @param looter       The entity that is looting.
     * @param entityToLoot The entity to loot from.
     * @throws DeadEntityException if the looter is dead.
     */
    public static void lootAllFrom(@NonNull Entity entityToLoot, @NonNull Entity looter) throws DeadEntityException {
        if (looter.getHealth() <= 0) {
            LOGGER.error("Can't loot if the looter: {} is dead", looter.getName());
            throw new DeadEntityException("A dead entity cannot loot.");
        }

        // Create a copy of the items list to avoid concurrent modification
        List<Item> itemsToLoot = new ArrayList<>(entityToLoot.getInventory().getItems());
        int successfulLoots = 0;
        int failedLoots = 0;

        for (Item item : itemsToLoot) {
            try {
                InventoryService.takeItemFrom(looter.getInventory(), entityToLoot.getInventory(), item);
                successfulLoots++;
                LOGGER.debug("Successfully looted {} from {}", item.getName(), entityToLoot.getName());
            } catch (FullInventoryException e) {
                failedLoots++;
                LOGGER.warn("Looter {} inventory is full, cannot loot {} from {}",
                        looter.getName(), item.getName(), entityToLoot.getName());
                break; // Stop looting if inventory is full
            } catch (ItemNotFoundException e) {
                failedLoots++;
                LOGGER.warn("Item {} not found in {} inventory during looting",
                        item.getName(), entityToLoot.getName());
                // Continue with next item
            }
        }

        // Also transfer coins if the target has any
        if (entityToLoot.getInventory().getCoins() > 0) {
            int coinsToTransfer = entityToLoot.getInventory().getCoins();
            looter.getInventory().setCoins(looter.getInventory().getCoins() + coinsToTransfer);
            entityToLoot.getInventory().setCoins(0);
            LOGGER.info("Transferred {} coins from {} to {}", coinsToTransfer, entityToLoot.getName(),
                    looter.getName());
        }

        LOGGER.info("Looting completed: {} items successfully looted, {} failed from {} to {}",
                successfulLoots, failedLoots, entityToLoot.getName(), looter.getName());
    }

    /**
     * Method to loot a specific item from an entity.
     *
     * @param entityToLoot The entity to loot from.
     * @param looter       The entity that is looting.
     * @param item         The item to loot.
     * @return true if the item was successfully looted, false otherwise.
     * @throws DeadEntityException if the looter is dead.
     */
    public static boolean LootItemFrom(@NonNull Entity entityToLoot, @NonNull Entity looter, @NonNull Item item)
            throws DeadEntityException {
        if (looter.getHealth() <= 0) {
            LOGGER.error("Cannot loot if the looter: {} is dead", looter.getName());
            throw new DeadEntityException("Cannot loot from a dead entity.");
        }

        try {
            InventoryService.takeItemFrom(looter.getInventory(), entityToLoot.getInventory(), item);
            LOGGER.info("Successfully looted {} from {} to {}", item.getName(), entityToLoot.getName(),
                    looter.getName());
            return true;
        } catch (ItemNotFoundException e) {
            LOGGER.warn("Item {} not found in {} inventory during specific loot attempt",
                    item.getName(), entityToLoot.getName());
            return false;
        } catch (FullInventoryException e) {
            LOGGER.warn("Cannot loot {} from {} to {} - looter's inventory is full",
                    item.getName(), entityToLoot.getName(), looter.getName());
            return false;
        }
    }

    /**
     * Method to consume an item from the player's inventory.
     *
     * @param player       The player consuming the item.
     * @param itemPosition The index position of the item in the player's
     *                     inventory.
     * @throws DeadEntityException if the player is dead and cannot consume
     *                             items.
     */
    public static void consumeItem(@NonNull Player player, @NonNull Integer itemPosition) throws DeadEntityException {
        Item item;

        if (isDead(player)) {
            LOGGER.error("Cannot consume item if: {} is dead", player.getName());
            throw new DeadEntityException("Cannot consume item from a dead entity.");
        }

        try {
            item = InventoryService.getItemByIndex(player.getInventory(), itemPosition);
        } catch (ItemNotFoundException e) {
            LOGGER.error("Item not found at position {} in player's inventory: {}. Exception: {}", itemPosition,
                    player.getName(), e.getMessage());
            return;
        }

        // Check if the item position is not an instance of ConsumableItem
        if (!ItemService.isConsumable(item)) {
            LOGGER.error("The item at position {} is not a consumable item.", itemPosition);
            return;
        }

        // Convert the item to a ConsumableItem
        ConsumableItem itemToConsume = (ConsumableItem) item;

        // Log the consumption of the item
        LOGGER.info("Player '{}' is consuming item '{}' at position {}.", player.getName(), itemToConsume.getName(),
                itemPosition);

        // Consume the item (this could be a method in the Item class)
        itemToConsume.getEffect().use(player);

        itemToConsume.setRemainingUses(itemToConsume.getRemainingUses() - 1);
        if (itemToConsume.getRemainingUses() <= 0) {
            // Log the consumption of the item
            LOGGER.info("Item '{}' consumed by player '{}'. No remaining uses left.", itemToConsume.getName(),
                    player.getName());

            // Remove the item from the player's inventory
            // We don't deal with the exception here, because it is already logged in the
            // InventoryService
            // And we already know that the item is a consumable item and it exists in the
            // inventory
            InventoryService.removeItemByIndex(player.getInventory(), itemPosition);

        }

    }

    /**
     * A method that reset the status effect of an entity
     *
     * @param entity the entity to reset the stats
     */
    public static void resetStatusEffect(@NonNull Entity entity) {
        entity.setStatusEffect(EntityStatusEffect.NORMAL);
        entity.setStatusEffectDuration(0);
    }

    /**
     * Decreases the status effect duration by one turn and resets to NORMAL if
     * duration reaches 0. This should be called at the end of each turn for
     * each entity.
     *
     * @param entity The entity whose status effect duration should be
     *               decreased.
     */
    public static void decreaseStatusEffectDuration(@NonNull Entity entity) {
        if (entity.getStatusEffect() != EntityStatusEffect.NORMAL && entity.getStatusEffectDuration() > 0) {
            int newDuration = entity.getStatusEffectDuration() - 1;
            entity.setStatusEffectDuration(newDuration);

            if (newDuration <= 0) {
                LOGGER.info("Status effect {} on {} has expired, resetting to NORMAL",
                        entity.getStatusEffect(), entity.getName());
                resetStatusEffect(entity);
            } else {
                LOGGER.debug("Status effect {} on {} decreased to {} turns remaining",
                        entity.getStatusEffect(), entity.getName(), newDuration);
            }
        }
    }

    /**
     * Checks if an entity can perform actions based on their current status
     * effect.
     *
     * @param entity The entity to check.
     * @return true if the entity can act, false if incapacitated by status
     *         effects.
     * @throws DeadEntityException if the entity is dead.
     */
    public static boolean canAct(@NonNull Entity entity) throws DeadEntityException {
        if (isDead(entity)) {
            throw new DeadEntityException("Dead entities cannot act.");
        }

        // Entities affected by FROZEN or STUNNED cannot act
        return entity.getStatusEffect() != EntityStatusEffect.FROZEN
                && entity.getStatusEffect() != EntityStatusEffect.STUNNED;
    }

}
