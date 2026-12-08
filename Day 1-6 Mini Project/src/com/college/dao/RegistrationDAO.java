package com.college.dao;

import com.college.model.RegistrationDetail;
import com.college.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RegistrationDAO {

    public String registerCourseTransactional(int studentId, int courseId) throws SQLException {
        String dupCheckSql = "SELECT id FROM registrations WHERE student_id = ? AND course_id = ?";
        String lockCourseSql = "SELECT available_seats FROM courses WHERE id = ? FOR UPDATE";
        String updateSeatsSql = "UPDATE courses SET available_seats = available_seats - 1 WHERE id = ?";
        String insertRegSql = "INSERT INTO registrations (student_id, course_id) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement dupStmt = conn.prepareStatement(dupCheckSql);
                 PreparedStatement lockStmt = conn.prepareStatement(lockCourseSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateSeatsSql);
                 PreparedStatement insertStmt = conn.prepareStatement(insertRegSql)) {

                dupStmt.setInt(1, studentId);
                dupStmt.setInt(2, courseId);
                try (ResultSet rs = dupStmt.executeQuery()) {
                    if (rs.next()) {
                        conn.rollback();
                        return "DUPLICATE";
                    }
                }

                lockStmt.setInt(1, courseId);
                int availableSeats;
                try (ResultSet rs = lockStmt.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return "NOT_FOUND";
                    }
                    availableSeats = rs.getInt("available_seats");
                }

                if (availableSeats <= 0) {
                    conn.rollback();
                    return "FULL";
                }

                updateStmt.setInt(1, courseId);
                updateStmt.executeUpdate();

                insertStmt.setInt(1, studentId);
                insertStmt.setInt(2, courseId);
                insertStmt.executeUpdate();

                conn.commit();
                return "SUCCESS";

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public Set<Integer> getRegisteredCourseIds(int studentId) throws SQLException {
        Set<Integer> ids = new HashSet<>();
        String sql = "SELECT course_id FROM registrations WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("course_id"));
                }
            }
        }
        return ids;
    }

    public List<RegistrationDetail> getRegistrationsByStudent(int studentId) throws SQLException {
        List<RegistrationDetail> list = new ArrayList<>();
        String sql = "SELECT r.id AS reg_id, r.registration_date, c.id AS course_id, c.name AS course_name, c.instructor, c.duration " +
                     "FROM registrations r " +
                     "JOIN courses c ON r.course_id = c.id " +
                     "WHERE r.student_id = ? ORDER BY r.registration_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RegistrationDetail rd = new RegistrationDetail();
                    rd.setRegistrationId(rs.getInt("reg_id"));
                    rd.setCourseId(rs.getInt("course_id"));
                    rd.setCourseName(rs.getString("course_name"));
                    rd.setInstructor(rs.getString("instructor"));
                    rd.setDuration(rs.getString("duration"));
                    rd.setRegistrationDate(rs.getTimestamp("registration_date"));
                    list.add(rd);
                }
            }
        }
        return list;
    }

    public List<RegistrationDetail> getAllRegistrations() throws SQLException {
        List<RegistrationDetail> list = new ArrayList<>();
        String sql = "SELECT r.id AS reg_id, r.registration_date, " +
                     "s.id AS student_id, s.name AS student_name, s.email AS student_email, " +
                     "c.id AS course_id, c.name AS course_name, c.instructor, c.duration " +
                     "FROM registrations r " +
                     "JOIN students s ON r.student_id = s.id " +
                     "JOIN courses c ON r.course_id = c.id " +
                     "ORDER BY r.registration_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                RegistrationDetail rd = new RegistrationDetail();
                rd.setRegistrationId(rs.getInt("reg_id"));
                rd.setStudentId(rs.getInt("student_id"));
                rd.setStudentName(rs.getString("student_name"));
                rd.setStudentEmail(rs.getString("student_email"));
                rd.setCourseId(rs.getInt("course_id"));
                rd.setCourseName(rs.getString("course_name"));
                rd.setInstructor(rs.getString("instructor"));
                rd.setDuration(rs.getString("duration"));
                rd.setRegistrationDate(rs.getTimestamp("registration_date"));
                list.add(rd);
            }
        }
        return list;
    }
}
