package view.turn;

import java.util.List;
import java.util.Set;

import datamodel.Monster;
import datamodel.Player;
import datamodel.PlayerClass;
import datamodel.Spell;
import datamodel.Turn;
import datamodel.GameConstants;
import datamodel.Weapon;
import lombok.NonNull;
import service.impl.GameManager;
import service.utils.PlayerProgressionUtility;
import view.ConsoleView;
import view.utils.ConsoleColors;

/**
 * View class for handling turn-based game interface.
 * Separates turn presentation logic from business logic in TurnService.
 */
public class TurnView {

    private TurnView() {
        // Utility class
    }

    // ===== Pacing & animation config =====
    private static final int PAUSE_SHORT_MS = 500;

    /** Short pause for UI pacing. */
    public static void pauseShort() {
        try {
            Thread.sleep(PAUSE_SHORT_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }



    /**
     * Shows monster selection menu and returns user choice.
     * Displays list of monsters with health info.
     *
     * @param monsters list of monsters to choose from
     * @return selected monster index (0-based) or -1 if cancelled
     */
    public static int selectTargetMonster(@NonNull List<Monster> monsters) {
        if (monsters.isEmpty()) {
            System.out.println(ConsoleColors.THEME_WARNING + "No monsters available to target." + ConsoleColors.RESET);
            return -1;
        }

        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== SELECT TARGET ===" + ConsoleColors.RESET);
        for (int i = 0; i < monsters.size(); i++) {
            Monster monster = monsters.get(i);
            System.out.println(ConsoleColors.THEME_TEXT + (i + 1) + ". " + monster.getName() +
                               " (HP: " + ConsoleView.colorizeByHealth(monster.getHealth(), String.valueOf(monster.getHealth()))
                               + ConsoleColors.THEME_TEXT + ")" +
                               ConsoleColors.RESET);
        }

        return GameManager.getMonsterChoice(monsters);
    }

    /**
     * Shows spell selection menu and returns user choice.
     * Displays spells with mana costs and availability.
     *
     * @param player the player selecting a spell
     * @return selected spell or null if cancelled
     */
    public static Spell selectSpell(@NonNull Player player) {
        Set<Spell> spellsSet = player.getKnownSpells();

        if (spellsSet.isEmpty()) {
            System.out.println(ConsoleColors.THEME_WARNING + "You don't know any spells." + ConsoleColors.RESET);
            return null;
        }

        List<Spell> spells = spellsSet.stream().toList();
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== SELECT SPELL ===" + ConsoleColors.RESET);

        for (int i = 0; i < spells.size(); i++) {
            Spell spell = spells.get(i);
            boolean ok = player.getMana() >= spell.getManaRequired();
            String manaStatus = ok ? ConsoleColors.THEME_SUCCESS + "[OK]" + ConsoleColors.RESET
                                : ConsoleColors.THEME_ERROR + "[NO]" + ConsoleColors.RESET;

            System.out.println(ConsoleColors.THEME_TEXT + (i + 1) + ". " + spell.getName() +
                               " (Mana: " + spell.getManaRequired() + ") " + manaStatus);
            System.out.println(ConsoleColors.THEME_MUTED + "   " + spell.getDescription() + ConsoleColors.RESET);
        }

        return GameManager.getSpellChoice(player);
    }

    /** Shows successful action messages. */
    public static void showSuccessMessage(String message) {
        System.out.println(ConsoleColors.THEME_SUCCESS + message + ConsoleColors.RESET);
    }

    /**
     * Shows error messages.
     *
     * @param message the error message to display
     */
    public static void showErrorMessage(String message) {
        System.out.println(ConsoleColors.THEME_ERROR + message + ConsoleColors.RESET);
    }

    /** Shows informational messages. */
    public static void showInfoMessage(String message) {
        System.out.println(ConsoleColors.THEME_INFO + message + ConsoleColors.RESET);
    }

    /**
     * Shows game over messages.
     *
     * @param message the game over message
     */
    public static void showGameOverMessage(String message) {
        System.out.println();
        System.out.println(
            ConsoleColors.THEME_ERROR + "===============================================" + ConsoleColors.RESET);
        System.out.println(
            ConsoleColors.THEME_ERROR + "                GAME OVER                     " + ConsoleColors.RESET);
        System.out.println(
            ConsoleColors.THEME_ERROR + "===============================================" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + message + ConsoleColors.RESET);
        System.out.println(
            ConsoleColors.THEME_ERROR + "===============================================" + ConsoleColors.RESET);
    }

    /**
     * Overloaded combat turn menu that shows dynamic ability readiness / cooldown.
     * Keeps original numeric mapping (1-6) for actions.
     *
     * @param player the active player
     * @return choice 1-6
     */
    public static int showCombatTurnMenu(Player player) {
        System.out.println(ConsoleColors.THEME_INFO + "Actions:" + ConsoleColors.RESET);
        System.out.println(
            ConsoleColors.THEME_TEXT + " 1. " + ConsoleColors.THEME_ERROR + "Attack" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + " 2. " + ConsoleColors.THEME_SUBTITLE + "Cast Spell"
                           + ConsoleColors.RESET + ConsoleColors.THEME_MUTED + "  (shows [OK]/[NO])" + ConsoleColors.RESET);
        System.out.println(
            ConsoleColors.THEME_TEXT + " 3. " + ConsoleColors.THEME_HIGHLIGHT + "Use Item" + ConsoleColors.RESET);

        // Special ability status
        String specialStatus = abilityStatus(player, false);
        System.out.println(ConsoleColors.THEME_TEXT + " 4. " + ConsoleColors.THEME_INFO + "Special Ability"
                           + ConsoleColors.RESET + " " + specialStatus);

        // Ultimate ability status
        String ultimateStatus = abilityStatus(player, true);
        System.out.println(ConsoleColors.THEME_TEXT + " 5. " + ConsoleColors.THEME_SUBTITLE + "Ultimate Ability"
                           + ConsoleColors.RESET + " " + ultimateStatus);

        System.out
        .println(ConsoleColors.THEME_TEXT + " 6. " + ConsoleColors.THEME_MUTED + "Flee" + ConsoleColors.RESET);
        return GameManager.getUserChoice(1, 6);
    }


    // ===== Added delegation methods for TurnService =====

    /**
     * Shows a message when there is no active entity.
     */
    public static void showNoActiveEntity() {
        System.out.println(ConsoleColors.THEME_ERROR + "No active entity. Game over." + ConsoleColors.RESET);
    }

    /**
     * Shows a message for the start of a monster's turn.
     *
     * @param name The name of the monster.
     */
    public static void showMonsterTurnHeader(String name) {
        System.out.println(
            ConsoleColors.THEME_ERROR + "\n=== " + name.toUpperCase() + "'S TURN ===" + ConsoleColors.RESET);
    }

    /**
     * Shows a message for the end of a monster's turn.
     *
     * @param name The name of the monster.
     */
    public static void showMonsterEndTurn(String name) {
        System.out.println(ConsoleColors.THEME_MUTED + "--- " + name + " ends turn ---\n" + ConsoleColors.RESET);
    }

    /**
     * Shows a message for the start of a player's turn.
     *
     * @param name The name of the player.
     */
    public static void showPlayerTurnHeader(String name) {
        System.out.println(
            ConsoleColors.THEME_SUBTITLE + "\n=== " + name.toUpperCase() + "'S TURN ===" + ConsoleColors.RESET);
    }

    /**
     * Displays a small combat HUD for the player showing weapon and damage.
     *
     * @param player the player
     */
    public static void showCombatHUD(Player player) {
        Weapon w = player.getWeapon();
        int base = (w != null ? w.getDamage() : GameConstants.BASE_UNARMED_DAMAGE);
        int est = base + (int) (player.getStrength() * GameConstants.STRENGTH_DAMAGE_MULTIPLIER)
                  + service.impl.PlayerServiceImpl.getClassDamageBonus(player.getPlayerClass());
        String weaponName = (w != null ? w.getName() + " (" + base + ")" : "Unarmed (" + base + ")");
        System.out.println(ConsoleColors.THEME_MUTED + "   Weapon: " + ConsoleColors.THEME_TEXT + weaponName
                           + ConsoleColors.RESET);
        System.out.println(
            ConsoleColors.THEME_MUTED + "   Est. Damage: " + ConsoleColors.THEME_TEXT + est + ConsoleColors.RESET);
    }

    /**
     * Shows a message for a successful monster attack.
     *
     * @param monsterName attacking monster
     * @param targetName  target entity
     * @param targetHp    target remaining HP
     */
    public static void showMonsterAttackResult(String monsterName, String targetName, int targetHp) {
        showActionAnimation("ATTACK", 2, 120);
        System.out.println(ConsoleColors.THEME_ERROR + "   > " + monsterName + " attacks " + targetName +
                           " [" + targetHp + " HP remaining]" + ConsoleColors.RESET);
        pauseShort();
    }

    /**
     * Shows a message for a failed monster attack.
     *
     * @param monsterName attacking monster
     * @param message     failure reason
     */
    public static void showMonsterAttackFailed(String monsterName, String message) {
        System.out.println(ConsoleColors.THEME_WARNING + "   > Attack failed (" + monsterName + "): " + message
                           + ConsoleColors.RESET);
        pauseShort();
    }

    /**
     * Shows a message for a player's attack result.
     *
     * @param playerName  player
     * @param targetName  target entity
     * @param damage      damage dealt
     * @param remainingHp remaining HP of target
     */
    public static void showPlayerAttackResult(String playerName, String targetName, int damage, int remainingHp) {
        showActionAnimation("HIT", 2, 100);
        System.out.println(ConsoleColors.THEME_SUCCESS + "   > " + playerName + " attacks " + targetName +
                           " for " + damage + " damage! [" + remainingHp + " HP remaining]" + ConsoleColors.RESET);
        pauseShort();
    }

    /** Shows header for selecting a target. */
    public static void showSelectTargetHeader() {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== SELECT TARGET ===" + ConsoleColors.RESET);
    }

    /** Shows message when there are no monsters to attack. */
    public static void showNoMonstersToAttack() {
        System.out.println(ConsoleColors.THEME_WARNING + "No monsters to attack." + ConsoleColors.RESET);
    }

    /** Shows message when an attack is cancelled. */
    public static void showAttackCancelled() {
        System.out.println(ConsoleColors.THEME_WARNING + "Attack cancelled." + ConsoleColors.RESET);
    }

    /**
     * Shows message for an entity death.
     *
     * @param name entity name
     */
    public static void showEntityDeath(String name) {
        System.out.println(ConsoleColors.THEME_ERROR + name + " has died!" + ConsoleColors.RESET);
    }

    /** Shows message when turn limit is reached. */
    public static void showTurnLimitReached() {
        System.out.println(ConsoleColors.THEME_ERROR + "Turn limit reached." + ConsoleColors.RESET);
    }

    /**
     * Shows a message for a flee attempt.
     *
     * @param playerName player attempting to flee
     */
    public static void showFleeAttempt(String playerName) {
        System.out.println(
            ConsoleColors.THEME_WARNING + playerName + " attempts to flee from combat..." + ConsoleColors.RESET);
        showActionAnimation("FLEE", 3, 150);
    }

    /**
     * Shows result of a flee attempt.
     *
     * @param playerName player
     * @param success    whether the attempt succeeded
     */
    public static void showFleeResult(String playerName, boolean success) {
        if (success) {
            System.out.println(
                ConsoleColors.THEME_SUCCESS + "Flee successful! " + playerName + " escapes!" + ConsoleColors.RESET);
        } else {
            System.out.println(ConsoleColors.THEME_ERROR + "Flee failed! " + playerName + " couldn't escape!"
                               + ConsoleColors.RESET);
        }
        pauseShort();
    }

    /**
     * Lists monsters as selectable targets.
     *
     * @param monsters monsters list
     */
    public static void showTargetList(List<Monster> monsters) {
        for (int i = 0; i < monsters.size(); i++) {
            Monster m = monsters.get(i);
            String hpColor = ConsoleView.healthColor(m.getHealth());
            System.out.println(ConsoleColors.THEME_TEXT + (i + 1) + ". " + m.getName() +
                               " (HP: " + hpColor + m.getHealth() + ConsoleColors.THEME_TEXT + ")" + ConsoleColors.RESET);
        }
    }


    /**
     * Shows an enhanced combat preview for party vs monsters.
     *
     * @param alivePlayers party players
     * @param monsters     monsters
     */
    public static void showEnhancedCombatPreview(List<Player> alivePlayers, List<Monster> monsters) {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== ENHANCED COMBAT PREVIEW ===" + ConsoleColors.RESET);

        System.out.println(ConsoleColors.THEME_INFO + "YOUR PARTY:" + ConsoleColors.RESET);
        int totalPartyHealth = 0;
        for (var player : alivePlayers) {
            String healthColor = ConsoleView.healthColor(player.getHealth());
            totalPartyHealth += player.getHealth();
            String playerName = player.getName() != null ? player.getName() : "Unknown Player";
            System.out.println(ConsoleColors.THEME_TEXT + "  - " + playerName +
                               " - " + healthColor + player.getHealth() + " HP" + ConsoleColors.THEME_TEXT +
                               " | STR:" + player.getStrength() + " | DEF:" + player.getDefense()
                               + ConsoleColors.RESET);
        }

        System.out.println(ConsoleColors.THEME_SUBTITLE + "\nENEMIES:" + ConsoleColors.RESET);
        int totalEnemyHealth = 0;
        for (var monster : monsters) {
            totalEnemyHealth += monster.getHealth();
            String mHpColor = ConsoleView.healthColor(monster.getHealth());
            System.out.println(ConsoleColors.THEME_TEXT + "  - " + monster.getName() +
                               " - " + mHpColor + monster.getHealth() + " HP" + ConsoleColors.THEME_TEXT +
                               " | DMG:" + monster.getDamage() + ConsoleColors.RESET);
        }

        System.out.println(ConsoleColors.THEME_INFO + "\nTACTICAL ANALYSIS:" + ConsoleColors.RESET);
        System.out.println(
            ConsoleColors.THEME_TEXT + "Party Total Health: " + totalPartyHealth + " HP" + ConsoleColors.RESET);
        System.out.println(
            ConsoleColors.THEME_TEXT + "Enemy Total Health: " + totalEnemyHealth + " HP" + ConsoleColors.RESET);

        if (totalEnemyHealth > 0) {
            double healthRatio = (double) totalPartyHealth / totalEnemyHealth;
            String advantage = healthRatio > 1.5 ? ConsoleColors.THEME_SUCCESS + "Strong Advantage"
                               : healthRatio > 1.0 ? ConsoleColors.THEME_WARNING + "Slight Advantage"
                               : healthRatio > 0.7 ? ConsoleColors.THEME_WARNING + "Even Match"
                               : ConsoleColors.THEME_ERROR + "Disadvantage";
            System.out.println(ConsoleColors.THEME_TEXT + "Battle Assessment: " + advantage + ConsoleColors.RESET);
        }
    }

    /**
     * Shows an enhanced turn order view by initiative.
     *
     * @param turn the current turn
     */
    public static void showEnhancedTurnOrder(Turn turn) {
        System.out.println(ConsoleColors.THEME_SUBTITLE + "\n=== TURN ORDER (by Initiative) ===" + ConsoleColors.RESET);
        var turnOrder = turn.getTurnOrder();
        int position = 1;
        for (var entity : turnOrder) {
            String entityColor = entity instanceof Player ? ConsoleColors.THEME_SUCCESS : ConsoleColors.THEME_ERROR;
            String entityType = entity instanceof Player ? "Player" : "Monster";
            int hp = entity.getHealth() == null ? 0 : entity.getHealth();
            String healthStatus = hp > 50 ? "Healthy" : hp > 20 ? "Wounded" : "Critical";
            System.out.println(ConsoleColors.THEME_TEXT + position + ". " +
                               entityColor + entity.getName() + ConsoleColors.THEME_TEXT +
                               " (" + entityType + " | Init:" + entity.getInitiative() +
                               " | " + healthStatus + ")" + ConsoleColors.RESET);
            position++;
        }
        if (!turnOrder.isEmpty()) {
            var firstEntity = turnOrder.first();
            String firstColor = firstEntity instanceof Player ? ConsoleColors.THEME_SUCCESS : ConsoleColors.THEME_ERROR;
            System.out.println(ConsoleColors.THEME_MUTED + "\n -> " + firstColor + firstEntity.getName() +
                               ConsoleColors.THEME_INFO + " will act first!" + ConsoleColors.RESET);
        }
        pauseShort();
    }

    // ===== Ability / Cooldown helpers =====
    private static String abilityStatus(Player player, boolean ultimate) {
        PlayerClass pc = player.getPlayerClass();
        if (ultimate) {
            if (pc.getLevel() < 10)
                return ConsoleColors.THEME_MUTED + "[LOCKED]" + ConsoleColors.RESET;
            boolean ready = PlayerProgressionUtility.canUseUltimateAbility(player);
            Integer cd = pc.getUltimateAbilityCooldown();
            if (ready)
                return ConsoleColors.THEME_SUCCESS + "[READY]" + ConsoleColors.RESET;
            return ConsoleColors.THEME_ERROR + "[CD " + (cd != null ? cd : 0) + "]" + ConsoleColors.RESET;
        } else {
            boolean ready = PlayerProgressionUtility.canUseSpecialAbility(player);
            Integer cd = pc.getSpecialAbilityCooldown();
            if (ready)
                return ConsoleColors.THEME_SUCCESS + "[READY]" + ConsoleColors.RESET;
            return ConsoleColors.THEME_ERROR + "[CD " + (cd != null ? cd : 0) + "]" + ConsoleColors.RESET;
        }
    }

    // ===== Simple textual animation helper (no new class created) =====
    /**
     * Simple textual animation helper.
     *
     * @param label   label to print
     * @param dots    number of dots
     * @param delayMs delay between dots in milliseconds
     */
    public static void showActionAnimation(String label, int dots, int delayMs) {
        StringBuilder sb = new StringBuilder(ConsoleColors.THEME_MUTED + label + ConsoleColors.RESET);
        for (int i = 0; i < dots; i++) {
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            sb.append(".");
            System.out.print(".");
        }
        System.out.println();
    }
}
