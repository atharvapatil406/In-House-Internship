package com.college.servlet;

import com.college.dao.StudentDAO;
import com.college.model.Student;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;

public class RegisterServlet extends HttpServlet {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern MOBILE_PATTERN = Pattern.compile("^[0-9]{10}$");
    private final StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String mobile = req.getParameter("mobile");

        if (name == null || name.trim().isEmpty() ||
            email == null || !EMAIL_PATTERN.matcher(email.trim()).matches() ||
            password == null || password.length() < 6 ||
            mobile == null || !MOBILE_PATTERN.matcher(mobile.trim()).matches()) {
            req.setAttribute("error", "Invalid registration details. Ensure valid email, 6+ char password, and 10-digit mobile.");
            req.getRequestDispatcher("/register.jsp").forward(req, res);
            return;
        }

        try {
            if (studentDAO.emailExists(email.trim())) {
                req.setAttribute("error", "An account with this email already exists.");
                req.getRequestDispatcher("/register.jsp").forward(req, res);
                return;
            }

            Student student = new Student(name.trim(), email.trim(), password, mobile.trim(), "STUDENT");
            if (studentDAO.registerStudent(student)) {
                res.sendRedirect(req.getContextPath() + "/login.jsp?success=Registration+successful!+Please+log+in.");
            } else {
                req.setAttribute("error", "Registration failed. Please try again.");
                req.getRequestDispatcher("/register.jsp").forward(req, res);
            }
        } catch (SQLException e) {
            req.setAttribute("error", "Database Error: " + e.getMessage());
            req.getRequestDispatcher("/register.jsp").forward(req, res);
        }
    }
}
