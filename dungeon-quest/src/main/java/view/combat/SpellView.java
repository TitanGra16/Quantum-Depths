package view.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import datamodel.Player;
import datamodel.Spell;
import service.DeadEntityException;
import service.UnableToCastException;
import service.utils.PlayerSpellUtility;
import view.ConsoleView;
import view.utils.ConsoleColors;
import view.utils.GameInputManager;

/**
 * View class for handling spell-related user interface displays and
 * interactions.
 */
public class SpellView {

    private SpellView() {
        // Utility class
    }

    /**
     * Displays the spell casting menu for a player.
     *
     * @param caster the player casting the spell
     * @param target the target player (can be same as caster for self-cast)
     */
    public static void showSpellMenu(Player caster, Player target) {
        Set<Spell> knownSpellsSet = caster.getKnownSpells();
        List<Spell> knownSpells = new ArrayList<>(knownSpellsSet);
        if (knownSpells.isEmpty()) {
            System.out.println(ConsoleColors.RED + "\nNo spells known!" + ConsoleColors.RESET);
            ConsoleView.pressEnterToContinue();
            return;
        }
        boolean exit = false;
        while (!exit) {
            ConsoleView.header("SPELL MENU", ConsoleColors.PURPLE_BOLD);
            System.out.println(
                    ConsoleColors.WHITE + "Caster: " + ConsoleColors.CYAN + caster.getName() + ConsoleColors.RESET);
            System.out.println(
                    ConsoleColors.WHITE + "Target: " + ConsoleColors.CYAN + target.getName() + ConsoleColors.RESET);
            System.out.println(ConsoleColors.WHITE + "Mana: "
                    + ConsoleView.colorizeByMana(caster.getMana(), String.valueOf(caster.getMana()))
                    + ConsoleColors.RESET);
            System.out.println(ConsoleColors.WHITE + "\nAvailable Spells:" + ConsoleColors.RESET);
            for (int i = 0; i < knownSpells.size(); i++) {
                Spell spell = knownSpells.get(i);
                boolean can = canCastSpell(caster, spell);
                String manaInfo = ConsoleColors.BLUE + "(" + spell.getManaRequired() + ")" + ConsoleColors.RESET;
                String spellColor = can ? ConsoleColors.GREEN : ConsoleColors.RED;
                String marker = can ? ConsoleColors.GREEN + " [OK]" : ConsoleColors.RED + " [NO]";
                System.out.println(
                        (i + 1) + ". " + spellColor + spell.getName() + marker + ConsoleColors.RESET + " " + manaInfo);
            }
            System.out.println((knownSpells.size() + 1) + ". View Spell Details");
            System.out.println((knownSpells.size() + 2) + ". Back to Combat Menu");
            int choice = GameInputManager.readInt("Enter your choice: ");
            if (choice >= 1 && choice <= knownSpells.size()) {
                castSpell(caster, target, knownSpells.get(choice - 1));
                exit = true;
            } else if (choice == knownSpells.size() + 1) {
                showSpellDetails(caster);
            } else if (choice == knownSpells.size() + 2) {
                System.out.println(ConsoleColors.YELLOW + "Returning to combat menu..." + ConsoleColors.RESET);
                exit = true;
            } else {
                System.out.println(ConsoleColors.RED + "Invalid choice!" + ConsoleColors.RESET);
            }
        }
    }

    /**
     * Casts a spell from caster to target.
     *
     * @param caster the player casting the spell
     * @param target the target player
     * @param spell  the spell to cast
     */
    private static void castSpell(Player caster, Player target, Spell spell) {
        System.out.println(ConsoleColors.PURPLE + "\n" + caster.getName() + " casts " + spell.getName() + " on "
                + target.getName() + "!" + ConsoleColors.RESET);

        try {
            PlayerSpellUtility.castSpell(spell, caster, target);
            System.out.println(ConsoleColors.GREEN + "Spell cast successfully!" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.CYAN + "Effect: " + spell.getDescription() + ConsoleColors.RESET);
            showPlayerStatus(caster, "Caster");
            if (!caster.equals(target)) {
                showPlayerStatus(target, "Target");
            }
        } catch (DeadEntityException e) {
            System.out.println(ConsoleColors.RED + "Cannot cast spell: " + e.getMessage() + ConsoleColors.RESET);
        } catch (UnableToCastException e) {
            System.out.println(ConsoleColors.RED + "Unable to cast spell: " + e.getMessage() + ConsoleColors.RESET);
        }

        ConsoleView.pressEnterToContinue();
    }

