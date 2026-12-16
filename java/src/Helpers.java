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
}
