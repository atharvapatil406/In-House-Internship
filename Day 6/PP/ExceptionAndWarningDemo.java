import java.sql.*;

public class ExceptionAndWarningDemo {
    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            
            SQLWarning connWarning = conn.getWarnings();
            while (connWarning != null) {
                System.out.println("Connection Warning: " + connWarning.getMessage());
                connWarning = connWarning.getNextWarning();
            }
            conn.clearWarnings();

           
            System.out.println("Executing query on missing table to demonstrate SQLException handling...");
            stmt.executeQuery("SELECT * FROM non_existent_table");

            SQLWarning stmtWarning = stmt.getWarnings();
            while (stmtWarning != null) {
                System.out.println("Statement Warning: " + stmtWarning.getMessage());
                stmtWarning = stmtWarning.getNextWarning();
            }
            stmt.clearWarnings();

        } catch (SQLException e) {
            System.out.println("\n--- Caught SQLException ---");
            while (e != null) {
                System.out.println("Error Code : " + e.getErrorCode());
                System.out.println("SQL State  : " + e.getSQLState());
                System.out.println("Message    : " + e.getMessage());
                e = e.getNextException();
            }
        }
    }
}
