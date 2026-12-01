import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet(urlPatterns = {"/welcome", "/login-error"})
public class WelcomeServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();

        String error = (String) req.getAttribute("error");
        if (error != null) {
            out.println("<p style='color:red;'>" + error + "</p>");
            out.println("<a href='/login.html'>Try Again</a>");
        } else {
            String name = (String) req.getAttribute("name");
            out.println("<h1>Welcome, " + name + "!</h1>");
        }
    }
}