package com.bookstore.filter;

import com.bookstore.util.StoreHelper;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Protects all application pages (including /home, /catalog, /cart, /checkout)
 * from anonymous users by redirecting unauthenticated requests to /login.
 */
public class AuthFilter implements Filter {

    private ServletContext context;

    @Override
    public void init(FilterConfig filterConfig) {
        this.context = filterConfig.getServletContext();
        this.context.log("[AuthFilter] Initialized.");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpReq = (HttpServletRequest) request;
        HttpServletResponse httpResp = (HttpServletResponse) response;

        String contextPath = httpReq.getContextPath();
        String path = httpReq.getRequestURI().substring(contextPath.length());
        int semicolonIdx = path.indexOf(';');
        if (semicolonIdx >= 0) {
            path = path.substring(0, semicolonIdx);
        }

        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = httpReq.getSession(false);
        boolean authenticated = session != null && session.getAttribute(StoreHelper.SESSION_USER) != null;

        if (!authenticated) {
            context.log("[AuthFilter] Blocked anonymous request to " + path + "; redirecting to /login.");
            httpResp.sendRedirect(httpResp.encodeRedirectURL(contextPath + "/login"));
            return;
        }

        // Prevent caching of protected pages after logout
        httpResp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        httpResp.setHeader("Pragma", "no-cache");
        httpResp.setDateHeader("Expires", 0);

        chain.doFilter(request, response);
    }

    private boolean isPublicPath(String path) {
        return "/login".equals(path)
                || "/login.html".equals(path)
                || "/error".equals(path)
                || path.startsWith("/css/");
    }

    @Override
    public void destroy() {
        if (context != null) {
            context.log("[AuthFilter] Destroyed.");
        }
    }
}
