import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    private final TransactionDAO transactionDAO = new TransactionDAO();

    public int createAccount(Account account) throws SQLException {
        String sql = "INSERT INTO accounts (account_holder, email, balance, account_type, created_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, account.getAccountHolder());
                pstmt.setString(2, account.getEmail());
                pstmt.setBigDecimal(3, account.getBalance());
                pstmt.setString(4, account.getAccountType());
                pstmt.setDate(5, account.getCreatedDate());

                int affected = pstmt.executeUpdate();
                if (affected == 0) {
                    conn.rollback();
                    return -1;
                }

                int generatedId = -1;
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedId = keys.getInt(1);
                    }
                }

                if (generatedId != -1 && account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
                    transactionDAO.logTransaction(conn, generatedId, "CREDIT", account.getBalance(), "Initial Account Deposit");
                }

                conn.commit();
                return generatedId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public Account getAccountById(int accountId) throws SQLException {
        String sql = "SELECT account_id, account_holder, email, balance, account_type, created_date FROM accounts WHERE account_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, accountId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Account acc = new Account();
                    acc.setAccountId(rs.getInt("account_id"));
                    acc.setAccountHolder(rs.getString("account_holder"));
                    acc.setEmail(rs.getString("email"));
                    acc.setBalance(rs.getBigDecimal("balance"));
                    acc.setAccountType(rs.getString("account_type"));
                    acc.setCreatedDate(rs.getDate("created_date"));
                    return acc;
                }
            }
        }
        return null;
    }

    public BigDecimal deposit(int accountId, BigDecimal amount) throws SQLException {
        String selectSql = "SELECT balance FROM accounts WHERE account_id = ? FOR UPDATE";
        String updateSql = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement checkStmt = conn.prepareStatement(selectSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {

                checkStmt.setInt(1, accountId);
                BigDecimal currentBalance;
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return null;
                    }
                    currentBalance = rs.getBigDecimal("balance");
                }

                updateStmt.setBigDecimal(1, amount);
                updateStmt.setInt(2, accountId);
                updateStmt.executeUpdate();

                transactionDAO.logTransaction(conn, accountId, "CREDIT", amount, "Cash Deposit");
                conn.commit();

                return currentBalance.add(amount);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public BigDecimal withdraw(int accountId, BigDecimal amount) throws SQLException, InsufficientBalanceException {
        String selectSql = "SELECT balance FROM accounts WHERE account_id = ? FOR UPDATE";
        String updateSql = "UPDATE accounts SET balance = balance - ? WHERE account_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement checkStmt = conn.prepareStatement(selectSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {

                checkStmt.setInt(1, accountId);
                BigDecimal currentBalance;
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return null;
                    }
                    currentBalance = rs.getBigDecimal("balance");
                }

                if (currentBalance.compareTo(amount) < 0) {
                    conn.rollback();
                    throw new InsufficientBalanceException(
                            "Insufficient balance! Available: " + currentBalance + ", Requested: " + amount);
                }

                updateStmt.setBigDecimal(1, amount);
                updateStmt.setInt(2, accountId);
                updateStmt.executeUpdate();

                transactionDAO.logTransaction(conn, accountId, "DEBIT", amount, "Cash Withdrawal");
                conn.commit();

                return currentBalance.subtract(amount);
            } catch (SQLException | InsufficientBalanceException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void transferFunds(int fromAccountId, int toAccountId, BigDecimal amount)
            throws SQLException, InsufficientBalanceException {

        String lockSql = "SELECT balance FROM accounts WHERE account_id = ? FOR UPDATE";
        String debitSql = "UPDATE accounts SET balance = balance - ? WHERE account_id = ?";
        String creditSql = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            Savepoint afterDebitSavepoint = null;

            try (PreparedStatement lockStmt = conn.prepareStatement(lockSql);
                 PreparedStatement debitStmt = conn.prepareStatement(debitSql);
                 PreparedStatement creditStmt = conn.prepareStatement(creditSql)) {

                lockStmt.setInt(1, fromAccountId);
                BigDecimal senderBalance;
                try (ResultSet rs = lockStmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Sender Account ID " + fromAccountId + " does not exist.", "45000", 1001);
                    }
                    senderBalance = rs.getBigDecimal("balance");
                }

                if (senderBalance.compareTo(amount) < 0) {
                    throw new InsufficientBalanceException(
                            "Insufficient funds in Account " + fromAccountId + ". Available: " + senderBalance);
                }

                lockStmt.setInt(1, toAccountId);
                try (ResultSet rs = lockStmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Receiver Account ID " + toAccountId + " does not exist.", "45000", 1002);
                    }
                }

                debitStmt.setBigDecimal(1, amount);
                debitStmt.setInt(2, fromAccountId);
                debitStmt.executeUpdate();
                transactionDAO.logTransaction(conn, fromAccountId, "DEBIT", amount,
                        "Fund Transfer to Account #" + toAccountId);

                afterDebitSavepoint = conn.setSavepoint("AfterSenderDebit");

                creditStmt.setBigDecimal(1, amount);
                creditStmt.setInt(2, toAccountId);
                creditStmt.executeUpdate();
                transactionDAO.logTransaction(conn, toAccountId, "CREDIT", amount,
                        "Fund Transfer from Account #" + fromAccountId);

                conn.commit();

            } catch (SQLException | InsufficientBalanceException e) {
                if (afterDebitSavepoint != null) {
                    conn.rollback(afterDebitSavepoint);
                }
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void displayAllAccountsWithMetadata() throws SQLException {
        String sql = "SELECT account_id, account_holder, email, balance, account_type, created_date FROM accounts";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            ResultSetMetaData metaData = rs.getMetaData();
            int colCount = metaData.getColumnCount();

            List<String[]> rows = new ArrayList<>();
            int[] widths = new int[colCount];
            String[] headers = new String[colCount];

            for (int i = 0; i < colCount; i++) {
                headers[i] = metaData.getColumnLabel(i + 1).toUpperCase() +
                             " (" + metaData.getColumnTypeName(i + 1) + ")";
                widths[i] = headers[i].length();
            }

            while (rs.next()) {
                String[] row = new String[colCount];
                for (int i = 0; i < colCount; i++) {
                    String val = rs.getString(i + 1);
                    row[i] = (val == null) ? "NULL" : val;
                    if (row[i].length() > widths[i]) {
                        widths[i] = row[i].length();
                    }
                }
                rows.add(row);
            }

            if (rows.isEmpty()) {
                System.out.println("\n[Info] No bank accounts found.\n");
                return;
            }

            StringBuilder border = new StringBuilder("+");
            for (int w : widths) {
                border.append("-".repeat(w + 2)).append("+");
            }

            System.out.println("\n" + border);
            System.out.print("|");
            for (int i = 0; i < colCount; i++) {
                System.out.printf(" %-" + widths[i] + "s |", headers[i]);
            }
            System.out.println("\n" + border);

            for (String[] row : rows) {
                System.out.print("|");
                for (int i = 0; i < colCount; i++) {
                    System.out.printf(" %-" + widths[i] + "s |", row[i]);
                }
                System.out.println();
            }
            System.out.println(border);
            System.out.println("Total Accounts: " + rows.size() + "\n");
        }
    }

    public int[] createAccountsBatch(List<Account> accounts) throws SQLException {
        String sql = "INSERT INTO accounts (account_holder, email, balance, account_type, created_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                for (Account acc : accounts) {
                    pstmt.setString(1, acc.getAccountHolder());
                    pstmt.setString(2, acc.getEmail());
                    pstmt.setBigDecimal(3, acc.getBalance());
                    pstmt.setString(4, acc.getAccountType());
                    pstmt.setDate(5, acc.getCreatedDate() != null ? acc.getCreatedDate() : Date.valueOf(LocalDate.now()));
                    pstmt.addBatch();
                }
                int[] results = pstmt.executeBatch();
                conn.commit();
                return results;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean updateBalanceViaUpdatableResultSet(int accountId, BigDecimal newBalance) throws SQLException {
        String sql = "SELECT account_id, balance FROM accounts";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement(
                     ResultSet.TYPE_SCROLL_INSENSITIVE,
                     ResultSet.CONCUR_UPDATABLE);
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                if (rs.getInt("account_id") == accountId) {
                    BigDecimal oldBalance = rs.getBigDecimal("balance");
                    rs.updateBigDecimal("balance", newBalance);
                    rs.updateRow();

                    BigDecimal diff = newBalance.subtract(oldBalance);
                    if (diff.compareTo(BigDecimal.ZERO) >= 0) {
                        transactionDAO.logTransaction(conn, accountId, "CREDIT", diff,
                                "Balance Adjusted via Updatable ResultSet");
                    } else {
                        transactionDAO.logTransaction(conn, accountId, "DEBIT", diff.abs(),
                                "Balance Adjusted via Updatable ResultSet");
                    }
                    return true;
                }
            }
        }
        return false;
    }
}
