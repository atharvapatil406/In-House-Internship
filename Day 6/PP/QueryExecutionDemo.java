import java.sql.*;

public class QueryExecutionDemo {
    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            
            String updateSql = "UPDATE students SET marks = 89.0 WHERE id = 101";
            int rowsAffected = stmt.executeUpdate(updateSql);
            System.out.println("1. executeUpdate(): " + rowsAffected + " row(s) affected.");

            System.out.println("\n2. executeQuery(): Fetching student records...");
            try (ResultSet rs = stmt.executeQuery("SELECT id, name, marks FROM students")) {
                while (rs.next()) {
                    System.out.println("   ID: " + rs.getInt("id") + " | Name: " + rs.getString("name") + " | Marks: " + rs.getDouble("marks"));
                }
            }

            // 3. execute() - Generic execution when SQL type is unknown at compile time
            System.out.println("\n3. execute(): Running dynamic SQL...");
            String dynamicSql = "SELECT name, course FROM students WHERE marks >= 90";
            boolean isResultSet = stmt.execute(dynamicSql);

            if (isResultSet) {
                try (ResultSet rs = stmt.getResultSet()) {
                    System.out.println("   ResultSet returned:");
                    while (rs.next()) {
                        System.out.println("   -> " + rs.getString("name") + " (" + rs.getString("course") + ")");
                    }
                }
            } else {
                int updateCount = stmt.getUpdateCount();
                System.out.println("   Update count returned: " + updateCount);
            }

        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
        }
    }
}
