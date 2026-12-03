package com.tcet;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Controller Servlet for Exercise 9: Student Registration (mapped to /register in web.xml).
 */
public class RegistrationServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/ex9_register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String name = trimParam(request.getParameter("name"));
        String roll = trimParam(request.getParameter("roll"));
        String email = trimParam(request.getParameter("email"));
        String department = trimParam(request.getParameter("department"));
        String semester = trimParam(request.getParameter("semester"));

        if (name.isEmpty() || roll.isEmpty() || department.isEmpty()) {
            request.setAttribute("error", "Name, Roll Number, and Department are required.");
            request.getRequestDispatcher("/ex9_register.jsp").forward(request, response);
            return;
        }

        String registeredAt = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm:ss a"));

        request.setAttribute("name", name);
        request.setAttribute("roll", roll);
        request.setAttribute("email", email.isEmpty() ? "Not provided" : email);
        request.setAttribute("department", department);
        request.setAttribute("semester", semester.isEmpty() ? "Not specified" : semester);
        request.setAttribute("registeredAt", registeredAt);

        request.getRequestDispatcher("/ex9_result.jsp").forward(request, response);
    }

    private String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
