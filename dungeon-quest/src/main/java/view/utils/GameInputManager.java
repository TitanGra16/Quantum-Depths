package view.utils;

import java.util.Scanner;

/**
 * Manages user input from console and translates it into game actions.
 * This class is designed to isolate input logic from the rest of the
 * application,
 * making it easier to extend the application with a GUI in the future.
 */
public class GameInputManager {

    /**
     * Private constructor to prevent instantiation of this utility class.
     * All methods in this class are static and should be accessed directly.
     */
    private GameInputManager() {
        // Utility class
    }

    private static Scanner scanner = new Scanner(System.in);

    /**
     * Reads a line of text from user input and returns it.
     *
     * @return The read string.
     */
    public static String readLine() {
        return scanner.nextLine();
    }

    /**
     * Reads a line of text from user input and returns it in uppercase,
     * removing any leading and trailing whitespace.
     * Useful for case-insensitive commands.
     *
     * @return The read string, formatted in uppercase and without spaces.
     */
    public static String readCommand() {
        return readLine().trim().toUpperCase();
    }

    /**
     * Reads an integer from user input.
     * Handles non-numeric input with retry mechanism.
     *
     * @param prompt The message to display to the user.
     * @return The read integer.
     */
    public static int readInt(String prompt) {
        return readInt(prompt, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    /**
     * Reads an integer from user input within a specified range.
     * Handles non-numeric input and range validation with retry mechanism.
     *
     * @param prompt The message to display to the user.
     * @param min    The minimum allowed value (inclusive).
     * @param max    The maximum allowed value (inclusive).
     * @return The read integer within the specified range.
     */
    public static int readInt(String prompt, int min, int max) {
        int value = 0;
        boolean validInput = false;

        do {
            System.out.print(prompt);
            try {
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    System.out.println(
                            ConsoleColors.THEME_ERROR + "Please enter a valid integer number." + ConsoleColors.RESET);
                    continue;
                }
                value = Integer.parseInt(input);

                if (value >= min && value <= max) {
                    validInput = true;
                } else {
                    System.out.println(ConsoleColors.THEME_ERROR + "Please enter a number between " + min + " and "
                            + max + "." + ConsoleColors.RESET);
                }
            } catch (NumberFormatException e) {
                System.out.println(ConsoleColors.THEME_ERROR + "Invalid input. Please enter a valid integer number."
                        + ConsoleColors.RESET);
            }
        } while (!validInput);

        return value;
    }

    /**
     * Reads a choice from a list of provided options.
     *
     * @param prompt  The message to display to the user.
     * @param options An array of strings representing the valid options.
     * @return The user's valid choice (formatted as readCommand).
     */
    public static String readChoice(String prompt, String[] options) {
        String input;
        boolean valid = false;
        do {
            System.out.print(prompt + " (" + String.join("/", options) + "): ");
            input = readCommand();
            for (String option : options) {
                if (option.toUpperCase().equals(input)) {
                    valid = true;
                    break;
                }
            }
            if (!valid) {
                System.out.println(ConsoleColors.THEME_ERROR
                        + "Invalid choice. Please choose from the provided options." + ConsoleColors.RESET);
            }
        } while (!valid);
        return input;
    }

    /**
     * Reads a non-empty string from user input.
     * Continues to prompt until a valid non-empty string is entered.
     *
     * @param prompt The message to display to the user.
     * @return A non-empty trimmed string.
     */
    public static String readNonEmptyString(String prompt) {
        String input;
        do {
            System.out.print(prompt);
            input = readLine().trim();
            if (input.isEmpty()) {
                System.out.println(
                        ConsoleColors.THEME_ERROR + "Input cannot be empty. Please try again." + ConsoleColors.RESET);
            }
        } while (input.isEmpty());
        return input;
    }

    /**
     * Reads a string with length constraints.
     *
     * @param prompt    The message to display to the user.
     * @param minLength Minimum allowed length (inclusive).
     * @param maxLength Maximum allowed length (inclusive).
     * @return A string within the specified length constraints.
     */
    public static String readStringWithLength(String prompt, int minLength, int maxLength) {
        String input;
        boolean valid = false;

        do {
            System.out.print(prompt);
            input = readLine().trim();

            if (input.length() < minLength) {
                System.out.println(ConsoleColors.THEME_ERROR + "Input too short. Minimum length: " + minLength
                        + " characters." + ConsoleColors.RESET);
            } else if (input.length() > maxLength) {
                System.out.println(ConsoleColors.THEME_ERROR + "Input too long. Maximum length: " + maxLength
                        + " characters." + ConsoleColors.RESET);
            } else if (input.isEmpty()) {
                System.out.println(ConsoleColors.THEME_ERROR + "Input cannot be empty." + ConsoleColors.RESET);
            } else {
                valid = true;
            }
        } while (!valid);

        return input;
    }

    /**
     * Displays a confirmation prompt and returns the user's choice.
     *
     * @param message The confirmation message to display.
     * @return true if user confirms (Y/YES), false otherwise (N/NO).
     */
    public static boolean readConfirmation(String message) {
        System.out.println(ConsoleColors.THEME_WARNING + message + ConsoleColors.RESET);
        String choice = readChoice("Confirm", new String[] { "Y", "YES", "N", "NO" });
        return choice.equals("Y") || choice.equals("YES");
    }

    /**
     * Pauses execution and waits for user to press Enter.
     *
     * @param message Optional message to display before waiting.
     */
    public static void waitForEnter(String message) {
        if (message != null && !message.isEmpty()) {
            System.out.println(ConsoleColors.THEME_INFO + message + ConsoleColors.RESET);
        }
        System.out.print(ConsoleColors.THEME_MUTED + "Press Enter to continue..." + ConsoleColors.RESET);
        readLine();
    }

    /**
     * Pauses execution and waits for user to press Enter with default message.
     */
    public static void waitForEnter() {
        waitForEnter(null);
    }

    /**
     * Closes the scanner. Should be called at the end of the application
     * to release resources.
     */
    public static void closeScanner() {
        if (scanner != null) {
            scanner.close();
            scanner = null; // Set to null to avoid use after closing
        }
    }
}