package view.combat;

import java.util.List;
import java.util.Map;

import datamodel.Entity;
import datamodel.Monster;
import datamodel.Party;
import datamodel.Player;
import datamodel.Turn;
import view.turn.TurnView;
import view.ConsoleView;
import view.utils.ConsoleColors;

/**
 * CombatView class for the Dungeon Quest application.
 * Handles console-based combat interactions and displays combat information to
 * the user.
 */
public class CombatView {

    /**
     * Private constructor to prevent instantiation of this utility class.
     * All methods in this class are static and should be accessed directly.
     */
    private CombatView() {
        // Utility class
    }

    /**
     * Shows the detailed attack interface using AttackView.
     *
     * @param player the player performing the attack
     * @param target the monster being attacked
     */
    public static void showDetailedAttackInterface(Player player, Monster target) {
        AttackView.showAttackMenu(player, target);
    }

    /**
     * Shows the detailed spell interface using SpellView.
     *
     * @param caster the player casting the spell
     * @param target the target player
     */
    public static void showDetailedSpellInterface(Player caster, Player target) {
        SpellView.showSpellMenu(caster, target);
    }

    /**
     * Shows combat status for both attacker and defender.
     *
     * @param attacker the attacking entity
     * @param defender the defending entity
     */
    public static void showCombatStatus(Entity attacker, Entity defender) {
        System.out.println(ConsoleColors.THEME_BORDER + "\n=== COMBAT STATUS ===" + ConsoleColors.RESET);

        // Show attacker status
        System.out.println(ConsoleColors.THEME_SUCCESS + attacker.getName() + " (You):" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "  Health: " + ConsoleColors.RED + attacker.getHealth()
                + ConsoleColors.RESET);
        if (attacker instanceof Player) {
            Player player = (Player) attacker;
            System.out.println(ConsoleColors.THEME_TEXT + "  Mana: " + ConsoleColors.THEME_INFO + player.getMana()
                    + ConsoleColors.RESET);
        }

        // Show defender status
        System.out.println(ConsoleColors.THEME_ERROR + defender.getName() + " (Enemy):" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "  Health: " + ConsoleColors.RED + defender.getHealth()
                + ConsoleColors.RESET);

        ConsoleView.pressEnterToContinue();
    }

    /**
     * Shows enhanced combat preview with tactical analysis.
     *
     * @param alivePlayers list of alive players
     * @param monsters     list of monsters
     */
    public static void showEnhancedCombatPreview(List<Player> alivePlayers, List<Monster> monsters) {
        TurnView.showEnhancedCombatPreview(alivePlayers, monsters);
    }

    /**
     * Shows enhanced turn order display.
     *
     * @param turn the turn object containing turn order
     */
    public static void showEnhancedTurnOrder(Turn turn) {
        TurnView.showEnhancedTurnOrder(turn);
    }

    /**
     * Shows combat encounter warning messages.
     */
    public static void showCombatEncounterWarning() {
        ConsoleView.boxedTitle("COMBAT ENCOUNTER DETECTED!", ConsoleColors.THEME_ERROR);
        TurnView.pauseShort();
    }

    /**
     * Shows combat preparation message.
     */
    public static void showCombatPreparation() {
        System.out.println(
                ConsoleColors.THEME_WARNING + "\nPrepare for battle! Press Enter when ready..." + ConsoleColors.RESET);
    }

    /**
     * Shows combat initialization message.
     */
    public static void showCombatInitialization() {
        ConsoleView.boxedTitle("INITIALIZING COMBAT", ConsoleColors.THEME_SUBTITLE);
    }

    /**
     * Shows combat begins message.
     */
    public static void showCombatBegins() {
        ConsoleView.boxedTitle("COMBAT BEGINS", ConsoleColors.THEME_ERROR);
    }

    /**
     * Shows combat victory message.
     */
    public static void showCombatVictory() {
        ConsoleView.boxedTitle("VICTORY! All enemies defeated!", ConsoleColors.THEME_SUCCESS);
    }

    /**
     * Shows combat continuation message.
     */
    public static void showCombatContinues() {
        System.out
                .println(ConsoleColors.THEME_ERROR + "Some enemies remain... Combat continues!" + ConsoleColors.RESET);
    }

    /**
     * Shows post-combat status header.
     */
    public static void showPostCombatStatus() {
        ConsoleView.header("POST-COMBAT STATUS", ConsoleColors.THEME_BORDER);
    }

    /**
     * Shows a concise victory summary with XP gains and loot availability.
     *
     * @param party         the party that won
     * @param xpGains       map of player name -> XP gained in this combat
     * @param lootAvailable whether there is loot to distribute
     */
    public static void showVictorySummary(Party party, Map<String, Integer> xpGains, boolean lootAvailable) {
        ConsoleView.boxedTitle("VICTORY SUMMARY", ConsoleColors.THEME_SUCCESS);

        // XP gains per player in party order
        System.out.println(ConsoleColors.THEME_TEXT + "Experience gains:" + ConsoleColors.RESET);
        party.getPlayers().forEach(p -> {
            int gained = xpGains != null ? xpGains.getOrDefault(p.getName(), 0) : 0;
            int total = p.getExperience() == null ? 0 : p.getExperience();
            String line = String.format("  - %s: +%d XP (total: %d)", p.getName(), gained, total);
            System.out.println((gained > 0 ? ConsoleColors.THEME_HIGHLIGHT : ConsoleColors.THEME_MUTED) + line
                    + ConsoleColors.RESET);
        });

        ConsoleView.divider();
        String lootMsg = lootAvailable ? "Loot available: YES" : "Loot available: NO";
        String lootColor = lootAvailable ? ConsoleColors.THEME_SUCCESS : ConsoleColors.THEME_ERROR;
        System.out.println(lootColor + lootMsg + ConsoleColors.RESET);
        if (lootAvailable) {
            System.out.println(ConsoleColors.THEME_MUTED + "Loot distribution will start now." + ConsoleColors.RESET);
        }
        TurnView.pauseShort();
    }
}