package com.college.servlet;

import com.college.dao.CourseDAO;
import com.college.dao.RegistrationDAO;
import com.college.model.Course;
import com.college.model.Student;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class CourseServlet extends HttpServlet {
    private final CourseDAO courseDAO = new CourseDAO();
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("checkSeats".equalsIgnoreCase(action)) {
            handleAjaxSeatCheck(req, res);
            return;
        }

        Student student = (Student) req.getSession().getAttribute("loggedUser");
        String onlyAvailable = req.getParameter("onlyAvailable");
        String durationFilter = req.getParameter("duration");
        String sortBy = req.getParameter("sortBy");

        try {
            List<Course> allCourses = courseDAO.getAllCourses();
            Set<Integer> registeredIds = registrationDAO.getRegisteredCourseIds(student.getId());

            List<String> durations = allCourses.stream()
                    .map(Course::getDuration)
                    .distinct()
                    .sorted()
                    .collect(Collectors.toList());

            List<Course> filteredCourses = allCourses.stream()
                    .filter(c -> !"true".equalsIgnoreCase(onlyAvailable) || c.getAvailableSeats() > 0)
                    .filter(c -> durationFilter == null || durationFilter.isEmpty() || "ALL".equalsIgnoreCase(durationFilter)
                            || c.getDuration().equalsIgnoreCase(durationFilter))
                    .collect(Collectors.toList());

            if ("seats".equalsIgnoreCase(sortBy)) {
                filteredCourses.sort(Comparator.comparingInt(Course::getAvailableSeats).reversed());
            } else if ("duration".equalsIgnoreCase(sortBy)) {
                filteredCourses.sort(Comparator.comparing(Course::getDuration));
            } else {
                filteredCourses.sort(Comparator.comparing(Course::getName, String.CASE_INSENSITIVE_ORDER));
            }

            req.setAttribute("courses", filteredCourses);
            req.setAttribute("durations", durations);
            req.setAttribute("registeredIds", registeredIds);
            req.getRequestDispatcher("/courses.jsp").forward(req, res);

        } catch (SQLException e) {
            req.setAttribute("error", "Unable to load courses: " + e.getMessage());
            req.getRequestDispatcher("/courses.jsp").forward(req, res);
        }
    }

    private void handleAjaxSeatCheck(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        try (PrintWriter out = res.getWriter()) {
            int courseId = Integer.parseInt(req.getParameter("courseId"));
            Course c = courseDAO.getCourseById(courseId);
            if (c != null) {
                out.print("{\"availableSeats\":" + c.getAvailableSeats() + ",\"totalSeats\":" + c.getTotalSeats() + "}");
            } else {
                out.print("{\"error\":\"Course not found\"}");
            }
        } catch (Exception e) {
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
}
