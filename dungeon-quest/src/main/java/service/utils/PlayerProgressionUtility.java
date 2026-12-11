package service.utils;

import java.util.HashMap;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.GameConstants;
import datamodel.Monster;
import datamodel.Player;
import datamodel.PlayerClass;
import datamodel.SpecialAbility;
import datamodel.UltimateAbility;
import datamodel.enums.EntityStatusEffect;
import lombok.NonNull;
import service.MaxLevelException;
import service.NotEnoughExperienceException;

/**
 * Handles player progression: experience, leveling, stats, and abilities.
 */
public class PlayerProgressionUtility {

    /**
     * Experience table mapping level to required experience points.
     */
    private static final Map<Integer, Integer> EXPERIENCE_TABLE = new HashMap<>();

    /**
     * LOGGER for tracking player progression events.
     */
    private static final Logger LOGGER = LogManager.getLogger(PlayerProgressionUtility.class);

    // Initialize experience table with exponential growth
    static {
        final double EXP_GROWTH_RATE = 1.5; // Growth rate for exponential experience scaling
        for (int level = 1; level <= GameConstants.MAX_LEVEL; level++) {
            int exp = (int) (GameConstants.EXP_BASE_MULTIPLIER * Math.pow(EXP_GROWTH_RATE, level - 1));
            EXPERIENCE_TABLE.put(level, exp);
        }
    }

    /**
     * Awards experience points to the player and handles level-ups automatically.
     *
     * @param player the player to award experience to
     * @param amount the amount of experience points to award
     * @return true if experience was successfully awarded, false otherwise
     */
    public static boolean gainExperience(@NonNull Player player, @NonNull Integer amount) {
        // You cannot have negative or zero experience gain
        if (amount <= 0) {
            return false;
        }

        // Check if player is already at max level
        if (player.getPlayerClass().getLevel() >= GameConstants.MAX_LEVEL) {
            LOGGER.info("Player {} is already at maximum level and cannot gain more experience.",
                    player.getName());
            return false;
        }

        // add the effective experience to the player
        int currentExp = player.getExperience();
        int newExp = currentExp + amount;
        player.setExperience(newExp);

        // Log the experience gain
        LOGGER.info("Player {} gained {} experience points. Total: {} exp.",
                player.getName(), amount, newExp);

        // Process any resulting level-ups
        processLevelUps(player);

        return true;
    }

    /**
     * Advances the player to the next level if they have sufficient experience.
     *
     * @param player the player to level up
     * @throws MaxLevelException            if the player is already at max level
     * @throws NotEnoughExperienceException if player has insufficient experience
     */
    public static void levelUp(@NonNull Player player) throws MaxLevelException, NotEnoughExperienceException {
        PlayerClass playerClass = player.getPlayerClass();
        int currentLevel = playerClass.getLevel();

        if (currentLevel == GameConstants.MAX_LEVEL) {
            throw new MaxLevelException("Player " + player.getName()
                    + " is already at maximum level: " + GameConstants.MAX_LEVEL);
        }

        if (player.getExperience() < EXPERIENCE_TABLE.get(currentLevel + 1)) {
            throw new NotEnoughExperienceException("Player " + player.getName()
                    + " does not have enough experience to level up. "
                    + "Current EXP: " + player.getExperience()
                    + ", Required EXP: " + EXPERIENCE_TABLE.get(currentLevel + 1));
        }

        // Increase level
        int newLevel = currentLevel + 1;
        playerClass.setLevel(newLevel);

        // Increase base statistics
        increasePlayerStatistics(player);

        // Check for ability unlocks
        processAbilityUnlocks(player);

        // Reset experience after leveling up
        player.setExperience(player.getExperience() - EXPERIENCE_TABLE.get(newLevel));

        // Log the level-up event
        LOGGER.warn("Player {} leveled up to level {}! Updated experience is {} exp.",
                player.getName(), newLevel, player.getExperience());

    }

