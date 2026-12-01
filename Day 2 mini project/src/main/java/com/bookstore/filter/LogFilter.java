package com.bookstore.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;

/**
 * Logs each incoming HTTP request, User-Agent header, response status, and execution time.
 */
public class LogFilter implements Filter {

    private ServletContext context;

    @Override
    public void init(FilterConfig filterConfig) {
        this.context = filterConfig.getServletContext();
        this.context.log("[LogFilter] Initialized.");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        long startTime = System.currentTimeMillis();
        HttpServletRequest httpReq = (HttpServletRequest) request;
        HttpServletResponse httpResp = (HttpServletResponse) response;

        String method = httpReq.getMethod();
        String uri = httpReq.getRequestURI();
        String query = httpReq.getQueryString();
        String userAgent = httpReq.getHeader("User-Agent");

        try {
            chain.doFilter(request, response);
        } finally {
            long durationMs = System.currentTimeMillis() - startTime;
            String fullUrl = query != null ? uri + "?" + query : uri;
            String logLine = String.format(
                    "[LogFilter] %s | %s %s | status=%d | %d ms | User-Agent=%s",
                    Instant.now(),
                    method,
                    fullUrl,
                    httpResp.getStatus(),
                    durationMs,
                    userAgent != null ? userAgent : "unknown"
            );
            context.log(logLine);
            System.out.println(logLine);
        }
    }

    @Override
    public void destroy() {
        if (context != null) {
            context.log("[LogFilter] Destroyed.");
        }
    }
}
