package com.bookstore.servlet;

import com.bookstore.model.Book;
import com.bookstore.util.StoreHelper;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Handles checkout: GET previews the order; POST confirms the order,
 * displays an order summary, and empties the session cart.
 */
public class CheckoutServlet extends HttpServlet {

    private static final DateTimeFormatter ORDER_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final class OrderLine {
        private final Book book;
        private final int quantity;
        private final double lineTotal;

        OrderLine(Book book, int quantity) {
            this.book = book;
            this.quantity = quantity;
            this.lineTotal = book.getPrice() * quantity;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(true);
        Map<Integer, Integer> cart = StoreHelper.getOrCreateCart(session);

        response.setContentType("text/html;charset=UTF-8");
        request.setAttribute("pageTitle", "Checkout");
        request.getRequestDispatcher("/header").include(request, response);

        String contextPath = request.getContextPath();
        PrintWriter out = response.getWriter();

        out.println("<section class=\"card\">");
        out.println("  <h1>Checkout Review</h1>");
        if (cart.isEmpty()) {
            out.println("  <div class=\"empty-state\">");
            out.println("    <p>Your cart is empty. Add books from the catalogue before checking out.</p>");
            out.println("    <a class=\"btn btn-primary\" href=\""
                    + response.encodeURL(contextPath + "/catalog") + "\">Browse Catalogue</a>");
            out.println("  </div>");
        } else {
            List<OrderLine> lines = buildOrderLines(cart);
            double total = calculateTotal(lines);
            String currency = StoreHelper.getCurrency(getServletContext());

            out.println("  <p class=\"subtitle\">Confirm your items below to place the order.</p>");
            renderOrderTable(out, lines, currency, total);

            out.println("  <div class=\"actions-row right-align\">");
            out.println("    <a class=\"btn btn-secondary\" href=\""
                    + response.encodeURL(contextPath + "/cart") + "\">Back to Cart</a>");
            out.println("    <form method=\"post\" action=\""
                    + response.encodeURL(contextPath + "/checkout") + "\">");
            out.println("      <button class=\"btn btn-primary\" type=\"submit\">Confirm &amp; Place Order</button>");
            out.println("    </form>");
            out.println("  </div>");
        }
        out.println("</section>");

        request.getRequestDispatcher("/footer").include(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(true);
        Map<Integer, Integer> cart = StoreHelper.getOrCreateCart(session);

        if (cart.isEmpty()) {
            request.setAttribute("error", "Your cart is empty. Add books before checking out.");
            request.getRequestDispatcher("/cart").forward(request, response);
            return;
        }

        List<OrderLine> lines = buildOrderLines(cart);
        if (lines.isEmpty()) {
            cart.clear();
            request.setAttribute("error", "No valid items found in your cart.");
            request.getRequestDispatcher("/cart").forward(request, response);
            return;
        }

        double total = calculateTotal(lines);
        String currency = StoreHelper.getCurrency(getServletContext());
        String username = (String) session.getAttribute(StoreHelper.SESSION_USER);
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String placedAt = LocalDateTime.now().format(ORDER_TIME_FORMAT);

        // Empty the cart before including HeaderServlet so header shows Cart (0)
        cart.clear();

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("text/html;charset=UTF-8");
        request.setAttribute("pageTitle", "Order Summary");
        request.getRequestDispatcher("/header").include(request, response);

        String contextPath = request.getContextPath();
        PrintWriter out = response.getWriter();

        out.println("<section class=\"card\">");
        out.println("  <div class=\"alert alert-success\">");
        out.println("    <strong>Order Confirmed!</strong> Thank you, "
                + StoreHelper.escapeHtml(username != null ? username : "Customer")
                + ". Your cart has been emptied.");
        out.println("  </div>");
        out.println("  <h1>Order Summary</h1>");
        out.println("  <p class=\"subtitle\">Order Reference: <strong>" + orderId
                + "</strong> &middot; Placed at: " + placedAt + "</p>");

        renderOrderTable(out, lines, currency, total);

        out.println("  <div class=\"actions-row\">");
        out.println("    <a class=\"btn btn-primary\" href=\""
                + response.encodeURL(contextPath + "/catalog") + "\">Continue Shopping</a>");
        out.println("    <a class=\"btn btn-secondary\" href=\""
                + response.encodeURL(contextPath + "/home") + "\">Back to Home</a>");
        out.println("  </div>");
        out.println("</section>");

        request.getRequestDispatcher("/footer").include(request, response);
    }

    private List<OrderLine> buildOrderLines(Map<Integer, Integer> cart) {
        List<OrderLine> lines = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            Book book = StoreHelper.findBookById(getServletContext(), entry.getKey());
            if (book != null && entry.getValue() > 0) {
                lines.add(new OrderLine(book, entry.getValue()));
            }
        }
        return lines;
    }

    private double calculateTotal(List<OrderLine> lines) {
        double total = 0.0;
        for (OrderLine line : lines) {
            total += line.lineTotal;
        }
        return total;
    }

    private void renderOrderTable(PrintWriter out, List<OrderLine> lines, String currency, double total) {
        out.println("  <div class=\"table-wrap\">");
        out.println("    <table>");
        out.println("      <thead>");
        out.println("        <tr>");
        out.println("          <th>ID</th>");
        out.println("          <th>Title</th>");
        out.println("          <th>Author</th>");
        out.println("          <th>Unit Price</th>");
        out.println("          <th>Quantity</th>");
        out.println("          <th>Line Total</th>");
        out.println("        </tr>");
        out.println("      </thead>");
        out.println("      <tbody>");
        for (OrderLine line : lines) {
            out.println("        <tr>");
            out.println("          <td>" + line.book.getId() + "</td>");
            out.println("          <td>" + StoreHelper.escapeHtml(line.book.getTitle()) + "</td>");
            out.println("          <td>" + StoreHelper.escapeHtml(line.book.getAuthor()) + "</td>");
            out.println("          <td>" + StoreHelper.formatPrice(currency, line.book.getPrice()) + "</td>");
            out.println("          <td>" + line.quantity + "</td>");
            out.println("          <td>" + StoreHelper.formatPrice(currency, line.lineTotal) + "</td>");
            out.println("        </tr>");
        }
        out.println("      </tbody>");
        out.println("      <tfoot>");
        out.println("        <tr>");
        out.println("          <td colspan=\"5\" class=\"text-right\"><strong>Order Total</strong></td>");
        out.println("          <td><strong>" + StoreHelper.formatPrice(currency, total) + "</strong></td>");
        out.println("        </tr>");
        out.println("      </tfoot>");
        out.println("    </table>");
        out.println("  </div>");
    }
}
