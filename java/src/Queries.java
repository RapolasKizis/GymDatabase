import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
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

    static void registerMember(Connection connection, Scanner scanner) {
        System.out.print("First name: ");
        String firstName = scanner.nextLine().strip();
        if (firstName.isBlank()) { //if the user just presses Enter after the "First name: " message, take it as cancelling the command
            return;
        }
        
        System.out.print("Last name: ");
        String lastName = scanner.nextLine().strip();
        if (lastName.isBlank()) {
            return;
        }

        System.out.print("Birth date: ");
        LocalDate birthDate;
        String birthDateInput = scanner.nextLine().strip();
        if (birthDateInput.isBlank()) {
            return;
        }
        try {
            birthDate = LocalDate.parse(birthDateInput);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date, use YYYY-MM-DD.");
            return;
        }

        System.out.print("Email address(-es): ");
        String emailInput = scanner.nextLine().strip();
        
        System.out.print("Phone number(-s): ");
        String phoneInput = scanner.nextLine().strip();

        List<String> emails = Helpers.splitValues(emailInput);
        List<String> phones = Helpers.splitValues(phoneInput);

        if (emails.isEmpty() && phones.isEmpty()) {
            System.out.println("A member needs at least one email or phone number.");
            return;
        }

        System.out.print("City (optional): ");
        String city = scanner.nextLine().strip();

        System.out.print("Street (optional): ");
        String street = scanner.nextLine().strip();

        System.out.print("Postal code (optional): ");
        String postalCode = scanner.nextLine().strip();

        try {
            connection.setAutoCommit(false);
            int memberId;

            try (PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO Member (first_name, last_name, birth_date, street, city, postal_code) " + 
                    "VALUES (?, ?, ?, NULLIF(?, ''), NULLIF(?, ''), NULLIF(?, '')) RETURNING member_id")) {
                preparedStatement.setString(1, firstName);
                preparedStatement.setString(2, lastName);
                preparedStatement.setDate(3, java.sql.Date.valueOf(birthDate));
                preparedStatement.setString(4, street);
                preparedStatement.setString(5, city);
                preparedStatement.setString(6, postalCode);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    memberId = resultSet.getInt(1);
                }
            }

            try (PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO MemberEmail (member_id, email) VALUES (?, ?)")) {
                for (String email : emails) {
                    preparedStatement.setInt(1, memberId);
                    preparedStatement.setString(2, email);
                    preparedStatement.executeUpdate();
                }
            }

            try (PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO MemberPhone (member_id, phone) VALUES (?, ?)")) {
                for (String phone : phones) {
                    preparedStatement.setInt(1, memberId);
                    preparedStatement.setString(2, phone);
                    preparedStatement.executeUpdate();
                }
            }

            connection.commit();
            System.out.println("Member registered, id " + memberId);

        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                System.out.println("Rollback failed: " + rollbackError.getMessage());
            }
            System.out.println("Registration failed, nothing was saved: " + e.getMessage());
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Could not restore auto-commit mode.");
            }
        }
    }
}
