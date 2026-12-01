package com.demo;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.annotation.WebInitParam;
import java.io.*;

@WebServlet(
    name = "hello",
    urlPatterns = {"/hello", "/hi"},
    initParams = @WebInitParam(name = "greeting", value = "Welcome"),
    loadOnStartup = 1
)
public class HelloServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String appName = getServletContext().getInitParameter("appName");
        String greeting = getServletConfig().getInitParameter("greeting");

        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        out.println("<h1>" + greeting + " to " + appName + "!</h1>");
        out.println("<p>Accessed via: " + req.getRequestURI() + "</p>");
    }
}