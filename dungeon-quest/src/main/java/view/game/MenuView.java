package view.game;

import view.utils.ConsoleColors;
import view.utils.GameInputManager;
import view.ConsoleView;

/**
 * MenuView: solo i menu realmente usati nel flusso attuale,
 * con output coerente alla palette semantica.
 */
public class MenuView {
    // Optional context for showing the current player's turn inside menus
    private static String currentTurnOwner;

    // Sets the current turn owner context (e.g., player name)
    public static void setTurnOwner(String name) {
        currentTurnOwner = name;
    }

    // Clears the current turn owner context
    public static void clearTurnOwner() {
        currentTurnOwner = null;
    }

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private MenuView() {
        // Utility class
    }

    /**
     * Shows the main menu and returns the selected option.
     *
     * @return the selected menu option
     */
    public static int showMainMenu() {
        System.out.println();
        int width = 58; // total outer width for the box

        // Top border
        printTopBorder(width);

        // Title and subtitle (centered)
        printCenteredLine(ConsoleColors.THEME_TITLE + "QUANTUM DEPTHS" + ConsoleColors.RESET, width);
        printCenteredLine(ConsoleColors.THEME_SUBTITLE + "A DUNGEON QUEST GAME" + ConsoleColors.RESET, width);

        // Separator
        printSeparator(width);

        // Info lines (left)
        printLeftLine(ConsoleColors.THEME_MUTED + "Version: 1.0" + ConsoleColors.RESET, width);
        printLeftLine(ConsoleColors.THEME_MUTED + "Tip: Choose 'New Game' to forge your party" + ConsoleColors.RESET,
                      width);

        // Separator
        printSeparator(width);

        // Options (left, aligned)
        printLeftLine(ConsoleColors.THEME_HIGHLIGHT + "1)" + ConsoleColors.RESET + " New Game"
                      + ConsoleColors.THEME_MUTED + "  - Create a fresh party" + ConsoleColors.RESET, width);
        printLeftLine(ConsoleColors.THEME_HIGHLIGHT + "2)" + ConsoleColors.RESET + " Load Game"
                      + ConsoleColors.THEME_MUTED + " - Continue an adventure" + ConsoleColors.RESET, width);
        printLeftLine(ConsoleColors.THEME_HIGHLIGHT + "3)" + ConsoleColors.RESET + " Exit" + ConsoleColors.THEME_MUTED
                      + "       - Farewell, hero" + ConsoleColors.RESET, width);

        // Bottom border
        printBottomBorder(width);

        return GameInputManager.readInt("-> Choose an option: ", 1, 3);
    }

    /**
     * Shows a styled farewell banner consistent with the main menu layout.
     */
    public static void showExitBanner() {
        int width = 58;
        printTopBorder(width);
        printCenteredLine(ConsoleColors.THEME_TITLE + "FAREWELL, HERO" + ConsoleColors.RESET, width);
        printSeparator(width);
        printCenteredLine(ConsoleColors.THEME_TEXT + "Thank you for playing QUANTUM DEPTHS" + ConsoleColors.RESET,
                          width);
        printCenteredLine(ConsoleColors.THEME_MUTED + "Your legend will echo in the depths." + ConsoleColors.RESET,
                          width);
        printBottomBorder(width);
    }

    // ===== Helper methods for boxed ASCII layout (ANSI-safe padding) =====

    private static void printTopBorder(int width) {
        System.out.println(ConsoleColors.THEME_BORDER + "+" + repeat('-', width - 2) + "+" + ConsoleColors.RESET);
    }

    private static void printBottomBorder(int width) {
        System.out.println(ConsoleColors.THEME_BORDER + "+" + repeat('=', width - 2) + "+" + ConsoleColors.RESET);
    }

    private static void printSeparator(int width) {
        System.out.println(ConsoleColors.THEME_BORDER + "+" + repeat('-', width - 2) + "+" + ConsoleColors.RESET);
    }

