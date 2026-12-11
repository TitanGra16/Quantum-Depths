package view;

import view.utils.ConsoleColors;
import view.utils.GameInputManager;

/**
 * Shared console UI helpers to keep the whole view layer homogeneous.
 * Centralize common prints (headers, dividers, pauses, color utilities).
 */
public class ConsoleView {

    private static final int PAUSE_SHORT_MS = 500;
    private static final int PAUSE_LONG_MS = 900;

    private ConsoleView() {
    }

    /**
     * Prints a colored header with the given title.
     * 
     * @param title text to display
     * @param color ANSI color prefix from ConsoleColors
     */
    public static void header(String title, String color) {
        System.out.println(color + "\n=== " + title + " ===" + ConsoleColors.RESET);
    }

    /**
     * Prints a colored sub-header line.
     * 
     * @param title text to display
     * @param color ANSI color prefix from ConsoleColors
     */
    public static void subHeader(String title, String color) {
        System.out.println(color + title + ConsoleColors.RESET);
    }

    /** Prints a standard divider line. */
    public static void divider() {
        System.out
                .println(ConsoleColors.GREY + "-----------------------------------------------" + ConsoleColors.RESET);
    }

    /**
     * Prints a boxed title with color.
     * 
     * @param title text to display
     * @param color ANSI color prefix from ConsoleColors
     */
    public static void boxedTitle(String title, String color) {
        String line = "+" + "-".repeat(Math.max(3, title.length() + 2)) + "+";
        System.out.println(color + line + ConsoleColors.RESET);
        System.out.println(color + "| " + title + " |" + ConsoleColors.RESET);
        System.out.println(color + line + ConsoleColors.RESET);
    }

    /** Short UI pause (~500ms). */
    public static void pauseShort() {
        try {
            Thread.sleep(PAUSE_SHORT_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Long UI pause (~900ms). */
    public static void pauseLong() {
        try {
            Thread.sleep(PAUSE_LONG_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Prompts the user to press Enter and waits for input. */
    public static void pressEnterToContinue() {
        System.out.print(ConsoleColors.GREY + "Press Enter to continue..." + ConsoleColors.RESET);
        GameInputManager.readLine();
    }

    /**
     * Returns an ANSI color based on HP value.
     * 
     * @param hp current health points
     * @return ANSI color prefix
     */
    public static String healthColor(int hp) {
        if (hp > 80)
            return ConsoleColors.GREEN;
        if (hp > 40)
            return ConsoleColors.YELLOW;
        return ConsoleColors.RED;
    }

    /**
     * Returns an ANSI color based on mana value.
     * 
     * @param mana current mana points
     * @return ANSI color prefix
     */
    public static String manaColor(int mana) {
        if (mana > 50)
            return ConsoleColors.BLUE;
        if (mana > 20)
            return ConsoleColors.YELLOW;
        return ConsoleColors.RED;
    }

    /**
     * Wraps text with a color chosen from the HP value.
     * 
     * @param hp   current health points
     * @param text text to colorize
     * @return colored text
     */
    public static String colorizeByHealth(int hp, String text) {
        return healthColor(hp) + text + ConsoleColors.RESET;
    }

    /**
     * Wraps text with a color chosen from the mana value.
     * 
     * @param mana current mana points
     * @param text text to colorize
     * @return colored text
     */
    public static String colorizeByMana(int mana, String text) {
        return manaColor(mana) + text + ConsoleColors.RESET;
    }
}
