package com.college.servlet;

import com.college.dao.RegistrationDAO;
import com.college.model.RegistrationDetail;
import com.college.model.Student;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class RegisterCourseServlet extends HttpServlet {
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Student student = (Student) req.getSession().getAttribute("loggedUser");
        try {
            List<RegistrationDetail> myRegistrations = registrationDAO.getRegistrationsByStudent(student.getId());
            req.setAttribute("myRegistrations", myRegistrations);
            req.getRequestDispatcher("/mycourses.jsp").forward(req, res);
        } catch (SQLException e) {
            req.setAttribute("error", "Error loading registered courses: " + e.getMessage());
            req.getRequestDispatcher("/mycourses.jsp").forward(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Student student = (Student) req.getSession().getAttribute("loggedUser");
        String courseIdStr = req.getParameter("courseId");
        String ctx = req.getContextPath();

        if (courseIdStr == null || courseIdStr.isEmpty()) {
            res.sendRedirect(ctx + "/courses?error=Invalid+course+selected");
            return;
        }

        try {
            int courseId = Integer.parseInt(courseIdStr);
            String result = registrationDAO.registerCourseTransactional(student.getId(), courseId);

            switch (result) {
                case "SUCCESS":
                    res.sendRedirect(ctx + "/mycourses?success=Successfully+registered+for+the+course!");
                    break;
                case "DUPLICATE":
                    res.sendRedirect(ctx + "/courses?error=You+are+already+registered+for+this+course.");
                    break;
                case "FULL":
                    res.sendRedirect(ctx + "/courses?error=Registration+failed:+No+seats+available.");
                    break;
                default:
                    res.sendRedirect(ctx + "/courses?error=Selected+course+was+not+found.");
            }
        } catch (NumberFormatException e) {
            res.sendRedirect(ctx + "/courses?error=Invalid+course+ID+format");
        } catch (SQLException e) {
            res.sendRedirect(ctx + "/courses?error=Transaction+rolled+back:+Database+error");
        }
    }
}
