import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Queries {
    static void showSchedule(Connection connection) { //class schedule with free places
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT class_id, title, start_time, capacity, booked, free_places FROM ClassOccupancy ORDER BY start_time");
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                System.out.printf("%-3d %-18s %-21s %3d %3d %3d%n",
                    resultSet.getInt("class_id"),
                    resultSet.getString("title"),
                    resultSet.getTimestamp("start_time"),
                    resultSet.getInt("capacity"),
                    resultSet.getInt("booked"),
                    resultSet.getInt("free_places")
                );
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
