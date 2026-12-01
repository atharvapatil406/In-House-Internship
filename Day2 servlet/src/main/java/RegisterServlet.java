import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.util.Arrays;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String name = req.getParameter("name");
        String gender = req.getParameter("gender");
        String[] skills = req.getParameterValues("skill"); // multiple checkboxes
        String city = req.getParameter("city");

        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        out.println("<h2>Registration Details</h2>");
        out.println("<p><b>Name:</b> " + name + "</p>");
        out.println("<p><b>Gender:</b> " + gender + "</p>");
        out.println("<p><b>Skills:</b> " + (skills != null ? Arrays.toString(skills) : "None") + "</p>");
        out.println("<p><b>City:</b> " + city + "</p>");
    }
}