    private static void printCenteredLine(String text, int width) {
        String content = stripAnsi(text);
        int inner = width - 2; // account for side borders
        int visible = Math.min(content.length(), inner - 2);
        String truncated = text;
        if (content.length() > visible) {
            // crude truncate to fit (keep ANSI by truncating the plain content length)
            String plain = content.substring(0, visible);
            // best-effort: show plain if too long
            truncated = plain;
        }
        int pad = inner - visible;
        int left = pad / 2;
        int right = pad - left;
        System.out.println(ConsoleColors.THEME_BORDER + "|" + ConsoleColors.RESET
                           + repeat(' ', left) + truncated + repeat(' ', right)
                           + ConsoleColors.THEME_BORDER + "|" + ConsoleColors.RESET);
    }

    private static void printLeftLine(String text, int width) {
        int inner = width - 2;
        int visible = stripAnsi(text).length();
        int pad = Math.max(0, inner - visible);
        System.out.println(ConsoleColors.THEME_BORDER + "|" + ConsoleColors.RESET
                           + text + repeat(' ', pad)
                           + ConsoleColors.THEME_BORDER + "|" + ConsoleColors.RESET);
    }

    private static String repeat(char ch, int count) {
        if (count <= 0)
            return "";
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++)
            sb.append(ch);
        return sb.toString();
    }

    private static String stripAnsi(String s) {
        if (s == null)
            return "";
        return s.replaceAll("\u001B\\[[;\\d]*m", "");
    }

    /**
     * Shows the difficulty selection menu and returns the selected option.
     *
     * @return the selected difficulty option
     */
    public static int showDifficultyMenu() {
        System.out.println();
        System.out.println(ConsoleColors.THEME_SUBTITLE + "Select Difficulty:" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_SUCCESS + " 1. EASY" + ConsoleColors.RESET + ConsoleColors.THEME_MUTED
                           + "  (Forgiving, boosted stats)" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_WARNING + " 2. NORMAL" + ConsoleColors.RESET + ConsoleColors.THEME_MUTED
                           + " (Balanced experience)" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_ERROR + " 3. HARD" + ConsoleColors.RESET + ConsoleColors.THEME_MUTED
                           + "   (Challenging, reduced stats)" + ConsoleColors.RESET);
        return GameInputManager.readInt("-> Choose difficulty: ", 1, 3);
    }

    /**
     * Shows the exploration menu and returns the selected option.
     *
     * @return the selected exploration option
     */
    public static int showExplorationMenu() {
        // Backward-compatible: no merchant interaction option
        return showExplorationMenu(false);
    }

    /**
     * Shows the exploration menu and returns the selected option.
     *
     * @param hasMerchant whether the merchant interaction option should be shown
     * @return the selected exploration option
     */
    public static int showExplorationMenu(boolean hasMerchant) {
        System.out.println();
        System.out.println(ConsoleColors.THEME_SUBTITLE + "================ EXPLORATION MENU ================"
                           + ConsoleColors.RESET);
        System.out.println();

        // Show current player's turn inside the menu block if provided
        if (currentTurnOwner != null && !currentTurnOwner.isBlank()) {
            System.out.println(ConsoleColors.THEME_INFO + " Turn of: " + ConsoleColors.THEME_HIGHLIGHT
                               + currentTurnOwner + ConsoleColors.RESET);
            System.out.println();
        }

        // Movement and exploration actions
        System.out.println(ConsoleColors.THEME_SUCCESS + " MOVEMENT & EXPLORATION:" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "   1. Move to another room" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "   2. Search current room" + ConsoleColors.RESET);
        System.out.println();

        // Party management actions
        System.out.println(ConsoleColors.THEME_INFO + " PARTY MANAGEMENT:" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "   3. Manage inventory" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "   4. Show party status" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "   5. Show individual player status" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "   6. Rest party (heal)" + ConsoleColors.THEME_MUTED
                           + "  (Recover some HP)" + ConsoleColors.RESET);
        System.out.println();

        // Game management actions
        System.out.println(ConsoleColors.THEME_WARNING + " GAME OPTIONS:" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "   7. Save game" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "   8. Return to main menu" + ConsoleColors.RESET);

        // Contextual NPC interactions
        if (hasMerchant) {
            System.out.println();
            System.out.println(ConsoleColors.THEME_INFO + " NPC INTERACTIONS:" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.THEME_TEXT + "   9. Interact with merchant" + ConsoleColors.RESET);
        }

        System.out.println(ConsoleColors.THEME_SUBTITLE + "================================================="
                           + ConsoleColors.RESET);

        int upper = hasMerchant ? 9 : 8;
        int choice = GameInputManager.readInt("-> Choose action: ", 1, upper);
        // Auto-clear to avoid leaking state between turns
        clearTurnOwner();
        return choice;
    }

    /**
     * Shows the race selection menu and returns the selected option.
     *
     * @return the selected race option
     */
    public static int showRaceSelectionMenu() {
        System.out.println();
        System.out.println(ConsoleColors.THEME_SUBTITLE + "Select your character's race:" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + " 1. Human     - Balanced and versatile" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + " 2. Elf       - Agile and magical" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + " 3. Dwarf     - Strong and resilient" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + " 4. Halfling  - Lucky and nimble" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + " 5. Orc       - Powerful and fierce" + ConsoleColors.RESET);

        return GameInputManager.readInt("-> Choose race: ", 1, 5);
    }

    /**
     * Shows the class selection menu and returns the selected option.
     *
     * @return the selected class option
     */
    public static int showClassSelectionMenu() {
        System.out.println();
        System.out.println(ConsoleColors.THEME_SUBTITLE + "Select your character's class:" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + " 1. Warrior   - Strong melee fighter" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + " 2. Mage      - Powerful spellcaster" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + " 3. Rogue     - Stealthy and agile" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + " 4. Paladin   - Holy warrior" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + " 5. Cleric    - Healer and support" + ConsoleColors.RESET);

        return GameInputManager.readInt("-> Choose class: ", 1, 5);
    }

    /**
     * Shows the save/load menu and returns the selected option.
     *
     * @return the selected save/load option
     */
    public static int showSaveLoadMenu() {
        System.out.println("\n" + ConsoleColors.THEME_SUCCESS + "SAVE/LOAD GAME:" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "1. Save current game" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "2. Load saved game" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "3. Delete save file" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "4. Return" + ConsoleColors.RESET);

        return GameInputManager.readInt("-> Choose action: ", 1, 4);
    }

    /**
     * Shows a confirmation menu for important actions.
     *
     * @param action the action that needs confirmation
     * @return true if confirmed, false if canceled
     */
    public static boolean showConfirmationMenu(String action) {
        System.out.println("\n" + ConsoleColors.THEME_WARNING + "Confirm: " + action + "?" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "1. Yes" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "2. No" + ConsoleColors.RESET);

        int choice = GameInputManager.readInt("-> Choose: ", 1, 2);
        return choice == 1;
    }

    /**
     * Shows a pause menu with "Press Enter to continue" message.
     */
    public static void showContinuePrompt() {
        ConsoleView.pressEnterToContinue();
    }

    /**
     * Shows a pause menu with custom message.
     *
     * @param message the custom message to display
     */
    public static void showCustomPrompt(String message) {
        System.out.println(ConsoleColors.THEME_INFO + "\n" + message + ConsoleColors.RESET);
        ConsoleView.pressEnterToContinue();
    }

    /** Trading (TradingView). */
    public static int showTradingMenu() {
        System.out.println(ConsoleColors.THEME_WARNING + "\n=== TRADING POST ===" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "1. Buy items" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "2. Sell items" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "3. View shop inventory" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "4. View your gold" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_TEXT + "5. Leave trading post" + ConsoleColors.RESET);

        return GameInputManager.readInt("-> Choose action: ", 1, 5);
    }

    /**
     * Shows the party size selection menu.
     *
     * @return the selected number of players (1-4)
     */
    public static int showPartySizeMenu() {
        System.out
        .println(ConsoleColors.THEME_TEXT + "How many adventurers will join your party?" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.THEME_WARNING + "Choose between 1 and 4 players." + ConsoleColors.RESET);
        System.out.println();

        return GameInputManager.readInt("-> Number of players: ", 1, 4);
    }
}
