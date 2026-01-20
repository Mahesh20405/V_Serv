package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class InputUtil {
    private static Scanner reader = new Scanner(System.in);
    private static DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public static String readString(String prompt) {
        System.out.print(prompt);
        return reader.nextLine().trim();
    }
    
    public static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = reader.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("✗ Invalid input. Please enter a number.");
            }
        }
    }
    
    public static LocalDate readDate(String prompt) {
        while (true) {
            try {
                System.out.print(prompt + " (yyyy-mm-dd): ");
                String input = reader.nextLine().trim();
                return LocalDate.parse(input, dateFormatter);
            } catch (DateTimeParseException e) {
                System.out.println("✗ Invalid date format. Use yyyy-mm-dd (e.g., 2026-01-22)");
            }
        }
    }
    
    public static void pause() {
        System.out.println("\nPress Enter to continue...");
        reader.nextLine();
    }
    
//    public static void clearScreen() {
//        System.out.print("\033[H\033[2J");
//        System.out.flush();
//    }
    
//    public static void printHeader(String title) {
//        System.out.println("\n" + "=".repeat(60));
//        System.out.println("  " + title);
//        System.out.println("=".repeat(60));
//    }
////    
//    public static void printSeparator() {
//        System.out.println("-".repeat(60));
//    }
}