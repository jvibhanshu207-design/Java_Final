/*
 * Project: Smart Library Management System
 * Developed By: Member 1 - [Student Name]
 * Module: Authentication and User Management
 */
package util;

import java.util.Scanner;

/**
 * InputValidator provides helper methods to safely read and validate user input.
 * All methods are static -- just call InputValidator.getString(scanner, "Enter name")
 */
public class InputValidator {

    /**
     * Reads an integer from the user within [min, max].
     * Keeps asking until the user enters a valid number in range.
     */
    public static int getInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print("  " + prompt + ": ");
            String input = sc.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("  Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  Invalid input. Please enter a number.");
            }
        }
    }

    /**
     * Reads a non-empty String from the user.
     * Keeps asking until something is typed.
     */
    public static String getString(Scanner sc, String prompt) {
        while (true) {
            System.out.print("  " + prompt + ": ");
            String input = sc.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("  This field cannot be empty. Please try again.");
        }
    }

    /**
     * Reads a String from the user -- may be empty/blank (optional field).
     */
    public static String getOptionalString(Scanner sc, String prompt) {
        System.out.print("  " + prompt + " (optional): ");
        return sc.nextLine().trim();
    }

    /**
     * Keeps asking for input until a valid email is entered.
     */
    public static String getEmail(Scanner sc, String prompt) {
        while (true) {
            System.out.print("  " + prompt + ": ");
            String input = sc.nextLine().trim();
            if (isValidEmail(input)) {
                return input;
            }
            System.out.println("  Invalid email format. Example: student@gmail.com");
        }
    }

    /**
     * Keeps asking for input until a valid 10-digit phone is entered.
     */
    public static String getPhone(Scanner sc, String prompt) {
        while (true) {
            System.out.print("  " + prompt + ": ");
            String input = sc.nextLine().trim();
            if (isValidPhone(input)) {
                return input;
            }
            System.out.println("  Invalid phone. Enter a 10-digit number.");
        }
    }

    /** Returns true if the email matches a basic pattern like x@y.z */
    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[\\w._%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    /** Returns true if the phone is exactly 10 digits. */
    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("\\d{10}");
    }
}
