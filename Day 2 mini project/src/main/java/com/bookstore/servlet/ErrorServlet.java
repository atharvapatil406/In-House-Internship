package com.bookstore.servlet;

import com.bookstore.util.StoreHelper;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Container error page handler configured via <error-page> in web.xml.
 */
public class ErrorServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        renderError(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        renderError(request, response);
    }

    private void renderError(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer statusCode = (Integer) request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        String message = (String) request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        String requestUri = (String) request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);

        int code = statusCode != null ? statusCode : HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
        response.setStatus(code);
        response.setContentType("text/html;charset=UTF-8");

        request.setAttribute("pageTitle", "Error " + code);
        request.getRequestDispatcher("/header").include(request, response);

        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && session.getAttribute(StoreHelper.SESSION_USER) != null;
        String contextPath = request.getContextPath();

        PrintWriter out = response.getWriter();
        out.println("<section class=\"card\">");
        out.println("  <h1>Error " + code + "</h1>");
        out.println("  <div class=\"alert alert-error\">");
        if (message != null && !message.isBlank()) {
            out.println("    " + StoreHelper.escapeHtml(message));
        } else if (code == HttpServletResponse.SC_NOT_FOUND) {
            out.println("    The requested resource was not found.");
        } else {
            out.println("    An unexpected error occurred while processing your request.");
        }
        out.println("  </div>");

        if (requestUri != null) {
            out.println("  <p class=\"subtitle\">Requested URI: <code>"
                    + StoreHelper.escapeHtml(requestUri) + "</code></p>");
        }

        out.println("  <div class=\"actions-row\">");
        if (loggedIn) {
            out.println("    <a class=\"btn btn-primary\" href=\""
                    + response.encodeURL(contextPath + "/catalog") + "\">Back to Catalogue</a>");
            out.println("    <a class=\"btn btn-secondary\" href=\""
                    + response.encodeURL(contextPath + "/home") + "\">Back to Home</a>");
        } else {
            out.println("    <a class=\"btn btn-primary\" href=\""
                    + response.encodeURL(contextPath + "/login") + "\">Go to Login</a>");
        }
        out.println("  </div>");
        out.println("</section>");

        request.getRequestDispatcher("/footer").include(request, response);
    }
}
