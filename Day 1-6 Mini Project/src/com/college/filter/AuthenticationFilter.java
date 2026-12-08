package com.college.filter;

import com.college.model.Student;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class AuthenticationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        String ctx = req.getContextPath();
        HttpSession session = req.getSession(false);

        Student loggedUser = (session != null) ? (Student) session.getAttribute("loggedUser") : null;

        if (loggedUser == null) {
            res.sendRedirect(ctx + "/login.jsp?error=Please+log+in+to+continue");
            return;
        }

        if (uri.startsWith(ctx + "/admin") && !"ADMIN".equalsIgnoreCase(loggedUser.getRole())) {
            res.sendRedirect(ctx + "/courses?error=Access+denied:+Admin+privileges+required");
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}