    /**
     * Shows detailed information about all known spells.
     *
     * @param player the player whose spells to show
     */
    private static void showSpellDetails(Player player) {
        ConsoleView.header("SPELL DETAILS", ConsoleColors.PURPLE_BOLD);

        Set<Spell> knownSpellsSet = player.getKnownSpells();
        List<Spell> knownSpells = new ArrayList<>(knownSpellsSet);

        if (knownSpells.isEmpty()) {
            System.out.println(ConsoleColors.RED + "No spells known!" + ConsoleColors.RESET);
        } else {
            for (int i = 0; i < knownSpells.size(); i++) {
                Spell spell = knownSpells.get(i);
                System.out.println(ConsoleColors.WHITE + "\n" + (i + 1) + ". " + ConsoleColors.YELLOW + spell.getName()
                        + ConsoleColors.RESET);
                System.out.println(ConsoleColors.WHITE + "   Description: " + ConsoleColors.CYAN
                        + spell.getDescription() + ConsoleColors.RESET);
                System.out.println(ConsoleColors.WHITE + "   Mana Cost: " + ConsoleColors.BLUE + spell.getManaRequired()
                        + ConsoleColors.RESET);

                String canCast = canCastSpell(player, spell) ? ConsoleColors.GREEN + "Yes"
                        : ConsoleColors.RED + "No (insufficient mana)";
                System.out.println(ConsoleColors.WHITE + "   Can Cast: " + canCast + ConsoleColors.RESET);
            }
        }

        ConsoleView.pressEnterToContinue();
    }

    /**
     * Checks if a player can cast a specific spell.
     *
     * @param player the player
     * @param spell  the spell to check
     * @return true if the player can cast the spell, false otherwise
     */
    private static boolean canCastSpell(Player player, Spell spell) {
        return player.getMana() >= spell.getManaRequired();
    }

    // Color helpers centralized in ConsoleView
    /**
     * Shows the current status of a player.
     *
     * @param player the player to show status for
     * @param role   the role of the player (e.g., "Caster", "Target")
     */
    private static void showPlayerStatus(Player player, String role) {
        System.out.println(ConsoleColors.WHITE + role + " Status:" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.WHITE + "  Health: "
                + ConsoleView.colorizeByHealth(player.getHealth(), String.valueOf(player.getHealth()))
                + ConsoleColors.RESET);
        System.out.println(ConsoleColors.WHITE + "  Mana: "
                + ConsoleView.colorizeByMana(player.getMana(), String.valueOf(player.getMana())) + ConsoleColors.RESET);
    }

    /**
     * Displays a simple spell casting interface for quick access.
     *
     * @param caster    the player casting the spell
     * @param spellName the name of the spell to cast
     * @param target    the target player
     */
    public static void quickCastSpell(Player caster, String spellName, Player target) {
        Set<Spell> knownSpellsSet = caster.getKnownSpells();
        List<Spell> knownSpells = new ArrayList<>(knownSpellsSet);

        Spell spellToCast = knownSpells.stream()
                .filter(spell -> spell.getName().equalsIgnoreCase(spellName))
                .findFirst()
                .orElse(null);

        if (spellToCast == null) {
            System.out.println(ConsoleColors.RED + "Spell '" + spellName + "' not found!" + ConsoleColors.RESET);
            return;
        }

        castSpell(caster, target, spellToCast);
    }
}
