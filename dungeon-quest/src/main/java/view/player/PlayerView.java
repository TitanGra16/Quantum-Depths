package view.player;

import datamodel.Player;
import view.game.GameView;
import view.inventory.InventoryView;
import view.utils.ConsoleColors;
import view.ConsoleView;

/**
 * Utility class for displaying player-related information in the console.
 * Provides methods for showing player status and inventory.
 */
public class PlayerView {

    /**
     * Private constructor to prevent instantiation of this utility class.
     * All methods in this class are static and should be accessed directly.
     */
    private PlayerView() {
        // Utility class
    }

    /**
     * Displays the complete player status with detailed information.
     * This is the main status display method that combines all player information.
     *
     * @param player the player whose status to display
     */
    public static void printPlayerStatus(Player player) {
        GameView.clearPrint();
        System.out.println(
                ConsoleColors.THEME_BORDER + "===============================================" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TITLE + "                PLAYER STATUS" + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_BORDER + "===============================================" + ConsoleColors.RESET);
        System.out.println();

        // Use the detailed statistics method
        displayPlayerStatistics(player);
        displayPlayerSpells(player);
        displayPlayerCondition(player);

        System.out.println(
                ConsoleColors.THEME_BORDER + "===============================================" + ConsoleColors.RESET);
        ConsoleView.pressEnterToContinue();
    }

    /**
     * Displays the player's inventory with detailed equipment information.
     * Combines inventory items and equipment details in one comprehensive view.
     *
     * @param player the player whose inventory to display
     */
    public static void printPlayerInventory(Player player) {
        GameView.clearPrint();
        System.out.println(
                ConsoleColors.THEME_BORDER + "===============================================" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TITLE + "                PLAYER INVENTORY" + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_BORDER + "===============================================" + ConsoleColors.RESET);
        System.out.println();

        // Use InventoryView's consolidated display method
        InventoryView.displayInventory(player);

        System.out.println();
        System.out.println(ConsoleColors.THEME_INFO + "EQUIPMENT STATUS:" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "Equipment details are handled through inventory system."
                + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_WARNING + "Use items from inventory to equip weapons and gear."
                + ConsoleColors.RESET);

        System.out.println(
                ConsoleColors.THEME_BORDER + "===============================================" + ConsoleColors.RESET);
        ConsoleView.pressEnterToContinue();
    }

    /**
     * Displays a compact player status for quick reference.
     *
     * @param player the player to display
     */
    public static void displayQuickPlayerStatus(Player player) {
        String healthColor = ConsoleColors.THEME_SUCCESS; // fallback
        int hp = player.getHealth() == null ? 0 : player.getHealth();
        if (hp > 70)
            healthColor = ConsoleColors.THEME_SUCCESS;
        else if (hp > 30)
            healthColor = ConsoleColors.THEME_WARNING;
        else
            healthColor = ConsoleColors.THEME_ERROR;
        String statusIcon = (player.getHealth() != null && player.getHealth() > 0) ? "[+]" : "[X]";
        System.out.println(healthColor + statusIcon + " " + player.getName() +
                " (" + player.getRace() + " " + player.getPlayerClass().getName() + ")" + ConsoleColors.RESET);
        System.out
                .println(ConsoleColors.THEME_TEXT + "  HP: " + healthColor + player.getHealth() + ConsoleColors.RESET +
                        ConsoleColors.THEME_SUBTITLE + " | MP: " + player.getMana() + ConsoleColors.RESET +
                        ConsoleColors.THEME_WARNING + " | XP: " + player.getExperience() + ConsoleColors.RESET);
    }

    /**
     * Displays detailed player statistics and attributes.
     *
     * @param player the player to display stats for
     */
    public static void displayPlayerStatistics(Player player) {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== DETAILED STATISTICS - " + player.getName() + " ==="
                + ConsoleColors.RESET);
        System.out.println();

