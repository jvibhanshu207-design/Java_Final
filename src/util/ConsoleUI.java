/*
 * Project: Smart Library Management System
 * Developed By: Member 2 - [Student Name]
 * Module: Book Management and Console UI
 */
package util;

/**
 * ConsoleUI provides all the visual formatting for the application.
 * All methods are static -- just call ConsoleUI.printHeader("Title") anywhere.
 *
 * ANSI color codes are automatically disabled on terminals that don't support them.
 */
public class ConsoleUI {

    // ── ANSI Color Detection ──────────────────────────────────────────────────
    private static final boolean COLORS;

    static {
        boolean isWindows = System.getProperty("os.name", "").toLowerCase().contains("win");
        if (!isWindows) {
            COLORS = true; // Linux / Mac supports ANSI by default
        } else {
            // Windows Terminal sets WT_SESSION; ANSICON is another common enabler
            COLORS = System.getenv("WT_SESSION") != null
                  || System.getenv("ANSICON")    != null
                  || System.getenv("TERM")       != null;
        }
    }

    // ── ANSI Constants ────────────────────────────────────────────────────────
    private static final String RESET   = COLORS ? "\033[0m"    : "";
    private static final String RED     = COLORS ? "\033[31m"   : "";
    private static final String GREEN   = COLORS ? "\033[32m"   : "";
    private static final String YELLOW  = COLORS ? "\033[33m"   : "";
    private static final String BLUE    = COLORS ? "\033[34m"   : "";
    private static final String CYAN    = COLORS ? "\033[36m"   : "";
    private static final String MAGENTA = COLORS ? "\033[35m"   : "";
    private static final String BOLD    = COLORS ? "\033[1m"    : "";
    private static final String DIM     = COLORS ? "\033[2m"    : "";

    // Width of the main box used for headers
    private static final int WIDTH = 62;

    // ── Banner ────────────────────────────────────────────────────────────────
    /** Prints the big application banner shown at startup. */
    public static void printBanner() {
        System.out.println();
        System.out.println(CYAN + BOLD +
            "  ╔══════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(CYAN + BOLD +
            "  ║                                                          ║" + RESET);
        System.out.println(CYAN + BOLD +
            "  ║      📚  SMART LIBRARY MANAGEMENT SYSTEM  📚            ║" + RESET);
        System.out.println(CYAN + BOLD +
            "  ║                                                          ║" + RESET);
        System.out.println(CYAN + BOLD +
            "  ║         Advanced Java Console Application                ║" + RESET);
        System.out.println(CYAN + BOLD +
            "  ║                                                          ║" + RESET);
        System.out.println(CYAN + BOLD +
            "  ╚══════════════════════════════════════════════════════════╝" + RESET);
        System.out.println();
    }

    // ── Section Headers ───────────────────────────────────────────────────────
    /** Prints a prominent colored header for a major section. */
    public static void printHeader(String title) {
        System.out.println();
        String line = repeat("═", WIDTH);
        String padded = centerText(title, WIDTH - 2);
        System.out.println(BLUE + BOLD + "╔" + line + "╗" + RESET);
        System.out.println(BLUE + BOLD + "║" + RESET + BOLD + padded + RESET + BLUE + BOLD + "║" + RESET);
        System.out.println(BLUE + BOLD + "╚" + line + "╝" + RESET);
        System.out.println();
    }

    /** Prints a smaller sub-section header. */
    public static void printSubHeader(String title) {
        System.out.println();
        String line = repeat("─", WIDTH);
        System.out.println(CYAN + "┌" + line + "┐" + RESET);
        System.out.println(CYAN + "│" + RESET + BOLD + centerText(title, WIDTH - 2) + RESET + CYAN + "│" + RESET);
        System.out.println(CYAN + "└" + line + "┘" + RESET);
        System.out.println();
    }

    // ── Separator ─────────────────────────────────────────────────────────────
    public static void printSeparator() {
        System.out.println(DIM + repeat("─", WIDTH + 2) + RESET);
    }

    // ── Status Messages ───────────────────────────────────────────────────────
    public static void printSuccess(String msg) {
        System.out.println(GREEN + BOLD + "  ✓  " + RESET + GREEN + msg + RESET);
    }

    public static void printError(String msg) {
        System.out.println(RED + BOLD + "  ✗  " + RESET + RED + msg + RESET);
    }

    public static void printWarning(String msg) {
        System.out.println(YELLOW + BOLD + "  ⚠  " + RESET + YELLOW + msg + RESET);
    }

    public static void printInfo(String msg) {
        System.out.println(CYAN + "  ℹ  " + RESET + msg);
    }

