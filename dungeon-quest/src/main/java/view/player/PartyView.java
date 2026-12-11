package view.player;

import datamodel.Party;
import datamodel.Player;
import view.utils.ConsoleColors;
import view.ConsoleView;
import view.game.GameView;

/**
 * View class for displaying party-related information and interactions.
 * Handles the console interface for party management and overview.
 */
public class PartyView {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private PartyView() {
        // Utility class
    }

    /**
     * Displays a comprehensive overview of the entire party.
     *
     * @param party the party to display
     */
    public static void displayPartyOverview(Party party) {
        GameView.clearPrint();
        System.out.println(
                ConsoleColors.THEME_TITLE + "================================================" + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_TITLE + "                 PARTY STATUS                  " + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.THEME_TITLE + "================================================" + ConsoleColors.RESET);
        System.out.println();

        if (party.getPlayers().isEmpty()) {
            System.out.println(ConsoleColors.THEME_ERROR + "   [!] No players in the party!" + ConsoleColors.RESET);
            return;
        }

        System.out.println(ConsoleColors.THEME_TEXT + "   Party Size: " + party.getPlayers().size()
                + " adventurers ready for battle" + ConsoleColors.RESET);
        System.out.println();

        int playerNum = 1;
        for (Player player : party.getPlayers()) {
            displayPlayerSummary(player, playerNum);
            if (playerNum < party.getPlayers().size()) {
                System.out.println(ConsoleColors.THEME_BORDER + "   " + "-".repeat(44) + ConsoleColors.RESET);
            }
            playerNum++;
        }

        System.out.println();
        // Party statistics
        displayPartyStatistics(party);

        System.out.println(
                ConsoleColors.THEME_TITLE + "===============================================" + ConsoleColors.RESET);
        ConsoleView.pressEnterToContinue();
    }

    /**
     * Displays a summary of a single player within the party context.
     *
     * @param player       the player to display
     * @param playerNumber the player's number in the party
     */
    public static void displayPlayerSummary(Player player, int playerNumber) {
        // Player header with clean formatting
        System.out.println("   " + ConsoleColors.THEME_HIGHLIGHT + "[" + playerNumber + "] " + player.getName()
                + ConsoleColors.RESET +
                " (" + ConsoleColors.THEME_INFO + player.getRace() + " " + player.getPlayerClass().getName()
                + ConsoleColors.RESET + ")");

        // Health status with visual indicator
        String healthStatus = getHealthStatus(player.getHealth());
        String healthColor = getHealthColor(player.getHealth());
        System.out.println(
                "       " + healthColor + "Health: " + player.getHealth() + " " + healthStatus + ConsoleColors.RESET);

        // Core combat stats
        System.out.println(
                "       " + ConsoleColors.THEME_ERROR + "Attack: " + player.getStrength() + ConsoleColors.RESET +
                        " | " + ConsoleColors.THEME_INFO + "Defense: " + player.getDefense() + ConsoleColors.RESET +
                        " | " + ConsoleColors.THEME_INFO + "Mana: " + player.getMana() + ConsoleColors.RESET);

        // Experience and initiative
        System.out.println("       " + ConsoleColors.THEME_INFO + "Experience: " + player.getExperience()
                + ConsoleColors.RESET +
                " | " + ConsoleColors.THEME_HIGHLIGHT + "Initiative: " + player.getInitiative() + ConsoleColors.RESET);

        // Status effects if any
        if (player.getStatusEffect() != null && !player.getStatusEffect().toString().equals("NORMAL")) {
            System.out.println("       " + ConsoleColors.THEME_ERROR + ">>> " + player.getStatusEffect() +
                    " (" + player.getStatusEffectDuration() + " turns remaining)" + ConsoleColors.RESET);
        }

        System.out.println();
    }

    /**
     * Gets health status text based on health value.
     */
    private static String getHealthStatus(int health) {
        if (health <= 0)
            return "[DEAD]";
        if (health < 25)
            return "[CRITICAL]";
        if (health < 50)
            return "[WOUNDED]";
        if (health < 75)
            return "[INJURED]";
        return "[HEALTHY]";
    }

    /**
     * Gets color for health display based on health value.
     */
    private static String getHealthColor(int health) {
        if (health <= 0)
            return ConsoleColors.RED_BOLD;
        if (health < 25)
            return ConsoleColors.RED;
        if (health < 50)
            return ConsoleColors.YELLOW;
        if (health < 75)
            return ConsoleColors.YELLOW;
        return ConsoleColors.GREEN;
    }

    /**
     * Displays party-wide statistics and information.
     *
     * @param party the party to analyze
     */
    public static void displayPartyStatistics(Party party) {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "   PARTY SUMMARY" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "   " + "-".repeat(20) + ConsoleColors.RESET);

        // Calculate party condition
        int aliveMembers = 0;
        int totalHP = 0;
        int totalMana = 0;
        int totalStrength = 0;
        int totalDefense = 0;
        int healthyMembers = 0;
        int injuredMembers = 0;
        int criticalMembers = 0;

