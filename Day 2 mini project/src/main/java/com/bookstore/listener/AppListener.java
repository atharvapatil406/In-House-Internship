package com.bookstore.listener;

import com.bookstore.model.Book;
import com.bookstore.util.StoreHelper;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Application lifecycle listener that loads the shared book catalogue at startup
 * and maintains active user session and visit counters in ServletContext.
 */
public class AppListener implements ServletContextListener, HttpSessionListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();

        List<Book> books = StoreHelper.createInitialBooks();
        context.setAttribute(StoreHelper.ATTR_CATALOG, books);
        context.setAttribute(StoreHelper.ATTR_ACTIVE_USERS, new AtomicInteger(0));
        context.setAttribute(StoreHelper.ATTR_VISIT_COUNT, new AtomicInteger(0));

        String storeName = context.getInitParameter("storeName");
        context.log("[AppListener] Initialized '" + storeName + "' with " + books.size() + " books.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();
        context.log("[AppListener] Shutting down BookStore application.");
    }

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        ServletContext context = se.getSession().getServletContext();
        AtomicInteger activeUsers = (AtomicInteger) context.getAttribute(StoreHelper.ATTR_ACTIVE_USERS);
        if (activeUsers != null) {
            int count = activeUsers.incrementAndGet();
            context.log("[AppListener] Session created (" + se.getSession().getId() + "). Active users: " + count);
        }
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        ServletContext context = se.getSession().getServletContext();
        AtomicInteger activeUsers = (AtomicInteger) context.getAttribute(StoreHelper.ATTR_ACTIVE_USERS);
        if (activeUsers != null) {
            int count = activeUsers.updateAndGet(v -> Math.max(0, v - 1));
            context.log("[AppListener] Session destroyed (" + se.getSession().getId() + "). Active users: " + count);
        }
    }
}