    // ── Styled Menu ───────────────────────────────────────────────────────────
    /**
     * Prints a numbered menu inside a styled box.
     * options[0] is item [1], last element should be the "0. Exit/Logout" option.
     * Example: printMenu(new String[]{"Add Book", "Remove Book", "Logout"})
     */
    public static void printMenu(String[] options) {
        String line = repeat("─", WIDTH);
        System.out.println(MAGENTA + "  ┌" + line + "┐" + RESET);
        for (int i = 0; i < options.length - 1; i++) {
            String item = "  [" + (i + 1) + "]  " + options[i];
            System.out.println(MAGENTA + "  │" + RESET + padRight(item, WIDTH) + MAGENTA + "│" + RESET);
        }
        // The last option is always [0] (Exit/Back/Logout)
        String exitItem = "  [0]  " + options[options.length - 1];
        System.out.println(MAGENTA + "  │" + RESET + DIM + padRight(exitItem, WIDTH) + RESET + MAGENTA + "│" + RESET);
        System.out.println(MAGENTA + "  └" + line + "┘" + RESET);
        System.out.print(BOLD + "\n  Enter your choice: " + RESET);
    }

    // ── Table Printer ─────────────────────────────────────────────────────────
    /**
     * Prints a properly aligned table with auto-calculated column widths.
     * headers: column titles
     * rows: 2D array of data  (each row must have same length as headers)
     */
    public static void printTable(String[] headers, String[][] rows) {
        // Calculate max width for each column
        int[] widths = new int[headers.length];
        for (int i = 0; i < headers.length; i++) {
            widths[i] = headers[i].length();
        }
        for (String[] row : rows) {
            for (int i = 0; i < row.length && i < widths.length; i++) {
                String cell = row[i] == null ? "-" : row[i];
                if (cell.length() > widths[i]) widths[i] = cell.length();
            }
        }

        // Build separator line: +--------+--------+
        StringBuilder sep = new StringBuilder("  +");
        for (int w : widths) sep.append(repeat("-", w + 2)).append("+");

        System.out.println(CYAN + sep + RESET);

        // Print header row
        StringBuilder headerRow = new StringBuilder("  |");
        for (int i = 0; i < headers.length; i++) {
            headerRow.append(" ").append(BOLD).append(padRight(headers[i], widths[i]))
                     .append(RESET).append(" |");
        }
        System.out.println(headerRow);
        System.out.println(CYAN + sep + RESET);

        // Print data rows
        if (rows.length == 0) {
            System.out.println("  |" + centerText("No records found.", totalWidth(widths)) + "|");
        } else {
            for (String[] row : rows) {
                StringBuilder dataRow = new StringBuilder("  |");
                for (int i = 0; i < headers.length; i++) {
                    String cell = (i < row.length && row[i] != null) ? row[i] : "-";
                    dataRow.append(" ").append(padRight(cell, widths[i])).append(" |");
                }
                System.out.println(dataRow);
            }
        }
        System.out.println(CYAN + sep + RESET);
        System.out.println();
    }

    // ── Analytics Dashboard Cards ─────────────────────────────────────────────
    /**
     * Prints statistics as a grid of cards, 2 per row.
     * labels and values must have the same length.
     */
    public static void printDashboard(String[] labels, String[] values) {
        int cardWidth = 28;
        String cardLine = repeat("─", cardWidth);

        for (int i = 0; i < labels.length; i += 2) {
            // Top border
            System.out.print("  ┌" + cardLine + "┐");
            if (i + 1 < labels.length) System.out.print("  ┌" + cardLine + "┐");
            System.out.println();

            // Label row
            System.out.print("  │" + CYAN + centerText(labels[i], cardWidth) + RESET + "│");
            if (i + 1 < labels.length)
                System.out.print("  │" + CYAN + centerText(labels[i + 1], cardWidth) + RESET + "│");
            System.out.println();

            // Value row
            System.out.print("  │" + BOLD + YELLOW + centerText(values[i], cardWidth) + RESET + "│");
            if (i + 1 < labels.length)
                System.out.print("  │" + BOLD + YELLOW + centerText(values[i + 1], cardWidth) + RESET + "│");
            System.out.println();

            // Bottom border
            System.out.print("  └" + cardLine + "┘");
            if (i + 1 < labels.length) System.out.print("  └" + cardLine + "┘");
            System.out.println();
        }
        System.out.println();
    }

    // ── Prompt Helper ─────────────────────────────────────────────────────────
    public static void printPrompt(String msg) {
        System.out.print(BOLD + "  " + msg + ": " + RESET);
    }

    // ── Private Helpers ───────────────────────────────────────────────────────
    private static String repeat(String ch, int times) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < times; i++) sb.append(ch);
        return sb.toString();
    }

    private static String padRight(String s, int width) {
        if (s.length() >= width) return s.substring(0, width);
        return s + repeat(" ", width - s.length());
    }

    private static String centerText(String s, int width) {
        if (s.length() >= width) return s.substring(0, width);
        int pad = (width - s.length()) / 2;
        int extra = (width - s.length()) % 2;
        return repeat(" ", pad) + s + repeat(" ", pad + extra);
    }

    private static int totalWidth(int[] widths) {
        int total = 0;
        for (int w : widths) total += w + 3;
        return total - 1;
    }
}
