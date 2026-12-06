import java.sql.*;

public class UpdatableResultSetDemo {
    public static void main(String[] args) {
        String sql = "SELECT id, name, email, age, course, marks FROM students";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement(
                     ResultSet.TYPE_SCROLL_INSENSITIVE,
                     ResultSet.CONCUR_UPDATABLE);
             ResultSet rs = stmt.executeQuery(sql)) {

            // 1. Updating a row directly through ResultSet
            while (rs.next()) {
                if (rs.getInt("id") == 101) {
                    rs.updateDouble("marks", 95.5);
                    rs.updateRow(); // commits the update to the database
                    System.out.println("Updated marks to 95.5 for student ID 101.");
                    break;
                }
            }

            // 2. Inserting a new row directly through ResultSet
            rs.moveToInsertRow();
            rs.updateString("name", "New Student");
            rs.updateString("email", "newstudent_" + System.currentTimeMillis() + "@mail.com");
            rs.updateInt("age", 21);
            rs.updateString("course", "Cloud Computing");
            rs.updateDouble("marks", 88.0);
            rs.insertRow();
            rs.moveToCurrentRow();
            System.out.println("Inserted 'New Student' via Updatable ResultSet.");

            // 3. Deleting the 3rd row if at least 3 rows exist
            if (rs.absolute(3)) {
                int deletedId = rs.getInt("id");
                String deletedName = rs.getString("name");
                rs.deleteRow();
                System.out.println("Deleted 3rd row (ID: " + deletedId + ", Name: " + deletedName + ").");
            }

        } catch (SQLException e) {
            System.out.println("Updatable ResultSet Error: " + e.getMessage());
        }
    }
}
