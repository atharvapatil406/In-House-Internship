import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // 1. Add New Student
    public boolean addStudent(String name, String email, int age, String course, double marks) {
        String sql = "INSERT INTO students (name, email, age, course, marks) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, age);
            ps.setString(4, course);
            ps.setDouble(5, marks);

            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Error: Email '" + email + "' already exists in the database.");
        } catch (SQLException e) {
            System.out.println("Database Error while adding student: " + e.getMessage());
        }
        return false;
    }

    // 2. View All Students (Uses ResultSetMetaData for dynamic column headers & tabular formatting)
    public void viewAllStudents() {
        String sql = "SELECT * FROM students";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            printFormattedResultSet(rs);

        } catch (SQLException e) {
            System.out.println("Database Error while retrieving students: " + e.getMessage());
        }
    }

    // 3a. Search Student by ID
    public void searchStudentById(int id) {
        String sql = "SELECT * FROM students WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                printFormattedResultSet(rs);
            }
        } catch (SQLException e) {
            System.out.println("Database Error while searching by ID: " + e.getMessage());
        }
    }

    // 3b. Search Student by Name (Partial match supported via LIKE)
    public void searchStudentByName(String name) {
        String sql = "SELECT * FROM students WHERE name LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                printFormattedResultSet(rs);
            }
        } catch (SQLException e) {
            System.out.println("Database Error while searching by Name: " + e.getMessage());
        }
    }

    // Check if a student exists before updating/deleting
    public boolean studentExists(int id) {
        String sql = "SELECT id FROM students WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Database Error while checking student ID: " + e.getMessage());
        }
        return false;
    }

    // 4a. Update Student Course
    public boolean updateStudentCourse(int id, String newCourse) {
        String sql = "UPDATE students SET course = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newCourse);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Database Error while updating course: " + e.getMessage());
        }
        return false;
    }

    // 4b. Update Student Marks
    public boolean updateStudentMarks(int id, double newMarks) {
        String sql = "UPDATE students SET marks = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDouble(1, newMarks);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Database Error while updating marks: " + e.getMessage());
        }
        return false;
    }

    // 4c. Update Both Course and Marks
    public boolean updateStudentDetails(int id, String newCourse, double newMarks) {
        String sql = "UPDATE students SET course = ?, marks = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newCourse);
            ps.setDouble(2, newMarks);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Database Error while updating student details: " + e.getMessage());
        }
        return false;
    }

    // 5. Delete Student
    public boolean deleteStudent(int id) {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Database Error while deleting student: " + e.getMessage());
        }
        return false;
    }

    // 6. Display Table Metadata using ResultSetMetaData
    public void displayTableMetadata() {
        String sql = "SELECT * FROM students LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            System.out.println("\n==========================================================================");
            System.out.println("Table Name: " + metaData.getTableName(1).toUpperCase() + " | Total Columns: " + columnCount);
            System.out.println("==========================================================================");
            System.out.printf("%-6s | %-15s | %-15s | %-12s | %-10s%n",
                    "Col#", "Column Name", "SQL Type", "Display Size", "Nullable");
            System.out.println("--------------------------------------------------------------------------");

            for (int i = 1; i <= columnCount; i++) {
                String colName = metaData.getColumnName(i);
                String colType = metaData.getColumnTypeName(i);
                int displaySize = metaData.getColumnDisplaySize(i);
                String nullable = (metaData.isNullable(i) == ResultSetMetaData.columnNoNulls) ? "NO" : "YES";

                System.out.printf("%-6d | %-15s | %-15s | %-12d | %-10s%n",
                        i, colName, colType, displaySize, nullable);
            }
            System.out.println("==========================================================================\n");

        } catch (SQLException e) {
            System.out.println("Database Error while fetching metadata: " + e.getMessage());
        }
    }

    // Helper method: Dynamically builds column headers from ResultSetMetaData and prints formatted table
    private void printFormattedResultSet(ResultSet rs) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();

        List<String[]> rows = new ArrayList<>();
        int[] colWidths = new int[columnCount];

        // Initialize column widths using dynamic column names from ResultSetMetaData
        String[] headers = new String[columnCount];
        for (int i = 0; i < columnCount; i++) {
            headers[i] = metaData.getColumnLabel(i + 1).toUpperCase();
            colWidths[i] = headers[i].length();
        }

        // Read rows and compute max width per column
        while (rs.next()) {
            String[] row = new String[columnCount];
            for (int i = 0; i < columnCount; i++) {
                String val = rs.getString(i + 1);
                row[i] = (val == null) ? "NULL" : val;
                if (row[i].length() > colWidths[i]) {
                    colWidths[i] = row[i].length();
                }
            }
            rows.add(row);
        }

        if (rows.isEmpty()) {
            System.out.println("\n[Info] No student records found.\n");
            return;
        }

        // Build horizontal border
        StringBuilder border = new StringBuilder("+");
        for (int width : colWidths) {
            border.append("-".repeat(width + 2)).append("+");
        }

        System.out.println("\n" + border);
        // Print dynamic column headers
        System.out.print("|");
        for (int i = 0; i < columnCount; i++) {
            System.out.printf(" %-" + colWidths[i] + "s |", headers[i]);
        }
        System.out.println("\n" + border);

        // Print data rows
        for (String[] row : rows) {
            System.out.print("|");
            for (int i = 0; i < columnCount; i++) {
                System.out.printf(" %-" + colWidths[i] + "s |", row[i]);
            }
            System.out.println();
        }
        System.out.println(border);
        System.out.println("Total Records: " + rows.size() + "\n");
    }
}
