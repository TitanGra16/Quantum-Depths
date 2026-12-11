package view.combat;

import datamodel.Monster;
import datamodel.Player;
import datamodel.Weapon;
import service.DeadEntityException;
import service.utils.CombatServiceUtility;
import service.utils.PlayerCombatUtility;
import view.ConsoleView;
import view.utils.ConsoleColors;
import view.utils.GameInputManager;

/**
 * View class for handling attack-related user interface displays and
 * interactions.
 */
public class AttackView {

    private AttackView() {
        // Utility class
    }

    /**
     * Displays the attack menu for a player.
     *
     * @param player the player attacking
     * @param target the target being attacked
     */
    public static void showAttackMenu(Player player, Monster target) {
        boolean exit = false;
        while (!exit) {
            ConsoleView.header("ATTACK MENU", ConsoleColors.CYAN_BOLD);
            System.out.println(ConsoleColors.WHITE + "Target: "
                    + ConsoleView.colorizeByHealth(target.getHealth(), target.getName()) + ConsoleColors.RESET);
            int basePreview = CombatServiceUtility.calculateDamage(player);
            System.out.println(
                    ConsoleColors.GREY + "(Estimated base damage: ~" + basePreview + ")" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.WHITE + "Choose your attack:" + ConsoleColors.RESET);
            System.out.println(
                    " 1. Melee Attack" + (player.getWeapon() != null ? " (" + player.getWeapon().getName() + ")" : ""));
            System.out.println(" 2. Ranged Attack"
                    + (player.getRangedWeapon() != null ? " (" + player.getRangedWeapon().getName() + ")" : ""));
            System.out.println(" 3. View Weapon Stats");
            System.out.println(" 4. Back to Combat Menu");

            int choice = GameInputManager.readInt("Enter your choice (1-4): ");

            switch (choice) {
                case 1 -> {
                    performMeleeAttack(player, target);
                    exit = true;
                }
                case 2 -> {
                    performRangedAttack(player, target);
                    exit = true;
                }
                case 3 -> showWeaponStats(player);
                case 4 -> {
                    System.out.println(ConsoleColors.YELLOW + "Returning to combat menu..." + ConsoleColors.RESET);
                    exit = true;
                }
                default ->
                    System.out.println(ConsoleColors.RED + "Invalid choice! Please try again." + ConsoleColors.RESET);
            }
        }
    }

    /**
     * Performs a melee attack.
     *
     * @param player the attacking player
     * @param target the target monster
     */
    private static void performMeleeAttack(Player player, Monster target) {
        System.out.println(ConsoleColors.YELLOW + "\n" + player.getName() + " strikes " + target.getName()
                + " with a melee attack!" + ConsoleColors.RESET);

        try {
            boolean attackSuccessful = PlayerCombatUtility.attack(target, player);
            if (attackSuccessful) {
                int damage = CombatServiceUtility.calculateDamage(player);
                System.out.println(ConsoleColors.GREEN + "Hit! Dealt " + damage + " damage." + ConsoleColors.RESET);
                showTargetStatus(target);
            } else {
                System.out.println(ConsoleColors.RED + "Attack failed! " + player.getName() + " is incapacitated."
                        + ConsoleColors.RESET);
            }
        } catch (DeadEntityException e) {
            System.out.println(ConsoleColors.RED + "Cannot attack: " + e.getMessage() + ConsoleColors.RESET);
        }

        ConsoleView.pressEnterToContinue();
    }

    /**
     * Performs a ranged attack.
     *
     * @param player the attacking player
     * @param target the target monster
     */
    private static void performRangedAttack(Player player, Monster target) {
        System.out.println(ConsoleColors.YELLOW + "\n" + player.getName() + " fires at " + target.getName() + "!"
                + ConsoleColors.RESET);

        try {
            boolean attackSuccessful = PlayerCombatUtility.attackWithRangedWeapon(target, player);
            if (attackSuccessful) {
                int damage = CombatServiceUtility.calculateDamage(player);
                System.out.println(
                        ConsoleColors.GREEN + "Projectile hits for " + damage + " damage." + ConsoleColors.RESET);
                showTargetStatus(target);
            } else {
                System.out.println(ConsoleColors.RED + "Ranged attack failed! Check your weapon and ammunition."
                        + ConsoleColors.RESET);
            }
        } catch (DeadEntityException e) {
            System.out.println(ConsoleColors.RED + "Cannot attack: " + e.getMessage() + ConsoleColors.RESET);
        }

        ConsoleView.pressEnterToContinue();
    }

    /**
     * Shows weapon statistics for the player.
     *
     * @param player the player whose weapon stats to show
     */
    private static void showWeaponStats(Player player) {
        ConsoleView.header("WEAPON STATS", ConsoleColors.CYAN_BOLD);

        Weapon weapon = player.getWeapon();
        if (weapon != null) {
            System.out.println(ConsoleColors.WHITE + "Equipped Weapon: " + ConsoleColors.YELLOW + weapon.getName()
                    + ConsoleColors.RESET);
            System.out.println(
                    ConsoleColors.WHITE + "Damage: " + ConsoleColors.GREEN + weapon.getDamage() + ConsoleColors.RESET);
            System.out.println(ConsoleColors.WHITE + "Description: " + ConsoleColors.CYAN + weapon.getDescription()
                    + ConsoleColors.RESET);

            int calculatedDamage = CombatServiceUtility.calculateDamage(player);
            System.out.println(ConsoleColors.WHITE + "Total Attack Damage: " + ConsoleColors.GREEN + calculatedDamage
                    + ConsoleColors.RESET);
        } else {
            System.out.println(ConsoleColors.RED + "No weapon equipped!" + ConsoleColors.RESET);
            System.out.println(
                    ConsoleColors.WHITE + "Unarmed damage: " + ConsoleColors.YELLOW + "10" + ConsoleColors.RESET);
        }

        ConsoleView.pressEnterToContinue();
    }

    /**
     * Shows the status of the target after attack.
     *
     * @param target the target to show status for
     */
    private static void showTargetStatus(Monster target) {
        System.out.println(ConsoleColors.WHITE + target.getName() + " Health: " +
                ConsoleView.colorizeByHealth(target.getHealth(), String.valueOf(target.getHealth()))
                + ConsoleColors.RESET);

        if (target.getHealth() <= 0) {
            System.out.println(ConsoleColors.GREEN_BOLD + target.getName() + " is defeated!" + ConsoleColors.RESET);
        }
    }

    // health colorization unified via ConsoleView
}
