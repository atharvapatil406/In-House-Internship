package com.college.dao;

import com.college.model.Course;
import com.college.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {

    public List<Course> getAllCourses() throws SQLException {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT id, name, instructor, duration, total_seats, available_seats FROM courses";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Course c = new Course();
                c.setId(rs.getInt("id"));
                c.setName(rs.getString("name"));
                c.setInstructor(rs.getString("instructor"));
                c.setDuration(rs.getString("duration"));
                c.setTotalSeats(rs.getInt("total_seats"));
                c.setAvailableSeats(rs.getInt("available_seats"));
                courses.add(c);
            }
        }
        return courses;
    }

    public Course getCourseById(int id) throws SQLException {
        String sql = "SELECT id, name, instructor, duration, total_seats, available_seats FROM courses WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Course c = new Course();
                    c.setId(rs.getInt("id"));
                    c.setName(rs.getString("name"));
                    c.setInstructor(rs.getString("instructor"));
                    c.setDuration(rs.getString("duration"));
                    c.setTotalSeats(rs.getInt("total_seats"));
                    c.setAvailableSeats(rs.getInt("available_seats"));
                    return c;
                }
            }
        }
        return null;
    }

    public boolean addCourse(Course course) throws SQLException {
        String sql = "INSERT INTO courses (name, instructor, duration, total_seats, available_seats) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, course.getName());
            ps.setString(2, course.getInstructor());
            ps.setString(3, course.getDuration());
            ps.setInt(4, course.getTotalSeats());
            ps.setInt(5, course.getAvailableSeats());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateCourse(Course course) throws SQLException {
        String sql = "UPDATE courses SET name = ?, instructor = ?, duration = ?, total_seats = ?, available_seats = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, course.getName());
            ps.setString(2, course.getInstructor());
            ps.setString(3, course.getDuration());
            ps.setInt(4, course.getTotalSeats());
            ps.setInt(5, course.getAvailableSeats());
            ps.setInt(6, course.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteCourse(int id) throws SQLException {
        String sql = "DELETE FROM courses WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
