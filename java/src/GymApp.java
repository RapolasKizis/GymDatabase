import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Scanner;

public class GymApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        final String URL;
        final String USER;
        final String PASSWORD;

        if (args.length > 0) {
            URL = args[0];
        } else {
            URL = "jdbc:postgresql://localhost:5432/studentu"; //hardcoded value for personal use, fix later
        }

        if (args.length > 1) {
            USER = args[1];
        } else {
            System.out.print("Username: ");
            USER = scanner.nextLine().strip();
        }
        
        java.io.Console console = System.console();
        if (console != null) {
            char[] pw = console.readPassword("Password: ");
            PASSWORD = new String(pw);
            Arrays.fill(pw, '\0');
        } else {
            System.out.print("Password: ");
            PASSWORD = scanner.nextLine().strip();
        }

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("Connected!");

            menu(connection, scanner);
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }

        scanner.close();
    }

    static void menu(Connection connection, Scanner scanner) throws SQLException {
        System.out.println("Type /help for available commands");

        while (true) {
            String command = scanner.nextLine();
            if (command.equalsIgnoreCase("/quit") || command.equalsIgnoreCase("/q")) {
                break;
            }

            switch (command.strip().toLowerCase()) {
                case "/help":
                    System.out.println("Not implemented yet");
                    break;
                
                case "/schedule":
                    Queries.showSchedule(connection);
                    break;
            
                default:
                    System.out.println("Invalid input.");
                    break;
            }
        }
    }
}