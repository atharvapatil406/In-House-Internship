import java.sql.*;

public class InsertStudent {
    public static void main(String[] args) {
        try {
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/studentdb",
                "root", "NewPass@123"); 

            String sql = "INSERT INTO students VALUES(?,?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, 4);
            ps.setString(2, "Sneha");
            ps.setInt(3, 20);
            ps.setString(4, "sneha@gmail.com");

            ps.executeUpdate();
            System.out.println("Record Inserted Successfully!");
            con.close();
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
