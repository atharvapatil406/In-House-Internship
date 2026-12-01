package com.bookstore.util;

import com.bookstore.model.Book;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Shared helper methods for catalogue lookup, cart management, and safe HTML rendering.
 */
public final class StoreHelper {

    public static final String ATTR_CATALOG = "catalog";
    public static final String ATTR_ACTIVE_USERS = "activeUsers";
    public static final String ATTR_VISIT_COUNT = "visitCount";
    public static final String ATTR_CURRENCY = "currency";
    public static final String SESSION_USER = "user";
    public static final String SESSION_CART = "cart";
    public static final String COOKIE_REMEMBER_USER = "rememberedUser";

    private StoreHelper() {
    }

    /**
     * Creates the initial starter book catalogue shared across the application.
     */
    public static List<Book> createInitialBooks() {
        List<Book> books = new ArrayList<>();
        books.add(new Book(1, "Head First Java", "Kathy Sierra", 650));
        books.add(new Book(2, "Effective Java", "Joshua Bloch", 720));
        books.add(new Book(3, "Clean Code", "Robert C. Martin", 580));
        books.add(new Book(4, "Head First Servlets and JSP", "Bryan Basham", 690));
        books.add(new Book(5, "Design Patterns", "Erich Gamma", 750));
        books.add(new Book(6, "Java Concurrency in Practice", "Brian Goetz", 810));
        return Collections.unmodifiableList(books);
    }

    @SuppressWarnings("unchecked")
    public static List<Book> getCatalog(ServletContext context) {
        Object attr = context.getAttribute(ATTR_CATALOG);
        if (attr instanceof List<?>) {
            return (List<Book>) attr;
        }
        return Collections.emptyList();
    }

    public static Book findBookById(ServletContext context, int id) {
        for (Book book : getCatalog(context)) {
            if (book.getId() == id) {
                return book;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public static Map<Integer, Integer> getOrCreateCart(HttpSession session) {
        Object attr = session.getAttribute(SESSION_CART);
        if (attr instanceof Map<?, ?>) {
            return (Map<Integer, Integer>) attr;
        }
        Map<Integer, Integer> cart = new LinkedHashMap<>();
        session.setAttribute(SESSION_CART, cart);
        return cart;
    }

    public static int getTotalCartItems(HttpSession session) {
        if (session == null) {
            return 0;
        }
        Object attr = session.getAttribute(SESSION_CART);
        if (!(attr instanceof Map<?, ?>)) {
            return 0;
        }
        int total = 0;
        for (Object value : ((Map<?, ?>) attr).values()) {
            if (value instanceof Integer) {
                total += (Integer) value;
            }
        }
        return total;
    }

    public static String getCurrency(ServletContext context) {
        Object currency = context.getAttribute(ATTR_CURRENCY);
        return currency != null ? currency.toString() : "Rs.";
    }

    public static String formatPrice(String currency, double price) {
        return escapeHtml(currency) + " " + String.format(Locale.US, "%.2f", price);
    }

    public static String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '&':
                    sb.append("&amp;");
                    break;
                case '<':
                    sb.append("&lt;");
                    break;
                case '>':
                    sb.append("&gt;");
                    break;
                case '"':
                    sb.append("&quot;");
                    break;
                case '\'':
                    sb.append("&#39;");
                    break;
                default:
                    sb.append(c);
            }
        }
        return sb.toString();
    }
}
