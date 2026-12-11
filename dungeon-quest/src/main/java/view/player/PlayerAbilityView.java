package view.player;

import datamodel.Player;
import datamodel.PlayerClass;
import lombok.NonNull;
import service.utils.PlayerProgressionUtility;
import view.utils.ConsoleColors;
import view.ConsoleView;
import view.utils.GameInputManager;

/**
 * View class for handling player special and ultimate abilities interface.
 * Provides display and interaction methods for ability management.
 */
public class PlayerAbilityView {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private PlayerAbilityView() {
        // Utility class
    }

    /**
     * Displays the special ability information for a player.
     *
     * @param player the player whose special ability to display
     */
    public static void displaySpecialAbility(Player player) {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== SPECIAL ABILITY ===" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "Player: " + ConsoleColors.THEME_HIGHLIGHT + player.getName()
                + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "Class: " + ConsoleColors.THEME_INFO + player.getPlayerClass()
                + ConsoleColors.RESET);

        String abilityName = getSpecialAbilityName(player.getPlayerClass());
        String abilityDescription = getSpecialAbilityDescription(player.getPlayerClass());

        System.out.println(ConsoleColors.THEME_TEXT + "Special Ability: " + ConsoleColors.THEME_INFO + abilityName
                + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_MUTED + "Description: " + abilityDescription + ConsoleColors.RESET);

        // Check availability
        boolean canUse = PlayerProgressionUtility.canUseSpecialAbility(player);
        String status = canUse ? ConsoleColors.THEME_SUCCESS + "AVAILABLE" : ConsoleColors.THEME_ERROR + "ON COOLDOWN";
        System.out.println(ConsoleColors.THEME_TEXT + "Status: " + status + ConsoleColors.RESET);

        if (!canUse) {
            int cooldown = player.getPlayerClass().getSpecialAbilityCooldown();
            System.out.println(
                    ConsoleColors.THEME_WARNING + "Cooldown remaining: " + cooldown + " turns" + ConsoleColors.RESET);
        }

