package com.bookstore.servlet;

import com.bookstore.util.StoreHelper;

import javax.servlet.DispatcherType;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

/**
 * Handles user login (GET displays form with remembered username cookie;
 * POST authenticates hard-coded users, creates session, sets/clears cookie,
 * or forwards back with an error attribute on failure).
 */
public class LoginServlet extends HttpServlet {

    private static final int REMEMBER_MAX_AGE_SECONDS = 7 * 24 * 60 * 60;

    private static final Map<String, String> USERS = Map.of(
            "admin", "admin123",
            "student", "book123",
            "alice", "alice123"
    );

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (request.getDispatcherType() != DispatcherType.FORWARD
                && session != null
                && session.getAttribute(StoreHelper.SESSION_USER) != null) {
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/home"));
            return;
        }
        renderLoginForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // When doPost forwards back to /login on error, render the form directly
        if (request.getDispatcherType() == DispatcherType.FORWARD) {
            renderLoginForm(request, response);
            return;
        }

        String rawUser = request.getParameter("username");
        String password = request.getParameter("password");
        String remember = request.getParameter("remember");

        String username = rawUser != null ? rawUser.trim() : "";
        String expectedPassword = USERS.get(username);

        if (expectedPassword == null || password == null || !expectedPassword.equals(password)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            request.setAttribute("error", "Invalid username or password. Please try again.");
            request.setAttribute("attemptedUser", username);
            request.getRequestDispatcher("/login").forward(request, response);
            return;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute(StoreHelper.SESSION_USER, username);
        StoreHelper.getOrCreateCart(session);

        updateRememberCookie(request, response, username, remember != null);

        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/home"));
    }

    private void updateRememberCookie(HttpServletRequest request, HttpServletResponse response,
                                      String username, boolean rememberChecked) {
        String cookiePath = request.getContextPath().isEmpty() ? "/" : request.getContextPath();
        Cookie cookie = new Cookie(StoreHelper.COOKIE_REMEMBER_USER, rememberChecked ? username : "");
        cookie.setPath(cookiePath);
        cookie.setHttpOnly(true);
        cookie.setMaxAge(rememberChecked ? REMEMBER_MAX_AGE_SECONDS : 0);
        response.addCookie(cookie);
    }

    private void renderLoginForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setAttribute("pageTitle", "Login");
        request.getRequestDispatcher("/header").include(request, response);

        String rememberedUser = findCookieValue(request, StoreHelper.COOKIE_REMEMBER_USER);
        Object attemptedAttr = request.getAttribute("attemptedUser");
        String prefillUser = attemptedAttr != null ? attemptedAttr.toString() : rememberedUser;
        boolean rememberChecked = !rememberedUser.isEmpty();

        Object errorAttr = request.getAttribute("error");
        String contextPath = request.getContextPath();

        PrintWriter out = response.getWriter();
        out.println("<section class=\"card auth-card\">");
        out.println("  <h1>Sign In</h1>");
        out.println("  <p class=\"subtitle\">Log in to browse the catalogue, manage your cart, and place orders.</p>");

        if (errorAttr != null) {
            out.println("  <div class=\"alert alert-error\">"
                    + StoreHelper.escapeHtml(errorAttr.toString()) + "</div>");
        }

        out.println("  <form method=\"post\" action=\"" + response.encodeURL(contextPath + "/login") + "\">");
        out.println("    <div class=\"form-group\">");
        out.println("      <label for=\"username\">Username</label>");
        out.println("      <input id=\"username\" name=\"username\" type=\"text\" required value=\""
                + StoreHelper.escapeHtml(prefillUser) + "\" placeholder=\"Enter username\">");
        out.println("    </div>");
        out.println("    <div class=\"form-group\">");
        out.println("      <label for=\"password\">Password</label>");
        out.println("      <input id=\"password\" name=\"password\" type=\"password\" required placeholder=\"Enter password\">");
        out.println("    </div>");
        out.println("    <div class=\"form-check\">");
        out.println("      <input id=\"remember\" name=\"remember\" type=\"checkbox\" value=\"on\""
                + (rememberChecked ? " checked" : "") + ">");
        out.println("      <label for=\"remember\">Remember my username</label>");
        out.println("    </div>");
        out.println("    <button class=\"btn btn-primary btn-full\" type=\"submit\">Login</button>");
        out.println("  </form>");

        out.println("  <div class=\"demo-box\">");
        out.println("    <strong>Demo Accounts:</strong>");
        out.println("    <ul>");
        out.println("      <li><code>admin</code> / <code>admin123</code></li>");
        out.println("      <li><code>student</code> / <code>book123</code></li>");
        out.println("      <li><code>alice</code> / <code>alice123</code></li>");
        out.println("    </ul>");
        out.println("  </div>");
        out.println("</section>");

        request.getRequestDispatcher("/footer").include(request, response);
    }

    private String findCookieValue(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return "";
        }
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName()) && cookie.getValue() != null) {
                return cookie.getValue();
            }
        }
        return "";
    }
}
