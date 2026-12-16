import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Helpers {
    static Integer readInt(Scanner scanner, String prompt) {
        while(true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return null;
            }

            try {
                String input = scanner.nextLine().strip();
                if (input.isBlank()) {
                    return null;
                }

                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("That's not a valid number.");
            }
        }
    }

    static List<String> splitValues(String text) {
        List<String> values = new ArrayList<>();
        for (String part : text.split(",")) {
            String value = part.strip();
            if (!value.isEmpty()) {
                values.add(value);
            }
        }
        return values;
    }

    static void tryRollback(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            System.out.println("Rollback failed: " + rollbackError.getMessage());
        }
    }

    static void help() {
        System.out.println("Available commands:");
        System.out.println("  /schedule           show the class schedule with free places");
        System.out.println("  /find <last name>   find members by last name");
        System.out.println("  /register           register a new member");
        System.out.println("  /subscriptions      list all subscriptions");
        System.out.println("  /bookings           list active bookings");
        System.out.println("  /book               book a class for a subscription");
        System.out.println("  /cancel             cancel a booking");
        System.out.println("  /move               move a booking to another class");
        System.out.println("  /remove             delete a member with their subscriptions");
        System.out.println("  /exchange [s1 s2 c1 c2]  swap the classes of two members");
        System.out.println("  /help               show this list");
        System.out.println("  /quit or /q         exit");
        System.out.println();
        System.out.println("Press Enter on an empty line at any prompt to cancel the command.");
    }
}
