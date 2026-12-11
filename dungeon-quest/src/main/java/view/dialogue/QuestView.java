package view.dialogue;

import datamodel.Map;
import datamodel.Quest;
import datamodel.QuestObjective;
import view.utils.ConsoleColors;
import view.ConsoleView;
import view.game.GameView;

/**
 * View class for handling quest-related user interface displays and
 * interactions.
 */
public class QuestView {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private QuestView() {
        // Utility class
    }

    /**
     * Shows the main quest menu and handles user interactions.
     *
     * @param map the current map containing the main quest
     */
    public static void showQuestMenu(Map map) {
        GameView.clearPrint();
        System.out.println(ConsoleColors.BLUE_BOLD + "\n=== MAIN QUEST ===" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.WHITE + "-------------------------------------------" + ConsoleColors.RESET);

        Quest mainQuest = map.getQuest();
        if (mainQuest != null) {
            displayQuestDetails(mainQuest);
        } else {
            System.out.println(ConsoleColors.RED + "\nError: Main quest not initialized!" + ConsoleColors.RESET);
            ConsoleView.pressEnterToContinue();
        }

        ConsoleView.pressEnterToContinue();
    }

    /**
     * Displays detailed information about a specific quest.
     *
     * @param quest the quest to display details for
     */
    public static void displayQuestDetails(Quest quest) {
        GameView.clearPrint();
        System.out.println(ConsoleColors.BLUE_BOLD + "\n=== QUEST DETAILS ===" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.WHITE + "-------------------------------------------" + ConsoleColors.RESET);

        // Quest header
        System.out.println(
                ConsoleColors.YELLOW_BOLD + "Quest: " + ConsoleColors.WHITE + quest.getName() + ConsoleColors.RESET);
        System.out.println(ConsoleColors.YELLOW_BOLD + "Description: " + ConsoleColors.WHITE + quest.getDescription()
                + ConsoleColors.RESET);
        System.out.println(ConsoleColors.YELLOW_BOLD + "Status: " +
                (quest.isCompleted() ? ConsoleColors.GREEN + "Completed" : ConsoleColors.BLUE + "In Progress") +
                ConsoleColors.RESET);

        // Quest objective
        System.out.println(ConsoleColors.WHITE + "\n--- Objective ---" + ConsoleColors.RESET);
        showQuestObjective(quest.getObjective());

        // Quest rewards
        System.out.println(ConsoleColors.WHITE + "\n--- Rewards ---" + ConsoleColors.RESET);
        if (quest.getReward() != null && !quest.getReward().getItems().isEmpty()) {
            System.out.println(ConsoleColors.GREEN + quest.getReward().toString() + ConsoleColors.RESET);
        } else {
            System.out.println(ConsoleColors.RED + "No rewards specified" + ConsoleColors.RESET);
        }
        System.out.println(ConsoleColors.WHITE + "-------------------------------------------" + ConsoleColors.RESET);
        ConsoleView.pressEnterToContinue();
    }

    /**
     * Shows the current progress of a quest.
     *
     * @param quest the quest to show progress for
     */
    public static void showQuestProgress(Quest quest) {
        System.out.println(ConsoleColors.YELLOW_BOLD + quest.getName() + ConsoleColors.RESET);
        System.out.println(ConsoleColors.WHITE + quest.getDescription() + ConsoleColors.RESET);

        QuestObjective objective = quest.getObjective();
        int percentage = (objective.getCurrentAmount() * 100) / objective.getTargetAmount();

        System.out.println(ConsoleColors.BLUE + "Progress: [" +
                ConsoleColors.GREEN + "=".repeat(percentage / 5) +
                ConsoleColors.GREY + "-".repeat(20 - (percentage / 5)) +
                ConsoleColors.BLUE + "] " + percentage + "%" + ConsoleColors.RESET);
        System.out.println();
    }

    /**
     * Shows details about a quest objective.
     *
     * @param objective the objective to display details for
     */
    public static void showQuestObjective(QuestObjective objective) {
        System.out.println(ConsoleColors.YELLOW + objective.getDescription() + ConsoleColors.RESET);
        System.out.println(ConsoleColors.WHITE + "Progress: " +
                objective.getCurrentAmount() + "/" + objective.getTargetAmount() +
                (objective.isCompleted() ? ConsoleColors.GREEN + " (Completed)" : "") +
                ConsoleColors.RESET);
    }
}
