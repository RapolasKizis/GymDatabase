import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class GymApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String url = "jdbc:postgresql://localhost:5432/studentu";

        System.out.print("Username: ");
        String user = scanner.nextLine().strip();

        System.out.print("Password: "); //maybe somehow hide later
        String password = scanner.nextLine().strip();

        System.out.println();

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement preparedStatement = connection.prepareStatement("SELECT count(*) FROM Booking");
             ResultSet resultSet = preparedStatement.executeQuery()) {
            if (resultSet.next()) {
                System.out.println("Bookings: " + resultSet.getInt(1));
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }

        scanner.close();
    }
}