        for (Player player : party.getPlayers()) {
            if (player.getHealth() != null && player.getHealth() > 0) {
                aliveMembers++;
                int hp = player.getHealth() == null ? 0 : player.getHealth();
                if (hp >= 75)
                    healthyMembers++;
                else if (hp >= 25)
                    injuredMembers++;
                else
                    criticalMembers++;
            }
            totalHP += player.getHealth();
            totalMana += player.getMana();
            totalStrength += player.getStrength();
            totalDefense += player.getDefense();
        }

        int partySize = party.getPlayers().size();

        // Party condition summary
        String partyCondition;
        String conditionColor;
        if (aliveMembers == 0) {
            partyCondition = "DEFEATED";
            conditionColor = ConsoleColors.THEME_ERROR;
        } else if (criticalMembers > 0) {
            partyCondition = "CRITICAL - Need healing!";
            conditionColor = ConsoleColors.THEME_ERROR;
        } else if (injuredMembers > partySize / 2) {
            partyCondition = "WOUNDED - Consider resting";
            conditionColor = ConsoleColors.THEME_WARNING;
        } else if (healthyMembers == partySize) {
            partyCondition = "EXCELLENT - Ready for battle";
            conditionColor = ConsoleColors.THEME_SUCCESS;
        } else {
            partyCondition = "GOOD - Party is stable";
            conditionColor = ConsoleColors.THEME_SUCCESS;
        }

        System.out.println("   " + conditionColor + "Condition: " + partyCondition + ConsoleColors.RESET);
        System.out.println("   " + ConsoleColors.THEME_TEXT + "Members: " + aliveMembers + "/" + partySize + " alive"
                + ConsoleColors.RESET);

        if (partySize > 0) {
            System.out.println("   " + ConsoleColors.THEME_SUCCESS + "Total HP: " + totalHP + ConsoleColors.RESET +
                    " | " + ConsoleColors.THEME_INFO + "Total Mana: " + totalMana + ConsoleColors.RESET);
            System.out.println(
                    "   " + ConsoleColors.THEME_ERROR + "Combat Power: " + totalStrength + ConsoleColors.RESET +
                            " | " + ConsoleColors.THEME_INFO + "Defense: " + totalDefense + ConsoleColors.RESET);
        }