        // Basic Info
        System.out.println(ConsoleColors.THEME_INFO + "BASIC INFORMATION:" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "Name: " + player.getName() + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "Race: " + player.getRace() + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_TEXT + "Class: " + player.getPlayerClass().getName() + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_TEXT + "Level: " + player.getPlayerClass().getLevel() + ConsoleColors.RESET);
        System.out.println();

        // Combat Stats
        System.out.println(ConsoleColors.THEME_SUBTITLE + "COMBAT STATISTICS:" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_SUCCESS + "Health: " + player.getHealth() + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_ERROR + "Strength: " + player.getStrength() + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_INFO + "Defense: " + player.getDefense() + ConsoleColors.RESET);
        System.out
                .println(ConsoleColors.THEME_HIGHLIGHT + "Initiative: " + player.getInitiative() + ConsoleColors.RESET);
        System.out.println();

        // Magic Stats
        System.out.println(ConsoleColors.THEME_SUBTITLE + "MAGIC STATISTICS:" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_SUBTITLE + "Mana: " + player.getMana() + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_INFO + "Known Spells: " + player.getKnownSpells().size() + ConsoleColors.RESET);

        // Experience and Position
        System.out.println();
        System.out.println(ConsoleColors.THEME_INFO + "PROGRESSION:" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_WARNING + "Experience: " + player.getExperience() + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "Position: (" + player.getPosition().x + ", "
                + player.getPosition().y + ")" + ConsoleColors.RESET);

