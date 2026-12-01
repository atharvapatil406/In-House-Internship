package com.bookstore.servlet;

import com.bookstore.util.StoreHelper;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Common header servlet included by all pages via RequestDispatcher.include().
 * Displays the application name, logged-in user, and URL-rewritten navigation links.
 */
public class HeaderServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        renderHeader(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        renderHeader(request, response);
    }

    private void renderHeader(HttpServletRequest request, HttpServletResponse response) throws IOException {
        PrintWriter out = response.getWriter();
        String contextPath = request.getContextPath();

        String storeName = getServletContext().getInitParameter("storeName");
        if (storeName == null || storeName.isBlank()) {
            storeName = "BookStore";
        }

        Object titleAttr = request.getAttribute("pageTitle");
        String pageTitle = titleAttr != null ? titleAttr.toString() : storeName;

        HttpSession session = request.getSession(false);
        String loggedInUser = session != null
                ? (String) session.getAttribute(StoreHelper.SESSION_USER)
                : null;

        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"en\">");
        out.println("<head>");
        out.println("  <meta charset=\"UTF-8\">");
        out.println("  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        out.println("  <title>" + StoreHelper.escapeHtml(pageTitle) + " - " + StoreHelper.escapeHtml(storeName) + "</title>");
        out.println("  <link rel=\"stylesheet\" href=\"" + response.encodeURL(contextPath + "/css/style.css") + "\">");
        out.println("</head>");
        out.println("<body>");
        out.println("<header class=\"site-header\">");
        out.println("  <div class=\"header-inner\">");

        String brandTarget = loggedInUser != null ? "/home" : "/login";
        out.println("    <a class=\"brand\" href=\"" + response.encodeURL(contextPath + brandTarget) + "\">"
                + StoreHelper.escapeHtml(storeName) + "</a>");

        out.println("    <nav class=\"nav-links\">");
        if (loggedInUser != null) {
            int cartCount = StoreHelper.getTotalCartItems(session);
            out.println("      <a href=\"" + response.encodeURL(contextPath + "/home") + "\">Home</a>");
            out.println("      <a href=\"" + response.encodeURL(contextPath + "/catalog") + "\">Catalogue</a>");
            out.println("      <a href=\"" + response.encodeURL(contextPath + "/cart") + "\">Cart (" + cartCount + ")</a>");
            out.println("      <a href=\"" + response.encodeURL(contextPath + "/checkout") + "\">Checkout</a>");
            out.println("      <span class=\"user-badge\">User: <strong>"
                    + StoreHelper.escapeHtml(loggedInUser) + "</strong></span>");
            out.println("      <a class=\"btn-logout\" href=\""
                    + response.encodeURL(contextPath + "/logout") + "\">Logout</a>");
        } else {
            out.println("      <span class=\"user-badge\">Guest (Not logged in)</span>");
            out.println("      <a href=\"" + response.encodeURL(contextPath + "/login") + "\">Login</a>");
        }
        out.println("    </nav>");
        out.println("  </div>");
        out.println("</header>");
        out.println("<main class=\"container\">");
    }
}