        System.out.println(ConsoleColors.THEME_BORDER + "=================================" + ConsoleColors.RESET);
    }

    /**
     * Displays the ultimate ability information for a player.
     *
     * @param player the player whose ultimate ability to display
     */
    public static void displayUltimateAbility(Player player) {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== ULTIMATE ABILITY ===" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "Player: " + ConsoleColors.THEME_HIGHLIGHT + player.getName()
                + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "Class: " + ConsoleColors.THEME_INFO + player.getPlayerClass()
                + ConsoleColors.RESET);

        String abilityName = getUltimateAbilityName(player.getPlayerClass());
        String abilityDescription = getUltimateAbilityDescription(player.getPlayerClass());

        System.out.println(ConsoleColors.THEME_TEXT + "Ultimate Ability: " + ConsoleColors.THEME_INFO + abilityName
                + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_MUTED + "Description: " + abilityDescription + ConsoleColors.RESET);

        // Check if unlocked
        boolean isUnlocked = player.getPlayerClass().getUltimateAbility() != null;
        if (!isUnlocked) {
            System.out.println(ConsoleColors.THEME_ERROR + "Status: NOT UNLOCKED" + ConsoleColors.RESET);
            int requiredLevel = 5; // Default unlock level
            System.out.println(ConsoleColors.THEME_WARNING + "Unlock at level: " + requiredLevel + ConsoleColors.RESET);
            System.out.println(ConsoleColors.THEME_WARNING + "Current level: " + player.getPlayerClass().getLevel()
                    + ConsoleColors.RESET);
        } else {
            boolean canUse = PlayerProgressionUtility.canUseUltimateAbility(player);
            String status = canUse ? ConsoleColors.THEME_SUCCESS + "AVAILABLE"
                    : ConsoleColors.THEME_ERROR + "ON COOLDOWN";
            System.out.println(ConsoleColors.THEME_TEXT + "Status: " + status + ConsoleColors.RESET);

            if (!canUse) {
                int cooldown = player.getPlayerClass().getUltimateAbilityCooldown();
                System.out.println(ConsoleColors.THEME_WARNING + "Cooldown remaining: " + cooldown + " turns"
                        + ConsoleColors.RESET);
            }
        }

        System.out.println(ConsoleColors.THEME_BORDER + "=================================" + ConsoleColors.RESET);
    }

    /**
     * Shows the ability selection menu for combat.
     *
     * @param player the player selecting abilities
     * @return 1 for special ability, 2 for ultimate ability, 0 for cancel
     */
    public static int showAbilitySelectionMenu(Player player) {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== ABILITY MENU ===" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "Player: " + ConsoleColors.THEME_HIGHLIGHT + player.getName()
                + ConsoleColors.RESET);
        System.out.println();

        // Special Ability
        boolean canUseSpecial = PlayerProgressionUtility.canUseSpecialAbility(player);
        String specialStatus = canUseSpecial ? ConsoleColors.THEME_SUCCESS + "[OK]"
                : ConsoleColors.THEME_ERROR + "[NO]";
        String specialName = getSpecialAbilityName(player.getPlayerClass());
        System.out.println(ConsoleColors.THEME_TEXT + "1. " + ConsoleColors.THEME_INFO + specialName + " "
                + specialStatus + ConsoleColors.RESET);

        // Ultimate Ability
        boolean hasUltimate = player.getPlayerClass().getUltimateAbility() != null;
        boolean canUseUltimate = hasUltimate && PlayerProgressionUtility.canUseUltimateAbility(player);
        String ultimateStatus;
        if (!hasUltimate) {
            ultimateStatus = ConsoleColors.THEME_MUTED + "[LOCKED]";
        } else {
            ultimateStatus = canUseUltimate ? ConsoleColors.THEME_SUCCESS + "[OK]" : ConsoleColors.THEME_ERROR + "[NO]";
        }
        String ultimateName = getUltimateAbilityName(player.getPlayerClass());
        System.out.println(ConsoleColors.THEME_TEXT + "2. " + ConsoleColors.THEME_INFO + ultimateName + " "
                + ultimateStatus + ConsoleColors.RESET);

        System.out.println();
        System.out.println(ConsoleColors.THEME_TEXT + "3. View ability details" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "4. Cancel" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_BORDER + "========================" + ConsoleColors.RESET);

        return GameInputManager.readInt("-> Choose ability: ", 1, 4);
    }

    /**
     * Shows detailed information about both abilities.
     *
     * @param player the player whose abilities to show
     */
    public static void showAbilityDetails(@NonNull Player player) {
        displaySpecialAbility(player);
        displayUltimateAbility(player);
        ConsoleView.pressEnterToContinue();
    }

    /**
     * Confirms ability usage.
     *
     * @param abilityName the name of the ability to confirm
     * @return true if confirmed, false if cancelled
     */
    public static boolean confirmAbilityUsage(@NonNull String abilityName) {
        System.out.println(ConsoleColors.THEME_WARNING + "Use " + abilityName + "? This will end your turn."
                + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "1. Yes, use ability" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "2. No, cancel" + ConsoleColors.RESET);

        int choice = GameInputManager.readInt("-> Confirm: ", 1, 2);
        return choice == 1;
    }

    /**
     * Shows the result of ability usage.
     *
     * @param player      the player who used the ability
     * @param abilityName the name of the ability used
     * @param success     whether the ability was successful
     */
    public static void showAbilityResult(@NonNull Player player, @NonNull String abilityName, boolean success) {
        if (success) {
            System.out.println(ConsoleColors.THEME_SUCCESS + "[SUCCESS] " + player.getName() + " successfully uses "
                    + abilityName + "!" + ConsoleColors.RESET);
        } else {
            System.out.println(ConsoleColors.THEME_ERROR + "[FAILED] " + player.getName() + " failed to use "
                    + abilityName + "!" + ConsoleColors.RESET);
        }
        ConsoleView.pressEnterToContinue();
    }

    // Helper methods for ability names and descriptions

    /**
     * Gets the special ability name for a player class.
     *
     * @param playerClass the player class
     * @return the special ability name
     */
    public static String getSpecialAbilityName(@NonNull PlayerClass playerClass) {
        return switch (playerClass.getName().toUpperCase()) {
            case "WARRIOR" -> "Power Strike";
            case "MAGE" -> "Mana Surge";
            case "ROGUE" -> "Quick Strike";
            case "CLERIC" -> "Minor Heal";
            case "PALADIN" -> "Divine Shield";
            default -> "Unknown Ability";
        };
    }

    /**
     * Gets the ultimate ability name for a player class.
     *
     * @param playerClass the player class
     * @return the ultimate ability name
     */
    public static String getUltimateAbilityName(@NonNull PlayerClass playerClass) {
        return switch (playerClass.getName().toUpperCase()) {
            case "WARRIOR" -> "Battle Cry";
            case "MAGE" -> "Arcane Brilliance";
            case "ROGUE" -> "Shadow Step";
            case "CLERIC" -> "Divine Intervention";
            case "PALADIN" -> "Divine Justice";
            default -> "Unknown Ultimate";
        };
    }

    /**
     * Gets the special ability description for a player class.
     *
     * @param playerClass the player class
     * @return the special ability description
     */
    private static String getSpecialAbilityDescription(@NonNull PlayerClass playerClass) {
        return switch (playerClass.getName().toUpperCase()) {
            case "WARRIOR" -> "Enhances combat prowess with strength and defensive bonuses.";
            case "MAGE" -> "Recovers mana while providing temporary physical enhancement.";
            case "ROGUE" -> "Swift strike that boosts agility and combat effectiveness.";
            case "CLERIC" -> "Divine healing that restores health with protective blessings.";
            case "PALADIN" -> "Holy shield that enhances defense while providing minor healing.";
            default -> "No description available.";
        };
    }

    /**
     * Gets the ultimate ability description for a player class.
     *
     * @param playerClass the player class
     * @return the ultimate ability description
     */
    private static String getUltimateAbilityDescription(@NonNull PlayerClass playerClass) {
        return switch (playerClass.getName().toUpperCase()) {
            case "WARRIOR" -> "Massive strength boost and health restoration for devastating combat.";
            case "MAGE" -> "Full mana restoration and temporary physical enhancement.";
            case "ROGUE" -> "Extreme agility boost with defensive enhancement and minor healing.";
            case "CLERIC" -> "Powerful divine healing that cleanses all negative effects.";
            case "PALADIN" -> "Balanced divine enhancement to all combat abilities with healing.";
            default -> "No description available.";
        };
    }
}