        // Status Effects
        if (player.getStatusEffect() != null && !player.getStatusEffect().toString().equals("NORMAL")) {
            System.out.println();
            System.out.println(ConsoleColors.THEME_ERROR + "STATUS EFFECTS:" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.THEME_ERROR + "Effect: " + player.getStatusEffect() + ConsoleColors.RESET);
            System.out.println(ConsoleColors.THEME_WARNING + "Duration: " + player.getStatusEffectDuration() + " turns"
                    + ConsoleColors.RESET);
        }
    }

    /**
     * Displays player's spell information.
     *
     * @param player the player whose spells to display
     */
    public static void displayPlayerSpells(Player player) {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== SPELL GRIMOIRE - " + player.getName() + " ==="
                + ConsoleColors.RESET);
        System.out.println();

        if (player.getKnownSpells().isEmpty()) {
            System.out.println(ConsoleColors.THEME_ERROR + "No spells known." + ConsoleColors.RESET);
            System.out.println(ConsoleColors.THEME_WARNING + "Visit a trainer or find spell scrolls to learn magic!"
                    + ConsoleColors.RESET);
        } else {
            System.out.println(ConsoleColors.THEME_INFO + "Current Mana: " + player.getMana() + ConsoleColors.RESET);
            System.out.println(ConsoleColors.THEME_TEXT + "Known Spells (" + player.getKnownSpells().size() + "):"
                    + ConsoleColors.RESET);
            System.out.println();

            int spellNum = 1;
            for (var spell : player.getKnownSpells()) {
                System.out.println(
                        ConsoleColors.THEME_SUBTITLE + spellNum + ". " + spell.toString() + ConsoleColors.RESET);
                spellNum++;
            }
        }
        System.out.println();
    }

    /**
     * Displays player progression and advancement information.
     *
     * @param player the player whose progression to display
     */
    public static void displayPlayerProgression(Player player) {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== CHARACTER PROGRESSION - " + player.getName() + " ==="
                + ConsoleColors.RESET);
        System.out.println();

        // Current level and class
        System.out.println(ConsoleColors.THEME_INFO + "CURRENT STATUS:" + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_TEXT + "Class: " + player.getPlayerClass().getName() + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_WARNING + "Level: " + player.getPlayerClass().getLevel() + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_SUCCESS + "Experience: " + player.getExperience() + " XP" + ConsoleColors.RESET);

        // Calculate next level XP (simple formula)
        int currentLevel = player.getPlayerClass().getLevel();
        int nextLevelXP = currentLevel * 100; // Simple progression formula
        int xpToNext = nextLevelXP - player.getExperience();

        System.out.println();
        System.out.println(ConsoleColors.THEME_INFO + "PROGRESSION:" + ConsoleColors.RESET);
        if (xpToNext > 0) {
            System.out.println(ConsoleColors.THEME_WARNING + "XP to next level: " + xpToNext + ConsoleColors.RESET);
        } else {
            System.out.println(ConsoleColors.THEME_SUCCESS + "Ready to level up!" + ConsoleColors.RESET);
        }
    }

    /**
     * Displays player's current condition and recommendations.
     *
     * @param player the player to assess
     */
    public static void displayPlayerCondition(Player player) {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== CONDITION ASSESSMENT - " + player.getName() + " ==="
                + ConsoleColors.RESET);
        System.out.println();

        // Health assessment
        String healthStatus;
        String healthColor;
        if (player.getHealth() <= 0) {
            healthStatus = "DEAD - Requires resurrection";
            healthColor = ConsoleColors.THEME_ERROR;
        } else if (player.getHealth() < 25) {
            healthStatus = "CRITICAL - Immediate healing needed";
            healthColor = ConsoleColors.THEME_ERROR;
        } else if (player.getHealth() < 50) {
            healthStatus = "WOUNDED - Healing recommended";
            healthColor = ConsoleColors.THEME_WARNING;
        } else if (player.getHealth() < 80) {
            healthStatus = "INJURED - Minor wounds";
            healthColor = ConsoleColors.THEME_SUCCESS;
        } else {
            healthStatus = "HEALTHY - Ready for action";
            healthColor = ConsoleColors.THEME_SUCCESS;
        }

        System.out
                .println(ConsoleColors.THEME_SUBTITLE + "HEALTH: " + healthColor + healthStatus + ConsoleColors.RESET);

        // Mana assessment
        String manaStatus;
        String manaColor;
        if (player.getMana() == 0) {
            manaStatus = "DEPLETED - No magic available";
            manaColor = ConsoleColors.THEME_ERROR;
        } else if (player.getMana() < 25) {
            manaStatus = "LOW - Conserve magic";
            manaColor = ConsoleColors.THEME_WARNING;
        } else {
            manaStatus = "SUFFICIENT - Magic ready";
            manaColor = ConsoleColors.THEME_SUBTITLE;
        }

        System.out.println(ConsoleColors.THEME_SUBTITLE + "MANA: " + manaColor + manaStatus + ConsoleColors.RESET);

        // Status effects
        if (player.getStatusEffect() != null && !player.getStatusEffect().toString().equals("NORMAL")) {
            System.out.println(ConsoleColors.THEME_ERROR + "STATUS: " + ConsoleColors.THEME_ERROR +
                    "Affected by " + player.getStatusEffect() +
                    " (" + player.getStatusEffectDuration() + " turns remaining)" + ConsoleColors.RESET);
        } else {
            System.out.println(ConsoleColors.THEME_SUCCESS + "STATUS: " + ConsoleColors.THEME_SUCCESS
                    + "No adverse effects" + ConsoleColors.RESET);
        }

        // Recommendations
        System.out.println();
        System.out.println(ConsoleColors.THEME_INFO + "RECOMMENDATIONS:" + ConsoleColors.RESET);
        if (player.getHealth() < 50) {
            System.out.println(ConsoleColors.THEME_ERROR + "- Seek healing or use healing items" + ConsoleColors.RESET);
        }
        if (player.getMana() < 25) {
            System.out.println(
                    ConsoleColors.THEME_SUBTITLE + "- Rest to restore mana or use mana potions" + ConsoleColors.RESET);
        }
        if (player.getHealth() > 80 && player.getMana() > 50) {
            System.out.println(ConsoleColors.THEME_SUCCESS + "- Character is in excellent condition for adventure"
                    + ConsoleColors.RESET);
        }
    }
}
