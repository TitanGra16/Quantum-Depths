package view.dialogue;

import datamodel.Merchant;
import datamodel.Player;
import service.impl.DialogueService;
import view.game.GameView;
import view.inventory.TradingView;
import view.utils.ConsoleColors;
import view.ConsoleView;
import view.utils.GameInputManager;

/**
 * View class for handling dialogue-related user interface displays and
 * interactions.
 * Provides methods for displaying merchant dialogues and managing dialogue
 * interactions.
 */
public class DialogueView {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private DialogueView() {
        // Utility class
    }

    /**
     * Shows the main dialogue menu and handles user interaction with the merchant.
     *
     * @param player   the player interacting with the merchant
     * @param merchant the merchant being interacted with
     */
    public static void showDialogueMenu(Player player, Merchant merchant) {
        boolean exit = false;
        while (!exit) {
            GameView.clearPrint();
            System.out.println(ConsoleColors.YELLOW_BOLD + "\n=== MERCHANT DIALOGUE ===" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.YELLOW + "Speaking with: " + merchant.getName() + ConsoleColors.RESET);
            System.out.println(ConsoleColors.CYAN + "\n" + DialogueService.talkTo(merchant) + ConsoleColors.RESET);

            System.out.println("\nWhat would you like to do?");
            System.out.println(ConsoleColors.WHITE + "1. Continue conversation" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.WHITE + "2. Trade with merchant" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.WHITE + "3. End conversation" + ConsoleColors.RESET);

            int choice = GameInputManager.readInt("\nEnter your choice (1-3): ");

            try {
                switch (choice) {
                    case 1 -> displayDialogue(DialogueService.talkTo(merchant), merchant);
                    case 2 -> TradingView.showTradingMenu(player, merchant);
                    case 3 -> exit = true;
                    default -> {
                        System.out.println(
                                ConsoleColors.RED + "\nInvalid choice! Please try again." + ConsoleColors.RESET);
                        ConsoleView.pressEnterToContinue();
                    }
                }
            } catch (Exception e) {
                System.out.println(ConsoleColors.RED + "\nAn error occurred: " + e.getMessage() + ConsoleColors.RESET);
                ConsoleView.pressEnterToContinue();
            }
        }
    }

    /**
     * Displays a single dialogue message from the merchant.
     *
     * @param dialogue the dialogue message to display
     * @param merchant the merchant speaking the dialogue
     */
    public static void displayDialogue(String dialogue, Merchant merchant) {
        GameView.clearPrint();
        System.out
                .println(ConsoleColors.YELLOW_BOLD + "\n=== " + merchant.getName() + " says ===" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.CYAN + dialogue + ConsoleColors.RESET);
        ConsoleView.pressEnterToContinue();
    }

    /**
     * Shows a specific type of dialogue (greeting, business, story).
     *
     * @param merchant     the merchant speaking
     * @param dialogueType the type of dialogue to display
     */
    public static void showDialogueByType(Merchant merchant, String dialogueType) {
        GameView.clearPrint();
        String title = switch (dialogueType.toLowerCase()) {
            case "greeting" -> "GREETING";
            case "shop" -> "BUSINESS TALK";
            case "story" -> "STORY TIME";
            default -> "CONVERSATION";
        };

        System.out.println(ConsoleColors.YELLOW_BOLD + "\n=== " + title + " ===" + ConsoleColors.RESET);
        System.out.println(
                ConsoleColors.CYAN + DialogueService.getDialogueByType(merchant, dialogueType) + ConsoleColors.RESET);
        ConsoleView.pressEnterToContinue();
    }
}