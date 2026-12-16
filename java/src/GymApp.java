import java.sql.Connection;
import java.sql.DriverManager;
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
            if (!scanner.hasNextLine()) {
                return;
            }
            USER = scanner.nextLine().strip();
        }
        
        java.io.Console console = System.console();
        if (console != null) {
            char[] pw = console.readPassword("Password: ");
            if (pw == null) {
                System.out.println("No password entered.");
                return;
            }
            PASSWORD = new String(pw);
            Arrays.fill(pw, '\0');
        } else {
            System.out.print("Password: ");
            if (!scanner.hasNextLine()) {
                return;
            }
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

    static void menu(Connection connection, Scanner scanner) {
        System.out.println("Type /help for available commands");

        while (scanner.hasNextLine()) {
            String input = scanner.nextLine();
            String[] parts = input.strip().split("\\s+", 2);
            String command = parts[0].toLowerCase();
            String argument = parts.length > 1 ? parts[1] : "";

            if (command.equals("/quit") || command.equals("/q")) {
                break;
            }
            if (command.isEmpty()) {
                continue;
            }

            switch (command) {
                case "/help":
                    Helpers.help();
                    break;
                
                case "/schedule":
                    Queries.showSchedule(connection);
                    break;

                case "/find":
                    Queries.findMembers(connection, argument);
                    break;

                case "/register":
                    Queries.registerMember(connection, scanner);
                    break;

                case "/bookings":
                    Queries.showBookings(connection);
                    break;

                case "/subscriptions":
                    Queries.showSubscriptions(connection);
                    break;

                case "/book":
                    Queries.bookClass(connection, scanner);
                    break;

                case "/cancel":
                    Queries.cancelBooking(connection, scanner);
                    break;
                
                case "/move":
                    Queries.moveBooking(connection, scanner);
                    break;

                case "/remove":
                    Queries.removeMember(connection, scanner);
                    break;

                case "/exchange":
                    Queries.exchangeBooking(connection, scanner, argument);
                    break;
            
                default:
                    System.out.println("Invalid input.");
                    break;
            }
        }
    }
}