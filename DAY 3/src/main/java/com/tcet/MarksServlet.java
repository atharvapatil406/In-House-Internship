package com.tcet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * MVC Controller Servlet for Exercise 10: Student Marks Management (mapped to /calculate in web.xml).
 */
public class MarksServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/ex10_marks.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        if ("clearHistory".equals(action)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.removeAttribute("marksHistory");
            }
            response.sendRedirect(request.getContextPath() + "/ex10_marks.jsp");
            return;
        }

        String name = request.getParameter("name") == null ? "" : request.getParameter("name").trim();
        String rollNo = request.getParameter("rollNo") == null ? "" : request.getParameter("rollNo").trim();

        if (name.isEmpty()) {
            request.setAttribute("error", "Student Name is required.");
            request.getRequestDispatcher("/ex10_marks.jsp").forward(request, response);
            return;
        }

        try {
            int m1 = Integer.parseInt(request.getParameter("m1"));
            int m2 = Integer.parseInt(request.getParameter("m2"));
            int m3 = Integer.parseInt(request.getParameter("m3"));

            if (!isValidMark(m1) || !isValidMark(m2) || !isValidMark(m3)) {
                request.setAttribute("error", "All subject marks must be between 0 and 100.");
                request.getRequestDispatcher("/ex10_marks.jsp").forward(request, response);
                return;
            }

            StudentMarks studentMarks = new StudentMarks(
                name,
                rollNo.isEmpty() ? "N/A" : rollNo,
                m1,
                m2,
                m3
            );

            request.setAttribute("studentMarks", studentMarks);
            request.setAttribute("name", studentMarks.getName());
            request.setAttribute("total", studentMarks.getTotal());
            request.setAttribute("percentage", studentMarks.getFormattedPercentage());
            request.setAttribute("result", studentMarks.getResult());

            HttpSession session = request.getSession(true);
            @SuppressWarnings("unchecked")
            List<StudentMarks> history = (List<StudentMarks>) session.getAttribute("marksHistory");
            if (history == null) {
                history = new ArrayList<>();
            }
            history.add(studentMarks);
            session.setAttribute("marksHistory", history);

            request.getRequestDispatcher("/ex10_resultMarks.jsp").forward(request, response);
        } catch (NumberFormatException ex) {
            request.setAttribute("error", "Please enter valid numeric marks for all three subjects.");
            request.getRequestDispatcher("/ex10_marks.jsp").forward(request, response);
        }
    }

    private boolean isValidMark(int mark) {
        return mark >= 0 && mark <= 100;
    }
}
