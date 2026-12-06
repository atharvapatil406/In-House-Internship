import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public void logTransaction(Connection conn, int accountId, String txnType, BigDecimal amount, String description) throws SQLException {
        String sql = "INSERT INTO transactions (account_id, txn_type, amount, description) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, accountId);
            pstmt.setString(2, txnType);
            pstmt.setBigDecimal(3, amount);
            pstmt.setString(4, description);
            pstmt.executeUpdate();
        }
    }

    public void printMiniStatement(int accountId) throws SQLException {
        String sql = "SELECT txn_id, txn_type, amount, txn_date, description " +
                     "FROM transactions WHERE account_id = ? ORDER BY txn_date DESC, txn_id DESC LIMIT 5";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, accountId);
            try (ResultSet rs = pstmt.executeQuery()) {
                ResultSetMetaData metaData = rs.getMetaData();
                int colCount = metaData.getColumnCount();

                List<String[]> rows = new ArrayList<>();
                int[] widths = new int[colCount];
                String[] headers = new String[colCount];

                for (int i = 0; i < colCount; i++) {
                    headers[i] = metaData.getColumnLabel(i + 1).toUpperCase();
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
                    System.out.println("\n[Info] No transactions found for Account ID: " + accountId + "\n");
                    return;
                }

                printTable(headers, rows, widths);
            }
        }
    }

    private void printTable(String[] headers, List<String[]> rows, int[] widths) {
        StringBuilder border = new StringBuilder("+");
        for (int w : widths) {
            border.append("-".repeat(w + 2)).append("+");
        }
        System.out.println("\n" + border);
        System.out.print("|");
        for (int i = 0; i < headers.length; i++) {
            System.out.printf(" %-" + widths[i] + "s |", headers[i]);
        }
        System.out.println("\n" + border);
        for (String[] row : rows) {
            System.out.print("|");
            for (int i = 0; i < headers.length; i++) {
                System.out.printf(" %-" + widths[i] + "s |", row[i]);
            }
            System.out.println();
        }
        System.out.println(border + "\n");
    }
}
