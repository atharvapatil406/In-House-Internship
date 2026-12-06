import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

public class BatchAndDAODemo {
    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection()) {
            StudentDAO dao = new StudentDAO(conn);
            long tag = System.currentTimeMillis() % 10000;

            
            List<Student> batchList = Arrays.asList(
                new Student("Alice", "alice_" + tag + "@mail.com", 20, "Java", 91.0),
                new Student("Bob", "bob_" + tag + "@mail.com", 22, "Python", 85.5),
                new Student("Charlie", "charlie_" + tag + "@mail.com", 21, "DBMS", 88.0)
            );
            int[] results = dao.addStudentsBatch(batchList);
            System.out.println("Batch Insert complete: Inserted " + results.length + " records.");

            
            dao.addStudent(new Student("David", "david_" + tag + "@mail.com", 23, "Java", 92.5));
            System.out.println("Single DAO Insert complete: Added David.");

            
            System.out.println("\n--- All Students via StudentDAO ---");
            List<Student> students = dao.getAllStudents();
            for (Student s : students) {
                System.out.println(s);
            }

        } catch (SQLException e) {
            System.out.println("DAO / Batch Error: " + e.getMessage());
        }
    }
}
