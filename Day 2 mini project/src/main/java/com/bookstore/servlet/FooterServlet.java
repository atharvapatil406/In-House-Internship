package com.bookstore.servlet;

import com.bookstore.util.StoreHelper;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.Year;

/**
 * Common footer servlet included at the end of every page via RequestDispatcher.include().
 */
public class FooterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        renderFooter(response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        renderFooter(response);
    }

    private void renderFooter(HttpServletResponse response) throws IOException {
        String storeName = getServletContext().getInitParameter("storeName");
        if (storeName == null || storeName.isBlank()) {
            storeName = "BookStore";
        }
        PrintWriter out = response.getWriter();
        out.println("</main>");
        out.println("<footer class=\"site-footer\">");
        out.println("  <p>&copy; " + Year.now().getValue() + " " + StoreHelper.escapeHtml(storeName)
                + " &middot; Built with Java Servlets, Filters, Listeners &amp; Session Management</p>");
        out.println("</footer>");
        out.println("</body>");
        out.println("</html>");
    }
}
