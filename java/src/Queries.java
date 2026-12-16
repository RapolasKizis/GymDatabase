import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Queries {
    static void bookClass(Connection connection, Scanner scanner) {
        showSubscriptions(connection);
        Integer subscriptionId = Helpers.readInt(scanner, "Subscription id: ");
        if (subscriptionId == null) {
            return;
        }

        showSchedule(connection);
        Integer classId = Helpers.readInt(scanner, "Class id: ");
        if (classId == null) {
            return;
        }

        try {
            int status = insertBooking(connection, subscriptionId, classId);
            if (status == 1) {
                System.out.println("Booked!");
            } else if (status == 0) {
                System.out.println("Already booked!");
            }
        } catch (SQLException e) {
            if ("P0001".equals(e.getSQLState())) {
                System.out.println(e.getMessage().split("\n")[0]);
            } else if ("23503".equals(e.getSQLState())) {
                System.out.println("No such subscription or class.");
            } else {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    static void cancelBooking(Connection connection, Scanner scanner) {
        showBookings(connection);
        Integer subscriptionId = Helpers.readInt(scanner, "Subscription id: ");
        if (subscriptionId == null) {
            return;
        }
        Integer classId = Helpers.readInt(scanner, "Class id: ");
        if (classId == null) {
            return;
        }

        try {
            int status = markCancelled(connection, subscriptionId, classId);
            if (status == 1) {
                System.out.println("Booking cancelled!");
            } else if (status == 0) {
                System.out.println("No active bookings with that subscription and class!");
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    static int deleteMember(Connection connection, int memberId) throws SQLException {
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM Member WHERE member_id = ?")) {
            preparedStatement.setInt(1, memberId);

            return preparedStatement.executeUpdate();
        }
    }

    static int deleteSubsMember(Connection connection, int memberId) throws SQLException {
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM Subscription WHERE member_id = ?")) {
            preparedStatement.setInt(1, memberId);

            return preparedStatement.executeUpdate();
        }
    }

        static void exchangeBooking(Connection connection, Scanner scanner, String argument) {
        Integer subscriptionId1;
        Integer subscriptionId2;
        Integer classId1;
        Integer classId2;

        if (argument.isEmpty()) {
            showBookings(connection);

            subscriptionId1 = Helpers.readInt(scanner, "Subscription id of the first member: ");
            if (subscriptionId1 == null) {
                return;
            }
            subscriptionId2 = Helpers.readInt(scanner, "Subscription id of the second member: ");
            if (subscriptionId2 == null) {
                return;
            }
            classId1 = Helpers.readInt(scanner, "Class id of the first member: ");
            if (classId1 == null) {
                return;
            }
            classId2 = Helpers.readInt(scanner, "Class id of the second member: ");
            if (classId2 == null) {
                return;
            }
        } else {
            String[] parts = argument.split("\\s+");
            if (parts.length != 4) {
                System.out.println("Usage: <sub1> <sub2> <cls1> <cls2>");
                return;
            }
            try {
                subscriptionId1 = Integer.parseInt(parts[0]);
                subscriptionId2 = Integer.parseInt(parts[1]);
                classId1 = Integer.parseInt(parts[2]);
                classId2 = Integer.parseInt(parts[3]);
            } catch (NumberFormatException e) {
                System.out.println("The arguments must be 4 integers.");
                return;
            }
        }

        if (subscriptionId1.equals(subscriptionId2)) {
            System.out.println("Choose a different member.");
            return;
        }

        if (classId1.equals(classId2)) {
            System.out.println("The members are in the same class.");
            return;
        }    

        try {
            connection.setAutoCommit(false);

            if (markCancelled(connection, subscriptionId1, classId1) == 0 ||
                    markCancelled(connection, subscriptionId2, classId2) == 0) {
                Helpers.tryRollback(connection);
                System.out.println("No active booking with that subscription and class.");
                return;
            }
            if (insertBooking(connection, subscriptionId1, classId2) == 0 ||
                    insertBooking(connection, subscriptionId2, classId1) == 0) {
                Helpers.tryRollback(connection);
                System.out.println("Already booked in the new class.");
                return;
            }

            connection.commit();
            System.out.println("Bookings exchanged!");
        } catch (SQLException e) {
            Helpers.tryRollback(connection);
            if ("P0001".equals(e.getSQLState())) {
                System.out.println(e.getMessage().split("\n")[0]);
            } else if ("23503".equals(e.getSQLState())) {
                System.out.println("No such subscription or class.");
            } else {
                System.out.println("Database error: " + e.getMessage());
            }
            System.out.println("Transfer failed, nothing was changed.");
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Could not restore auto-commit mode.");
            }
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

    static int insertBooking(Connection connection, int subscriptionId, int classId) throws SQLException { //no try/catch to let the users of the function decide the exception handling on their own
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO Booking (subscription_id, class_id) " +
                "VALUES (?, ?) " +
                "ON CONFLICT (subscription_id, class_id) " +
                "DO UPDATE SET status = 'booked', booked_at = CURRENT_TIMESTAMP " +
                "WHERE Booking.status = 'cancelled'")) {
            preparedStatement.setInt(1, subscriptionId);
            preparedStatement.setInt(2, classId);

            return preparedStatement.executeUpdate();
        }
    }

    static int markCancelled(Connection connection, int subscriptionId, int classId) throws SQLException {
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE Booking SET status = 'cancelled' " +
                "WHERE subscription_id = ? AND class_id = ? AND status = 'booked'")) {
            preparedStatement.setInt(1, subscriptionId);
            preparedStatement.setInt(2, classId);

            return preparedStatement.executeUpdate();
        }
    }

    static void moveBooking(Connection connection, Scanner scanner) {
        showBookings(connection);
        Integer subscriptionId = Helpers.readInt(scanner, "Subscription id: ");
        if (subscriptionId == null) {
            return;
        }
        Integer previousClassId = Helpers.readInt(scanner, "Previous class id: ");
        if (previousClassId == null) {
            return;
        }

        showSchedule(connection);
        Integer newClassId = Helpers.readInt(scanner, "New class id: ");
        if (newClassId == null) {
            return;
        }
        if (newClassId.equals(previousClassId)) {
            System.out.println("Choose a different class.");
            return;
        }

        try {
            connection.setAutoCommit(false);


            if (markCancelled(connection, subscriptionId, previousClassId) == 0) {
                Helpers.tryRollback(connection);
                System.out.println("No active booking with that subscription and class.");
                return;
            }
            if (insertBooking(connection, subscriptionId, newClassId) == 0) {
                Helpers.tryRollback(connection);
                System.out.println("Already booked in the new class.");
                return;
            }

            connection.commit();
            System.out.println("Booking moved!");
        } catch (SQLException e) {
            Helpers.tryRollback(connection);
            if ("P0001".equals(e.getSQLState())) {
                System.out.println(e.getMessage().split("\n")[0]);
            } else if ("23503".equals(e.getSQLState())) {
                System.out.println("No such subscription or class.");
            } else {
                System.out.println("Database error: " + e.getMessage());
            }
            System.out.println("Transfer failed, nothing was changed.");
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Could not restore auto-commit mode.");
            }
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
            Helpers.tryRollback(connection);
            System.out.println("Registration failed, nothing was saved: " + e.getMessage());
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Could not restore auto-commit mode.");
            }
        }
    }

    static void removeMember(Connection connection, Scanner scanner) { //real DBs would still like to keep past members because of the purchase histories and so on
        showMembers(connection);
        Integer memberId = Helpers.readInt(scanner, "Member id: ");
        if (memberId == null) {
            return;
        }
        System.out.printf("Would you like to delete a member with id %d? This action cannot be undone. Type 'yes' to confirm: ", memberId);
        String confirm = scanner.nextLine().strip();
        if (!"yes".equalsIgnoreCase(confirm)) {
            return;
        }

        try {
            connection.setAutoCommit(false);
            int statusSubs = deleteSubsMember(connection, memberId);

            if (deleteMember(connection, memberId) == 0) {
                Helpers.tryRollback(connection);
                System.out.println("No such member.");
                return;
            }

            connection.commit();
            System.out.println("Member deleted (" + statusSubs + " subscriptions removed).");
        } catch (SQLException e) {
            Helpers.tryRollback(connection);
            System.out.println("Database error: " + e.getMessage());
            System.out.println("Deletion failed, nothing was changed.");
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Could not restore auto-commit mode.");
            }
        }
    }

    static void showBookings(Connection connection) {
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT b.subscription_id, b.class_id, m.first_name, m.last_name, g.title, g.start_time " +
                "FROM Booking b " +
                "JOIN Subscription s ON s.subscription_id = b.subscription_id " +
                "JOIN Member m ON m.member_id = s.member_id " +
                "JOIN GroupClass g ON g.class_id = b.class_id " +
                "WHERE b.status = 'booked' " +
                "ORDER BY g.start_time, m.last_name");
             ResultSet resultSet = preparedStatement.executeQuery()) {

            int resultCount = 0;
            while (resultSet.next()) {
                if (resultCount == 0) {
                    System.out.printf(
                        "%-3s %-3s %-20s %-20s %-20s %-21s%n", "Sub", "Cls", "First name", "Last name", "Class", "Starts");
                }
                resultCount++;
                System.out.printf("%-3d %-3d %-20s %-20s %-20s %-21s%n",
                    resultSet.getInt("subscription_id"),
                    resultSet.getInt("class_id"),
                    resultSet.getString("first_name"),
                    resultSet.getString("last_name"),
                    resultSet.getString("title"),
                    resultSet.getTimestamp("start_time")
                );
            }
            if (resultCount == 0) {
                System.out.println("No active bookings.");
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    static void showMembers(Connection connection) {
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT member_id, first_name, last_name, birth_date " +
                "FROM Member " +
                "ORDER BY member_id");
            ResultSet resultSet = preparedStatement.executeQuery()) {

            int resultCount = 0;
            while (resultSet.next()) {
                if (resultCount == 0) {
                    System.out.printf(
                        "%-3s %-20s %-20s %-21s%n", "Id", "First name", "Last name", "Birth date");
                }
                resultCount++;
                System.out.printf("%-3d %-20s %-20s %-21s%n",
                    resultSet.getInt("member_id"),
                    resultSet.getString("first_name"),
                    resultSet.getString("last_name"),
                    resultSet.getString("birth_date")
                );
            }
            if (resultCount == 0) {
                System.out.println("No members.");
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    static void showSchedule(Connection connection) { //class schedule with free places
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT class_id, title, start_time, capacity, booked, free_places FROM ClassOccupancy ORDER BY start_time");
             ResultSet resultSet = preparedStatement.executeQuery()) {

            int resultCount = 0;
            while (resultSet.next()) {
                if (resultCount == 0) {
                    System.out.printf(
                        "%-3s %-18s %-21s %5s %6s %5s%n", "Cls", "Title", "Start time", "Total", "Booked", "Free");
                }
                resultCount++;
                System.out.printf("%-3d %-18s %-21s %5d %6d %5d%n",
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

    static void showSubscriptions(Connection connection) {
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT s.subscription_id, m.first_name, m.last_name, p.name AS plan, s.start_date, s.end_date " +
                "FROM Subscription s " +
                "JOIN Member m ON m.member_id = s.member_id " +
                "JOIN Plan p ON p.plan_id = s.plan_id " +
                "ORDER BY s.subscription_id");
            ResultSet resultSet = preparedStatement.executeQuery()) {
            
            int resultCount = 0;
            while (resultSet.next()) {
                if (resultCount == 0) {
                    System.out.printf(
                        "%-3s %-20s %-20s %-20s %-21s %-21s%n", "Sub", "First name", "Last name", "Plan", "Start date", "End date");
                }
                resultCount++;
                String endDate = resultSet.getString("end_date");
                if (endDate == null) {
                    endDate = "open";
                }

                System.out.printf("%-3d %-20s %-20s %-20s %-21s %-21s%n",
                    resultSet.getInt("subscription_id"),
                    resultSet.getString("first_name"),
                    resultSet.getString("last_name"),
                    resultSet.getString("plan"),
                    resultSet.getDate("start_date"),
                    endDate
                );
            }
            if (resultCount == 0) {
                System.out.println("No subscriptions.");
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
