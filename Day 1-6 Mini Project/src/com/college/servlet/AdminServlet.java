package com.college.servlet;

import com.college.dao.CourseDAO;
import com.college.dao.RegistrationDAO;
import com.college.model.Course;
import com.college.model.RegistrationDetail;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AdminServlet extends HttpServlet {
    private final CourseDAO courseDAO = new CourseDAO();
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            List<Course> courses = courseDAO.getAllCourses();
            List<RegistrationDetail> allRegistrations = registrationDAO.getAllRegistrations();

            Map<String, Long> courseReport = allRegistrations.stream()
                    .collect(Collectors.groupingBy(
                            RegistrationDetail::getCourseName,
                            LinkedHashMap::new,
                            Collectors.counting()
                    ));

            for (Course c : courses) {
                courseReport.putIfAbsent(c.getName(), 0L);
            }

            req.setAttribute("courses", courses);
            req.setAttribute("allRegistrations", allRegistrations);
            req.setAttribute("courseReport", courseReport);
            req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, res);

        } catch (SQLException e) {
            req.setAttribute("error", "Admin Dashboard Error: " + e.getMessage());
            req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String action = req.getParameter("action");
        String ctx = req.getContextPath();

        try {
            if ("add".equalsIgnoreCase(action)) {
                String name = req.getParameter("name");
                String instructor = req.getParameter("instructor");
                String duration = req.getParameter("duration");
                int totalSeats = Integer.parseInt(req.getParameter("totalSeats"));

                if (name == null || name.trim().isEmpty() || totalSeats <= 0) {
                    res.sendRedirect(ctx + "/admin/dashboard?error=Invalid+course+input");
                    return;
                }

                Course c = new Course(name.trim(), instructor.trim(), duration.trim(), totalSeats, totalSeats);
                courseDAO.addCourse(c);
                res.sendRedirect(ctx + "/admin/dashboard?success=Course+added+successfully!");

            } else if ("update".equalsIgnoreCase(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                String name = req.getParameter("name");
                String instructor = req.getParameter("instructor");
                String duration = req.getParameter("duration");
                int totalSeats = Integer.parseInt(req.getParameter("totalSeats"));
                int availableSeats = Integer.parseInt(req.getParameter("availableSeats"));

                if (availableSeats < 0 || availableSeats > totalSeats) {
                    res.sendRedirect(ctx + "/admin/dashboard?error=Available+seats+must+be+between+0+and+total+seats");
                    return;
                }

                Course c = new Course(name.trim(), instructor.trim(), duration.trim(), totalSeats, availableSeats);
                c.setId(id);
                courseDAO.updateCourse(c);
                res.sendRedirect(ctx + "/admin/dashboard?success=Course+updated+successfully!");

            } else if ("delete".equalsIgnoreCase(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                courseDAO.deleteCourse(id);
                res.sendRedirect(ctx + "/admin/dashboard?success=Course+deleted+successfully!");
            }
        } catch (Exception e) {
            res.sendRedirect(ctx + "/admin/dashboard?error=Operation+failed:+" + e.getMessage());
        }
    }
}
