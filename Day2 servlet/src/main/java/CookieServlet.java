import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet("/cookie")
public class CookieServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        String action = req.getParameter("action");

        if ("create".equals(action)) {
            // 1. Create and send
            Cookie c = new Cookie("username", "asha");
            c.setMaxAge(7 * 24 * 60 * 60); // 7 days in seconds
            c.setPath("/");
            c.setHttpOnly(true); // not readable by JavaScript
            resp.addCookie(c);
            out.println("<p>Cookie <b>username=asha</b> created!</p>");
        } else if ("delete".equals(action)) {
            // 3. Delete: send the same name & path with maxAge 0
            Cookie del = new Cookie("username", "");
            del.setMaxAge(0);
            del.setPath("/");
            resp.addCookie(del);
            out.println("<p>Cookie <b>username</b> deleted!</p>");
        } else {
            // 2. Read
            Cookie[] cookies = req.getCookies(); // null if the request has no cookies
            String foundUser = null;
            if (cookies != null) {
                for (Cookie k : cookies) {
                    if (k.getName().equals("username")) {
                        foundUser = k.getValue();
                        System.out.println("Welcome back " + foundUser);
                    }
                }
            }
            if (foundUser != null) {
                out.println("<h2>Welcome back, " + foundUser + "!</h2>");
            } else {
                out.println("<p>No 'username' cookie found.</p>");
            }
        }

        out.println("<hr>");
        out.println("<a href='/cookie?action=create'>Create Cookie</a> | ");
        out.println("<a href='/cookie'>Read Cookie</a> | ");
        out.println("<a href='/cookie?action=delete'>Delete Cookie</a>");
    }
}