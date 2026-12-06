import java.sql.*;

public class TransactionDemo {
    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection()) {
            // Part A: Manual Commit & Rollback (Fund Transfer)
            System.out.println("=== Part A: Fund Transfer Transaction ===");
            conn.setAutoCommit(false); // Start transaction

            try (PreparedStatement debitStmt = conn.prepareStatement("UPDATE accounts SET balance = balance - 5000 WHERE id = 1");
                 PreparedStatement creditStmt = conn.prepareStatement("UPDATE accounts SET balance = balance + 5000 WHERE id = 2")) {

                debitStmt.executeUpdate();
                creditStmt.executeUpdate();

                conn.commit(); // Both succeed
                System.out.println("Transaction committed: Transferred 5000 from Account 1 to Account 2.");
            } catch (SQLException e) {
                conn.rollback(); // Undo everything
                System.out.println("Transaction rolled back due to error: " + e.getMessage());
            }

            // Part B: Savepoints (Partial Rollback)
            System.out.println("\n=== Part B: Savepoint Partial Rollback ===");
            Savepoint sp1 = null;
            try (PreparedStatement debitAgain = conn.prepareStatement("UPDATE accounts SET balance = balance - 2000 WHERE id = 1");
                 Statement failingStmt = conn.createStatement()) {

                debitAgain.executeUpdate();
                sp1 = conn.setSavepoint("AfterDebit");
                System.out.println("Debited 2000 from Account 1 and created Savepoint 'AfterDebit'.");

                // Simulate a failure after the savepoint
                failingStmt.executeUpdate("UPDATE invalid_table SET balance = 0");
                conn.commit();

            } catch (SQLException e) {
                if (sp1 != null) {
                    conn.rollback(sp1); // Rollback only to savepoint
                    conn.commit();      // Commit work done prior to savepoint
                    System.out.println("Rolled back to Savepoint 'AfterDebit' (prior debit preserved, failed query undone).");
                } else {
                    conn.rollback();
                    System.out.println("Full rollback executed.");
                }
            } finally {
                conn.setAutoCommit(true);
            }

            // Display final account balances
            try (Statement checkStmt = conn.createStatement();
                 ResultSet rs = checkStmt.executeQuery("SELECT * FROM accounts")) {
                System.out.println("\n--- Final Account Balances ---");
                while (rs.next()) {
                    System.out.println("ID: " + rs.getInt("id") + " | " + rs.getString("account_holder") + " | Balance: " + rs.getBigDecimal("balance"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
