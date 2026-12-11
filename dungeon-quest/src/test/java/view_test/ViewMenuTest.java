package view_test;
import datamodel.Inventory;
import datamodel.Player;
import datamodel.PlayerClass;
import datamodel.enums.EntityStatusEffect;

import java.awt.Point;

//import view.combat.CombatView;
import view.game.GameView;
import view.player.PlayerView;

public class ViewMenuTest {

    private Player getTestPlayer(String name, int health, String race, Point pos) {
        return new Player(
                   name,
                   health,
                   race,
                   pos,
                   10,
                   new Inventory(),
                   EntityStatusEffect.NORMAL,
                   0,
                   10,
                   5,
                   20,
                   0,
                   new PlayerClass()
               );
    }

    /**
     * Tests the game menu display functionality.
     */
    // @Test
    public void testGameMenu() {
        System.out.println("--- MENU GIOCO ---");
        // Attenzione: showMainMenu aspetta input, meglio mostrare solo l'intro
        GameView.showGameIntro();
    }

    /**
     * Tests the player status display functionality.
     */
    //@Test
    public void testPlayerStatus() {
        System.out.println("--- MENU GIOCATORE ---");
        Player attacker = getTestPlayer("Attaccante", 100, "Umano", new Point(0, 0));
        PlayerView.printPlayerStatus(attacker);
    }

    /**
     * Tests the combat menu display functionality.
     */
    //@Test
    // public void testCombatMenu() {
    //     System.out.println("--- MENU COMBATTIMENTO ---");
    //     Player attacker = getTestPlayer("Attaccante", 100, "Umano", new Point(0, 0));
    //     Player defender = getTestPlayer("Difensore", 80, "Elfo", new Point(1, 1));
    //CombatView.printCombatMenu(attacker, defender);
    // }
}