    /**
     * Unlocks the special ability for the specified player if they have reached
     * the required level. Resets the cooldown to allow immediate use.
     *
     * @param player the player whose special ability should be unlocked
     */
    public static void unlockSpecialAbility(@NonNull Player player) {
        PlayerClass playerClass = player.getPlayerClass();

        playerClass.setSpecialAbilityCooldown(0);

        LOGGER.info("Player {} unlocked special ability at level {}.",
                player.getName(), playerClass.getLevel());

        String classType = playerClass.getDescription();
        switch (classType) {
            case "WARRIOR" -> {
                playerClass.setSpecialAbility(new SpecialAbility() {
                    @Override
                    public boolean activate(Player caster) {
                        // Power Strike: increases warrior's strength temporarily
                        int strengthBonus = 3;
                        LOGGER.info("WARRIOR {} uses Power Strike! Strength increased by {}.", caster.getName(),
                                strengthBonus);
                        caster.setStrength(caster.getStrength() + strengthBonus);
                        return true;
                    }
                });
            }
            case "MAGE" -> {
                playerClass.setSpecialAbility(new SpecialAbility() {
                    @Override
                    public boolean activate(Player caster) {
                        // Mana Surge: recovers a portion of mana
                        int manaRecovery = 10;
                        LOGGER.info("MAGE {} uses Mana Surge! Recovered {} mana.", caster.getName(), manaRecovery);
                        caster.setMana(caster.getMana() + manaRecovery);
                        return true;
                    }
                });
            }
            case "ROGUE" -> {
                playerClass.setSpecialAbility(new SpecialAbility() {
                    @Override
                    public boolean activate(Player caster) {
                        // Quick Strike: provides an initiative bonus
                        int initiativeBonus = 2;
                        LOGGER.info("ROGUE {} uses Quick Strike! Initiative increased by {}.", caster.getName(),
                                initiativeBonus);
                        caster.setInitiative(caster.getInitiative() + initiativeBonus);
                        return true;
                    }
                });
            }
            case "CLERIC" -> {
                playerClass.setSpecialAbility(new SpecialAbility() {
                    @Override
                    public boolean activate(Player caster) {
                        // Minor Heal: restores a small amount of health
                        int healAmount = 15;
                        LOGGER.info("CLERIC {} uses Minor Heal! Health restored by {}.", caster.getName(), healAmount);
                        caster.setHealth(caster.getHealth() + healAmount);
                        return true;
                    }
                });
            }
            default -> {
                // Generic ability for unrecognized classes
                playerClass.setSpecialAbility(new SpecialAbility() {
                    @Override
                    public boolean activate(Player caster) {
                        // Rally: small bonus to all attributes
                        int bonus = 1;
                        LOGGER.info("Player {} uses Rally! All attributes increased by {}.", caster.getName(), bonus);
                        caster.setStrength(caster.getStrength() + bonus);
                        caster.setDefense(caster.getDefense() + bonus);
                        return true;
                    }
                });
            }
        }
    }

    /**
     * Unlocks the ultimate ability for the specified player if they have
     * reached the required level. Sets the ability as usable and resets
     * cooldown.
     *
     * @param player the player whose ultimate ability should be unlocked
     */
    public static void unlockUltimateAbility(@NonNull Player player) {
        PlayerClass playerClass = player.getPlayerClass();

        if (playerClass.getLevel() >= GameConstants.ULTIMATE_ABILITY_UNLOCK_LEVEL) {
            playerClass.setCanUseUltimateAbility(true);
            playerClass.setUltimateAbilityCooldown(0);

            LOGGER.info("Player {} unlocked ultimate ability at level {}.",
                    player.getName(), playerClass.getLevel());

            // Assign ultimate ability based on player class
            String classType = playerClass.getDescription();
            switch (classType) {
                case "WARRIOR" -> {
                    playerClass.setUltimateAbility(new UltimateAbility() {
                        @Override
                        public boolean activate(Player caster) {
                            // Battle Cry: significant strength bonus
                            int strengthBonus = 8;
                            LOGGER.info("WARRIOR {} uses Battle Cry! Strength increased by {}.", caster.getName(),
                                    strengthBonus);
                            caster.setStrength(caster.getStrength() + strengthBonus);
                            return true;
                        }
                    });
                }
                case "MAGE" -> {
                    playerClass.setUltimateAbility(new UltimateAbility() {
                        @Override
                        public boolean activate(Player caster) {
                            // Arcane Brilliance: full mana recovery
                            int maxMana = 50; // assumed max value
                            LOGGER.info("MAGE {} uses Arcane Brilliance! Mana fully restored.", caster.getName());
                            caster.setMana(maxMana);
                            return true;
                        }
                    });
                }
                case "ROGUE" -> {
                    playerClass.setUltimateAbility(new UltimateAbility() {
                        @Override
                        public boolean activate(Player caster) {
                            // Evasion: strong initiative and defense bonus
                            int initiativeBonus = 5;
                            int defenseBonus = 5;
                            LOGGER.info("ROGUE {} uses Evasion! Initiative +{}, Defense +{}.",
                                    caster.getName(), initiativeBonus, defenseBonus);
                            caster.setInitiative(caster.getInitiative() + initiativeBonus);
                            caster.setDefense(caster.getDefense() + defenseBonus);
                            return true;
                        }
                    });
                }
                case "CLERIC" -> {
                    playerClass.setUltimateAbility(new UltimateAbility() {
                        @Override
                        public boolean activate(Player caster) {
                            // Greater Healing: restores a large amount of health
                            int healAmount = 40;
                            LOGGER.info("CLERIC {} uses Greater Healing! Health restored by {}.", caster.getName(),
                                    healAmount);
                            caster.setHealth(caster.getHealth() + healAmount);

                            // Removes any negative status effect
                            if (caster.getStatusEffect() != EntityStatusEffect.NORMAL) {
                                LOGGER.info("Status effect removed from {}.", caster.getName());
                                caster.setStatusEffect(EntityStatusEffect.NORMAL);
                                caster.setStatusEffectDuration(0);
                            }
                            return true;
                        }
                    });
                }
                default -> {
                    // Generic ability for unrecognized classes
                    playerClass.setUltimateAbility(new UltimateAbility() {
                        @Override
                        public boolean activate(Player caster) {
                            // Second Wind: recovers health and mana
                            int healthBonus = 20;
                            int manaBonus = 20;
                            LOGGER.info("Player {} uses Second Wind! Health +{}, Mana +{}.",
                                    caster.getName(), healthBonus, manaBonus);
                            caster.setHealth(caster.getHealth() + healthBonus);
                            caster.setMana(caster.getMana() + manaBonus);
                            return true;
                        }
                    });
                }
            }
        }

    }

