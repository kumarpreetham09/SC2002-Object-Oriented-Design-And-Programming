package Utility;

import Internship.InternshipFilterOptions;
import Internship.InternshipOpportunity;
import Student.Student;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.EnumSet;

/**
 * Helper for prompting users to configure internship filters.
 */
public class FilterInputHelper {

    public static void configureFilters(InternshipFilterOptions options) {
        if (options == null) {
            return;
        }
        boolean running = true;
        while (running) {
            InputUtils.printSmallDivider();
            System.out.println("\nCurrent Filters:");
            System.out.println("Status: " + (options.hasStatusFilter() ? options.getStatuses() : "All"));
            System.out.println("Level: " + (options.hasLevelFilter() ? options.getLevels() : "All"));
            System.out.println("Preferred Majors: " + (options.hasMajorFilter() ? options.getPreferredMajors() : "All"));
            System.out.println("Closing Date Before: " + (options.hasClosingDateFilter() ? options.getClosingDateBefore() : "None"));
            InputUtils.printSmallDivider();
            System.out.println("1. Toggle Status Filters");
            System.out.println("2. Toggle Level Filters");
            System.out.println("3. Toggle Preferred Major Filters");
            System.out.println("4. Set Closing Date Filter");
            System.out.println("5. Clear All Filters");
            System.out.println("6. Done");
            System.out.print("Enter choice (1-6): ");

            int choice = InputUtils.readInt();
            switch (choice) {
                case 1 -> toggleStatuses(options);
                case 2 -> toggleLevels(options);
                case 3 -> toggleMajors(options);
                case 4 -> setClosingDate(options);
                case 5 -> options.reset();
                case 6 -> running = false;
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    private static void toggleStatuses(InternshipFilterOptions options) {
        InternshipOpportunity.Status[] statuses = InternshipOpportunity.Status.values();
        printEnumOptions("Statuses", statuses);
        System.out.print("Enter number to toggle (0 to finish): ");
        while (true) {
            int selection = InputUtils.readInt();
            if (selection == 0) {
                break;
            }
            if (selection >= 1 && selection <= statuses.length) {
                toggleEnum(options.getStatuses(), statuses[selection - 1]);
                System.out.println("Updated statuses: " + options.getStatuses());
            } else {
                System.out.println("Invalid choice.");
            }
            System.out.print("Enter another number to toggle (0 to finish): ");
        }
    }

    private static void toggleLevels(InternshipFilterOptions options) {
        InternshipOpportunity.Level[] levels = InternshipOpportunity.Level.values();
        printEnumOptions("Levels", levels);
        System.out.print("Enter number to toggle (0 to finish): ");
        while (true) {
            int selection = InputUtils.readInt();
            if (selection == 0) {
                break;
            }
            if (selection >= 1 && selection <= levels.length) {
                toggleEnum(options.getLevels(), levels[selection - 1]);
                System.out.println("Updated levels: " + options.getLevels());
            } else {
                System.out.println("Invalid choice.");
            }
            System.out.print("Enter another number to toggle (0 to finish): ");
        }
    }

    private static void toggleMajors(InternshipFilterOptions options) {
        Student.Major[] majors = Student.Major.values();
        printEnumOptions("Majors", majors);
        System.out.print("Enter number to toggle (0 to finish): ");
        while (true) {
            int selection = InputUtils.readInt();
            if (selection == 0) {
                break;
            }
            if (selection >= 1 && selection <= majors.length) {
                toggleEnum(options.getPreferredMajors(), majors[selection - 1]);
                System.out.println("Updated majors: " + options.getPreferredMajors());
            } else {
                System.out.println("Invalid choice.");
            }
            System.out.print("Enter another number to toggle (0 to finish): ");
        }
    }

    private static <E extends Enum<E>> void printEnumOptions(String label, E[] values) {
        System.out.println("\nSelect " + label + ":");
        for (int i = 0; i < values.length; i++) {
            System.out.printf("%d. %s%n", i + 1, values[i]);
        }
        System.out.println("0. Done");
    }

    private static <E extends Enum<E>> void toggleEnum(EnumSet<E> set, E value) {
        if (set.contains(value)) {
            set.remove(value);
        } else {
            set.add(value);
        }
    }

    private static void setClosingDate(InternshipFilterOptions options) {
        System.out.print("Enter closing date (yyyy-MM-dd) or leave blank to clear: ");
        String input = InputUtils.nextLine().trim();
        if (input.isEmpty()) {
            options.setClosingDateBefore(null);
            return;
        }
        try {
            options.setClosingDateBefore(LocalDate.parse(input));
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Keeping previous value.");
        }
    }
}

