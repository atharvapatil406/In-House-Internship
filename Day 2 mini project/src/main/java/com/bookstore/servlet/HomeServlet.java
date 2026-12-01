package com.bookstore.servlet;

import com.bookstore.util.StoreHelper;

import javax.servlet.DispatcherType;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Protected home page displaying the active user count, visit count,
 * and quick navigation links.
 */
public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ServletContext context = getServletContext();
        AtomicInteger visitCounter = (AtomicInteger) context.getAttribute(StoreHelper.ATTR_VISIT_COUNT);
        int visits = 0;
        if (visitCounter != null) {
            visits = request.getDispatcherType() == DispatcherType.REQUEST
                    ? visitCounter.incrementAndGet()
                    : visitCounter.get();
        }

        AtomicInteger activeUsersAttr = (AtomicInteger) context.getAttribute(StoreHelper.ATTR_ACTIVE_USERS);
        int activeUsers = activeUsersAttr != null ? activeUsersAttr.get() : 0;

        HttpSession session = request.getSession(false);
        String username = session != null ? (String) session.getAttribute(StoreHelper.SESSION_USER) : "Guest";
        int catalogSize = StoreHelper.getCatalog(context).size();
        int cartItems = StoreHelper.getTotalCartItems(session);

        response.setContentType("text/html;charset=UTF-8");
        request.setAttribute("pageTitle", "Home");
        request.getRequestDispatcher("/header").include(request, response);

        String contextPath = request.getContextPath();
        PrintWriter out = response.getWriter();

        out.println("<section class=\"hero card\">");
        out.println("  <h1>Welcome, " + StoreHelper.escapeHtml(username) + "</h1>");
        out.println("  <p class=\"subtitle\">Explore our curated technical book collection, manage your shopping cart, and place orders securely.</p>");
        out.println("  <div class=\"actions-row\">");
        out.println("    <a class=\"btn btn-primary\" href=\"" + response.encodeURL(contextPath + "/catalog") + "\">Browse Catalogue</a>");
        out.println("    <a class=\"btn btn-secondary\" href=\"" + response.encodeURL(contextPath + "/cart") + "\">View Cart (" + cartItems + ")</a>");
        out.println("  </div>");
        out.println("</section>");

        out.println("<section class=\"stats-grid\">");
        out.println("  <div class=\"stat-card\">");
        out.println("    <span class=\"stat-label\">Active Users</span>");
        out.println("    <span class=\"stat-value\">" + activeUsers + "</span>");
        out.println("  </div>");
        out.println("  <div class=\"stat-card\">");
        out.println("    <span class=\"stat-label\">Home Page Visits</span>");
        out.println("    <span class=\"stat-value\">" + visits + "</span>");
        out.println("  </div>");
        out.println("  <div class=\"stat-card\">");
        out.println("    <span class=\"stat-label\">Books Available</span>");
        out.println("    <span class=\"stat-value\">" + catalogSize + "</span>");
        out.println("  </div>");
        out.println("  <div class=\"stat-card\">");
        out.println("    <span class=\"stat-label\">Items in Your Cart</span>");
        out.println("    <span class=\"stat-value\">" + cartItems + "</span>");
        out.println("  </div>");
        out.println("</section>");

        request.getRequestDispatcher("/footer").include(request, response);
    }
}