    /**
     * Gets experience required for player to reach next level.
     *
     * @param player the player to calculate experience for
     * @return experience needed for next level or player's current experience if at
     *         max level
     */
    public static Integer getRequiredExperience(@NonNull Player player) {
        PlayerClass playerClass = player.getPlayerClass();
        int currentLevel = playerClass.getLevel();

        // At max level, return current experience so progress bar stays full
        if (currentLevel == GameConstants.MAX_LEVEL) {
            return player.getExperience();
        }

        int nextLevel = currentLevel + 1;
        return EXPERIENCE_TABLE.getOrDefault(nextLevel, Integer.MAX_VALUE);
    }

    /**
     * Calculates experience to award for defeating a monster.
     *
     * @param monster the defeated monster
     * @param player  the player who defeated the monster
     * @return the calculated experience points, minimum 10 points
     */
    public static int calculateMonsterExperience(@NonNull Monster monster,
            @NonNull Player player) {
        // Base experience equals monster's damage multiplied by multiplier
        int baseExp = monster.getDamage() * GameConstants.MONSTER_EXP_MULTIPLIER;

        // Level difference modifier (monsters are considered level 1)
        int playerLevel = player.getPlayerClass().getLevel();
        int monsterLevel = 1; // Assumption: all monsters are level 1

        if (playerLevel > monsterLevel + GameConstants.LEVEL_DIFFERENCE_THRESHOLD) {
            // Reduced experience for fighting weak monsters
            baseExp = baseExp / 2;
        } else if (playerLevel < monsterLevel) {
            // Bonus experience for fighting stronger monsters
            baseExp = baseExp * 2;
        }

        // Ensure minimum experience gain
        return Math.max(baseExp, GameConstants.MINIMUM_EXPERIENCE);
    }

    /**
     * Checks if the player can currently use their special ability based on
     * level requirements and cooldown status.
     *
     * @param player the player to check
     * @return true if the special ability is available for use, false otherwise
     */
    public static boolean canUseSpecialAbility(@NonNull Player player) {
        PlayerClass playerClass = player.getPlayerClass();
        return playerClass.getLevel() >= GameConstants.SPECIAL_ABILITY_UNLOCK_LEVEL
                && playerClass.getSpecialAbilityCooldown() <= 0;
    }

    /**
     * Checks if the player can currently use their ultimate ability based on
     * unlock status and cooldown.
     *
     * @param player the player to check
     * @return true if the ultimate ability is available for use, false
     *         otherwise
     */
    public static boolean canUseUltimateAbility(@NonNull Player player) {
        PlayerClass playerClass = player.getPlayerClass();
        return playerClass.canUseUltimateAbility()
                && playerClass.getUltimateAbilityCooldown() <= 0;
    }

