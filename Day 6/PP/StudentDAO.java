import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    private final Connection conn;

    public StudentDAO(Connection conn) {
        this.conn = conn;
    }

    public void addStudent(Student s) throws SQLException {
        String sql = "INSERT INTO students (name, email, age, course, marks) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, s.getName());
            pstmt.setString(2, s.getEmail());
            pstmt.setInt(3, s.getAge());
            pstmt.setString(4, s.getCourse());
            pstmt.setDouble(5, s.getMarks());
            pstmt.executeUpdate();
        }
    }

    // Batch Processing using PreparedStatement.addBatch() and executeBatch()
    public int[] addStudentsBatch(List<Student> students) throws SQLException {
        String sql = "INSERT INTO students (name, email, age, course, marks) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (Student s : students) {
                pstmt.setString(1, s.getName());
                pstmt.setString(2, s.getEmail());
                pstmt.setInt(3, s.getAge());
                pstmt.setString(4, s.getCourse());
                pstmt.setDouble(5, s.getMarks());
                pstmt.addBatch();
            }
            return pstmt.executeBatch();
        }
    }

    public List<Student> getAllStudents() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Student s = new Student();
                s.setId(rs.getInt("id"));
                s.setName(rs.getString("name"));
                s.setEmail(rs.getString("email"));
                s.setAge(rs.getInt("age"));
                s.setCourse(rs.getString("course"));
                s.setMarks(rs.getDouble("marks"));
                list.add(s);
            }
        }
        return list;
    }

    public Student findById(int id) throws SQLException {
        String sql = "SELECT * FROM students WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Student s = new Student();
                    s.setId(rs.getInt("id"));
                    s.setName(rs.getString("name"));
                    s.setEmail(rs.getString("email"));
                    s.setAge(rs.getInt("age"));
                    s.setCourse(rs.getString("course"));
                    s.setMarks(rs.getDouble("marks"));
                    return s;
                }
            }
        }
        return null;
    }

    public boolean updateStudentMarks(int id, double newMarks) throws SQLException {
        String sql = "UPDATE students SET marks = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, newMarks);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteStudent(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }
}
