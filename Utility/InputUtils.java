package Utility;

import java.util.Scanner;

/**
 * Utility class for handling user input and display formatting.
 * Provides methods for reading various types of input and printing dividers.
 */
public class InputUtils {
    
    private static Scanner scanner = new Scanner(System.in);
    
    /**
     * Reads an integer from user input
     * @return The integer entered by the user
     */
    public static int readInt() {
        while (!scanner.hasNextInt()) {
            System.out.println("Invalid input! Please enter a number:");
            scanner.next();
        }
        int value = scanner.nextInt();
        scanner.nextLine(); // Clear the buffer
        return value;
    }
    
    /**
     * Reads a line of text from user input
     * @return The string entered by the user
     */
    public static String nextLine() {
        return scanner.nextLine();
    }
    
    /**
     * Reads a double from user input
     * @return The double entered by the user
     */
    public static double readDouble() {
        while (!scanner.hasNextDouble()) {
            System.out.println("Invalid input! Please enter a number:");
            scanner.next();
        }
        double value = scanner.nextDouble();
        scanner.nextLine(); // Clear the buffer
        return value;
    }
    
    /**
     * Prints a big divider for major sections
     */
    public static void printBigDivider() {
        System.out.println("\n===========================================================");
    }
    
    /**
     * Prints a small divider for subsections
     */
    public static void printSmallDivider() {
        System.out.println("-----------------------------------------------------------");
    }
    
    /**
     * Pauses execution until user presses Enter
     */
    public static void pauseForEnter() {
        System.out.print("Press Enter to continue...");
        scanner.nextLine();
    }
    
    /**
     * Clears the console (platform dependent)
     */
    public static void clearConsole() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            // If clearing fails, just print some blank lines
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }
    
    /**
     * Validates email format
     * @param email The email to validate
     * @return true if valid email format, false otherwise
     */
    public static boolean isValidEmail(String email) {
        return email != null && 
               email.contains("@") && 
               email.contains(".") &&
               email.indexOf("@") < email.lastIndexOf(".");
    }
    
    /**
     * Validates student ID format (U1234567A)
     * @param studentId The student ID to validate
     * @return true if valid format, false otherwise
     */
    public static boolean isValidStudentId(String studentId) {
        return studentId != null &&
               studentId.matches("^U\\d{7}[A-Z]$");
    }
}
