import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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

    static void findMembers(Connection connection, String argument) {
        String cleaned = argument.replace("%", "").replace("_", "");
        if (cleaned.isBlank()) {
            System.out.println("Usage: /find <last name>");
            return;
        }

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT m.member_id, m.first_name, m.last_name, e.email " +
                "FROM Member m " +
                "LEFT JOIN MemberEmail e ON e.member_id = m.member_id " +
                "WHERE m.last_name ILIKE ? " +
                "ORDER BY m.last_name, m.first_name")) {

            preparedStatement.setString(1, "%" + cleaned + "%");

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                int resultCount = 0;
                while(resultSet.next()) {
                    resultCount++;
                    String email = resultSet.getString("email");
                    if (email == null) {
                        email = "-";
                    }

                    System.out.printf("%-3d %-20s %-20s %-20s%n",
                        resultSet.getInt("member_id"),
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name"),
                        email
                    );
                }
                if (resultCount == 0) {
                    System.out.println("No members found.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