        System.out.println();
    }

    /**
     * Displays the party's overall condition and readiness for adventure.
     *
     * @param party the party to assess
     */
    public static void displayPartyCondition(Party party) {
        System.out.println(ConsoleColors.THEME_SUCCESS + "PARTY CONDITION ASSESSMENT:" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "===========================" + ConsoleColors.RESET);

        int healthyMembers = 0;
        int injuredMembers = 0;
        int criticalMembers = 0;
        int deadMembers = 0;

        for (Player player : party.getPlayers()) {
            if (player.getHealth() <= 0) {
                deadMembers++;
            } else if (player.getHealth() < 30) {
                criticalMembers++;
            } else if (player.getHealth() < 70) {
                injuredMembers++;
            } else {
                healthyMembers++;
            }
        }

        System.out.println(ConsoleColors.THEME_SUCCESS + "Healthy members: " + healthyMembers + ConsoleColors.RESET);
        if (injuredMembers > 0) {
            System.out
                    .println(ConsoleColors.THEME_WARNING + "Injured members: " + injuredMembers + ConsoleColors.RESET);
        }
        if (criticalMembers > 0) {
            System.out.println(
                    ConsoleColors.THEME_ERROR + "Critical condition: " + criticalMembers + ConsoleColors.RESET);
        }
        if (deadMembers > 0) {
            System.out.println(ConsoleColors.THEME_ERROR + "Dead members: " + deadMembers + ConsoleColors.RESET);
        }

        // Overall readiness assessment
        String readinessLevel;
        String readinessColor;
        if (deadMembers > party.getPlayers().size() / 2) {
            readinessLevel = "CRITICAL - Party heavily damaged";
            readinessColor = ConsoleColors.THEME_ERROR;
        } else if (criticalMembers > 0 || injuredMembers > party.getPlayers().size() / 2) {
            readinessLevel = "WOUNDED - Consider resting";
            readinessColor = ConsoleColors.THEME_WARNING;
        } else if (healthyMembers == party.getPlayers().size()) {
            readinessLevel = "EXCELLENT - Ready for adventure";
            readinessColor = ConsoleColors.THEME_SUCCESS;
        } else {
            readinessLevel = "GOOD - Party in decent condition";
            readinessColor = ConsoleColors.THEME_SUCCESS;
        }

        System.out.println();
        System.out.println(readinessColor + "Party Readiness: " + readinessLevel + ConsoleColors.RESET);
    }

    /**
     * Displays a compact party status suitable for quick reference during gameplay.
     * This is the main display used during combat and exploration.
     *
     * @param party the party to display
     */
    public static void displayQuickPartyStatus(Party party) {
        System.out.println();
        System.out.println(ConsoleColors.THEME_SUBTITLE + "=== PARTY STATUS ===" + ConsoleColors.RESET);

        if (party.getPlayers().isEmpty()) {
            System.out.println(ConsoleColors.THEME_ERROR + "No party members!" + ConsoleColors.RESET);
            return;
        }

        int memberNum = 1;
        for (Player player : party.getPlayers()) {
            // Status indicator based on health
            String statusIcon;
            String healthColor;

            if (player.getHealth() <= 0) {
                statusIcon = "[DEAD]";
                healthColor = ConsoleColors.THEME_ERROR;
            } else if (player.getHealth() < 25) {
                statusIcon = "[CRIT]";
                healthColor = ConsoleColors.THEME_ERROR;
            } else if (player.getHealth() < 50) {
                statusIcon = "[HURT]";
                healthColor = ConsoleColors.THEME_WARNING;
            } else if (player.getHealth() < 75) {
                statusIcon = "[OK]  ";
                healthColor = ConsoleColors.THEME_WARNING;
            } else {
                statusIcon = "[GOOD]";
                healthColor = ConsoleColors.THEME_SUCCESS;
            }

            // Display player info in one clean line
            System.out.println(healthColor + statusIcon + ConsoleColors.RESET + " " +
                    ConsoleColors.THEME_HIGHLIGHT + memberNum + ". " + player.getName() + ConsoleColors.RESET +
                    " | HP:" + healthColor + String.format("%3d", player.getHealth()) + ConsoleColors.RESET +
                    " | MP:" + ConsoleColors.THEME_INFO + String.format("%3d", player.getMana()) + ConsoleColors.RESET +
                    " | ATK:" + ConsoleColors.THEME_ERROR + String.format("%3d", player.getStrength())
                    + ConsoleColors.RESET);

            memberNum++;
        }

        // Quick party summary
        int aliveCount = 0;
        int totalHealth = 0;
        for (Player player : party.getPlayers()) {
            if (player.getHealth() != null && player.getHealth() > 0)
                aliveCount++;
            totalHealth += player.getHealth();
        }

        String partyStatus = aliveCount + "/" + party.getPlayers().size() + " alive";
        String statusColor = aliveCount == party.getPlayers().size() ? ConsoleColors.THEME_SUCCESS
                : aliveCount > party.getPlayers().size() / 2 ? ConsoleColors.THEME_WARNING : ConsoleColors.THEME_ERROR;

        System.out.println(ConsoleColors.THEME_BORDER + "---" + ConsoleColors.RESET);
        System.out.println(statusColor + "Party: " + partyStatus + ConsoleColors.RESET +
                " | Total HP: " + ConsoleColors.THEME_SUCCESS + totalHealth + ConsoleColors.RESET);
        System.out.println();
    }

    /**
     * Displays party status optimized for combat situations.
     * Shows essential combat information in a clear, compact format.
     *
     * @param party the party in combat
     */
    public static void displayCombatStatus(Party party) {
        System.out.println();
        System.out.println(ConsoleColors.THEME_ERROR + "=== COMBAT STATUS ===" + ConsoleColors.RESET);

        for (Player player : party.getPlayers()) {
            if (player.getHealth() <= 0) {
                System.out.println(ConsoleColors.THEME_ERROR + "[FALLEN] " + player.getName() +
                        " - Cannot act this turn" + ConsoleColors.RESET);
            } else {
                String readiness = "";
                if (player.getHealth() < 25) {
                    readiness = ConsoleColors.THEME_ERROR + " [CRITICAL - Near death!]" + ConsoleColors.RESET;
                } else if (player.getHealth() < 50) {
                    readiness = ConsoleColors.THEME_WARNING + " [WOUNDED - Be careful!]" + ConsoleColors.RESET;
                } else {
                    readiness = ConsoleColors.THEME_SUCCESS + " [READY]" + ConsoleColors.RESET;
                }

                System.out.println(ConsoleColors.THEME_HIGHLIGHT + player.getName() + ConsoleColors.RESET + readiness);
                System.out.println(
                        "  Health: " + getHealthColor(player.getHealth()) + player.getHealth() + ConsoleColors.RESET +
                                " | Mana: " + ConsoleColors.THEME_INFO + player.getMana() + ConsoleColors.RESET +
                                " | Attack: " + ConsoleColors.THEME_ERROR + player.getStrength() + ConsoleColors.RESET);

                // Show status effects in combat
                if (player.getStatusEffect() != null && !player.getStatusEffect().toString().equals("NORMAL")) {
                    System.out
                            .println("  " + ConsoleColors.THEME_ERROR + ">>> AFFECTED BY: " + player.getStatusEffect() +
                                    " (" + player.getStatusEffectDuration() + " turns)" + ConsoleColors.RESET);
                }
                System.out.println();
            }
        }

        System.out.println(ConsoleColors.THEME_BORDER + "--- End Combat Status ---" + ConsoleColors.RESET);
        System.out.println();
    }
}