    /**
     * Gets player's progression status as formatted string.
     *
     * @param player the player to get progression info for
     * @return formatted string with level, experience, and abilities status
     */
    public static String getProgressionInfo(@NonNull Player player) {
        PlayerClass playerClass = player.getPlayerClass();
        int currentExp = player.getExperience();
        int requiredExp = getRequiredExperience(player);
        int currentLevel = playerClass.getLevel();

        String specialStatus = canUseSpecialAbility(player) ? "Ready"
                : (currentLevel >= GameConstants.SPECIAL_ABILITY_UNLOCK_LEVEL
                        ? "Cooldown"
                        : "Locked");
        String ultimateStatus = canUseUltimateAbility(player) ? "Ready"
                : (playerClass.canUseUltimateAbility()
                        ? "Cooldown"
                        : "Locked");

        return String.format(
                "Level %d | EXP: %d/%d | Special: %s | Ultimate: %s",
                currentLevel,
                currentExp,
                requiredExp == Integer.MAX_VALUE ? currentExp : requiredExp,
                specialStatus,
                ultimateStatus);
    }

    /**
     * Decrements special and ultimate ability cooldowns by 1 (min 0).
     * To be called once per player turn.
     * 
     * @param player the player whose cooldowns to tick
     */
    public static void tickAbilityCooldowns(@NonNull Player player) {
        PlayerClass pc = player.getPlayerClass();
        if (pc == null)
            return;
        int scd = pc.getSpecialAbilityCooldown();
        int ucd = pc.getUltimateAbilityCooldown();
        if (scd > 0)
            pc.setSpecialAbilityCooldown(Math.max(0, scd - 1));
        if (ucd > 0)
            pc.setUltimateAbilityCooldown(Math.max(0, ucd - 1));
    }

    // Private helper methods
    /**
     * Processes multiple level-ups if player has enough experience.
     *
     * @param player the player to process level-ups for
     */
    private static void processLevelUps(@NonNull Player player) {
        int levelsGained = 0;

        while (player.getPlayerClass().getLevel() < GameConstants.MAX_LEVEL
                && player.getExperience() >= getRequiredExperience(player)) {
            try {
                levelUp(player);
                levelsGained++;
            } catch (MaxLevelException e) {
                LOGGER.info("Player {} has reached maximum level: {}",
                        player.getName(), GameConstants.MAX_LEVEL);
                break;
            } catch (NotEnoughExperienceException e) {
                // Unlikely error case - handle gracefully
                LOGGER.warn("Unexpected: Player {} does not have enough experience to level up. "
                        + "Current: {}, Required: {}",
                        player.getName(), player.getExperience(), getRequiredExperience(player));
                break;
            }
        }

        // Special log for multiple level-ups
        if (levelsGained > 1) {
            LOGGER.info("Player {} gained {} levels in a row!",
                    player.getName(), levelsGained);
        }
    }

    /**
     * Increases the player's base statistics when leveling up.
     *
     * @param player the player whose stats should be increased
     */
    private static void increasePlayerStatistics(Player player) {
        // Increase health
        player.setHealth(player.getHealth() + GameConstants.HEALTH_PER_LEVEL);

        // Increase mana
        player.setMana(player.getMana() + GameConstants.MANA_PER_LEVEL);

        // Increase strength
        player.setStrength(player.getStrength() + GameConstants.STRENGTH_PER_LEVEL);

        // Increase defense
        player.setDefense(player.getDefense() + GameConstants.DEFENSE_PER_LEVEL);

        // Log the stat increase
        LOGGER.info("Player {} stats increased at level {}: "
                + "HP+{}, MP+{}, STR+{}, DEF+{}",
                player.getName(), player.getPlayerClass().getLevel(),
                GameConstants.HEALTH_PER_LEVEL, GameConstants.MANA_PER_LEVEL,
                GameConstants.STRENGTH_PER_LEVEL, GameConstants.DEFENSE_PER_LEVEL);
    }

    /**
     * Unlocks abilities when player reaches required levels.
     *
     * @param player the player to check for ability unlocks
     */
    private static void processAbilityUnlocks(Player player) {
        if (player.getPlayerClass().getLevel() == GameConstants.SPECIAL_ABILITY_UNLOCK_LEVEL) {
            unlockSpecialAbility(player);
        }

        if (player.getPlayerClass().getLevel() == GameConstants.ULTIMATE_ABILITY_UNLOCK_LEVEL) {
            unlockUltimateAbility(player);
        }

    }

    /**
     * Default constructor for PlayerProgressionService.
     * This class should not be instantiated.
     */
    private PlayerProgressionUtility() {
        // Utility class
    }
}
