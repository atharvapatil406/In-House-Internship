import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.util.concurrent.atomic.AtomicInteger;

@WebServlet(urlPatterns = "/life", loadOnStartup = 1)
public class LifeCycleServlet extends HttpServlet {
    private AtomicInteger hits;

    @Override
    public void init() throws ServletException {
        hits = new AtomicInteger(0);
        System.out.println("init() called - only once");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/html");
        resp.getWriter().println("<p>Page hits so far: " + hits.incrementAndGet() + "</p>");
    }

    @Override
    public void destroy() {
        System.out.println("destroy() called - total hits: " + hits);
    }
}