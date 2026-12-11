package view.utils;

/**
 * Utility class containing ANSI escape codes for coloring console output.
 * Provides constants for text color, background color, bold, underline, and
 * reset.
 */
public class ConsoleColors {

    /**
     * Private constructor to prevent instantiation of this utility class.
     * All constants in this class should be accessed directly.
     */
    private ConsoleColors() {
        // Utility class
    }

    /** Text Reset */
    public static final String RESET = "\033[0m"; // Text Reset

    /** Black regular color */
    public static final String BLACK = "\033[0;30m"; // BLACK
    /** Red regular color */
    public static final String RED = "\033[0;31m"; // RED
    /** Green regular color */
    public static final String GREEN = "\033[0;32m"; // GREEN
    /** Yellow regular color */
    public static final String YELLOW = "\033[0;33m"; // YELLOW
    /** Blue regular color */
    public static final String BLUE = "\033[0;34m"; // BLUE
    /** Purple regular color */
    public static final String PURPLE = "\033[0;35m"; // PURPLE
    /** Cyan regular color */
    public static final String CYAN = "\033[0;36m"; // CYAN
    /** White regular color */
    public static final String WHITE = "\033[0;37m"; // WHITE
    /** Grey regular color */
    public static final String GREY = "\033[0;90m"; // GREY

    /** Black bold color */
    public static final String BLACK_BOLD = "\033[1;30m"; // BLACK
    /** Red bold color */
    public static final String RED_BOLD = "\033[1;31m"; // RED
    /** Green bold color */
    public static final String GREEN_BOLD = "\033[1;32m"; // GREEN
    /** Yellow bold color */
    public static final String YELLOW_BOLD = "\033[1;33m"; // YELLOW
    /** Blue bold color */
    public static final String BLUE_BOLD = "\033[1;34m"; // BLUE
    /** Purple bold color */
    public static final String PURPLE_BOLD = "\033[1;35m"; // PURPLE
    /** Cyan bold color */
    public static final String CYAN_BOLD = "\033[1;36m"; // CYAN
    /** White bold color */
    public static final String WHITE_BOLD = "\033[1;37m"; // WHITE

    /** Red bold high intensity color */
    public static final String RED_BOLD_BRIGHT = "\033[1;91m"; // RED
    /** Cyan bold high intensity color */
    public static final String CYAN_BOLD_BRIGHT = "\033[1;96m"; // CYAN

    // Use these across views for consistent look & feel. They map to ANSI codes
    // above.
    public static final String THEME_TITLE = CYAN_BOLD_BRIGHT;
    public static final String THEME_SUBTITLE = CYAN_BOLD;
    public static final String THEME_BORDER = CYAN_BOLD;
    public static final String THEME_TEXT = WHITE;
    public static final String THEME_MUTED = GREY;
    public static final String THEME_INFO = BLUE;
    public static final String THEME_SUCCESS = GREEN_BOLD;
    public static final String THEME_WARNING = YELLOW_BOLD;
    public static final String THEME_ERROR = RED_BOLD_BRIGHT;
    public static final String THEME_HIGHLIGHT = YELLOW_BOLD;
}