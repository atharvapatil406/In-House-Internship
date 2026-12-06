import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;

public class DataTypesDemo {
    public static void main(String[] args) {
        String insertSql = "INSERT INTO products (name, price, in_stock, created_date, updated_at) VALUES (?, ?, ?, ?, ?)";
        String selectSql = "SELECT id, name, price, in_stock, created_date, updated_at FROM products";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertSql)) {

            // Demonstrating BigDecimal, Boolean, Date, and Timestamp setters
            pstmt.setString(1, "Laptop");
            pstmt.setBigDecimal(2, new BigDecimal("45999.50"));
            pstmt.setBoolean(3, true);
            pstmt.setDate(4, java.sql.Date.valueOf("2026-11-25"));
            pstmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));

            int rows = pstmt.executeUpdate();
            System.out.println("Inserted " + rows + " product(s) using typed PreparedStatement setters.");

            
            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql);
                 ResultSet rs = selectStmt.executeQuery()) {

                System.out.println("\n--- Products Table ---");
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    BigDecimal price = rs.getBigDecimal("price");
                    boolean inStock = rs.getBoolean("in_stock");
                    Date createdDate = rs.getDate("created_date");
                    Timestamp updatedAt = rs.getTimestamp("updated_at");

                    System.out.printf("ID: %d | Name: %s | Price: %s | In Stock: %b | Date: %s | Timestamp: %s%n",
                            id, name, price, inStock, createdDate, updatedAt);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
}
