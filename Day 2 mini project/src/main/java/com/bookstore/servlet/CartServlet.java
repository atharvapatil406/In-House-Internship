package com.bookstore.servlet;

import com.bookstore.model.Book;
import com.bookstore.util.StoreHelper;

import javax.servlet.DispatcherType;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

/**
 * Manages the user's shopping cart stored in HttpSession (Map<Integer, Integer>).
 * Uses Post/Redirect/Get for mutations and sendError(404) for unknown book IDs.
 */
public class CartServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        String idParam = request.getParameter("id");

        if ("add".equals(action) && idParam != null) {
            if (!addBookToCart(request, response, idParam)) {
                return;
            }
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/cart"));
            return;
        }

        renderCart(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Handle forward from CheckoutServlet when cart is empty
        if (request.getDispatcherType() == DispatcherType.FORWARD) {
            renderCart(request, response);
            return;
        }

        String action = request.getParameter("action");
        String idParam = request.getParameter("id");

        if ("add".equals(action)) {
            if (!addBookToCart(request, response, idParam)) {
                return;
            }
        } else if ("remove".equals(action)) {
            Integer bookId = parseBookId(idParam, response);
            if (bookId == null) {
                return;
            }
            HttpSession session = request.getSession(false);
            if (session != null) {
                Map<Integer, Integer> cart = StoreHelper.getOrCreateCart(session);
                cart.remove(bookId);
            }
        } else if ("clear".equals(action)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                StoreHelper.getOrCreateCart(session).clear();
            }
        }

        // Post/Redirect/Get after changing the cart
        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/cart"));
    }

    private boolean addBookToCart(HttpServletRequest request, HttpServletResponse response, String idParam)
            throws IOException {
        Integer bookId = parseBookId(idParam, response);
        if (bookId == null) {
            return false;
        }

        Book book = StoreHelper.findBookById(getServletContext(), bookId);
        if (book == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Book not found with id: " + bookId);
            return false;
        }

        HttpSession session = request.getSession(true);
        Map<Integer, Integer> cart = StoreHelper.getOrCreateCart(session);
        cart.merge(bookId, 1, Integer::sum);
        return true;
    }

    private Integer parseBookId(String idParam, HttpServletResponse response) throws IOException {
        if (idParam == null || idParam.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing book id parameter.");
            return null;
        }
        try {
            return Integer.parseInt(idParam.trim());
        } catch (NumberFormatException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid book id: " + idParam);
            return null;
        }
    }

    private void renderCart(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setAttribute("pageTitle", "Shopping Cart");
        request.getRequestDispatcher("/header").include(request, response);

        HttpSession session = request.getSession(true);
        Map<Integer, Integer> cart = StoreHelper.getOrCreateCart(session);
        String currency = StoreHelper.getCurrency(getServletContext());
        String contextPath = request.getContextPath();
        Object errorAttr = request.getAttribute("error");

        PrintWriter out = response.getWriter();
        out.println("<section class=\"card\">");
        out.println("  <div class=\"section-header\">");
        out.println("    <div>");
        out.println("      <h1>Your Shopping Cart</h1>");
        out.println("      <p class=\"subtitle\">Review items before proceeding to checkout.</p>");
        out.println("    </div>");
        out.println("    <a class=\"btn btn-secondary\" href=\""
                + response.encodeURL(contextPath + "/catalog") + "\">Continue Shopping</a>");
        out.println("  </div>");

        if (errorAttr != null) {
            out.println("  <div class=\"alert alert-error\">"
                    + StoreHelper.escapeHtml(errorAttr.toString()) + "</div>");
        }

        if (cart.isEmpty()) {
            out.println("  <div class=\"empty-state\">");
            out.println("    <p>Your cart is currently empty.</p>");
            out.println("    <a class=\"btn btn-primary\" href=\""
                    + response.encodeURL(contextPath + "/catalog") + "\">Browse Books</a>");
            out.println("  </div>");
        } else {
            double grandTotal = 0.0;
            out.println("  <div class=\"table-wrap\">");
            out.println("    <table>");
            out.println("      <thead>");
            out.println("        <tr>");
            out.println("          <th>Book</th>");
            out.println("          <th>Author</th>");
            out.println("          <th>Unit Price</th>");
            out.println("          <th>Quantity</th>");
            out.println("          <th>Subtotal</th>");
            out.println("          <th>Action</th>");
            out.println("        </tr>");
            out.println("      </thead>");
            out.println("      <tbody>");

            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                Book book = StoreHelper.findBookById(getServletContext(), entry.getKey());
                if (book == null) {
                    continue;
                }
                int qty = entry.getValue();
                double subtotal = book.getPrice() * qty;
                grandTotal += subtotal;

                out.println("        <tr>");
                out.println("          <td>" + StoreHelper.escapeHtml(book.getTitle()) + "</td>");
                out.println("          <td>" + StoreHelper.escapeHtml(book.getAuthor()) + "</td>");
                out.println("          <td>" + StoreHelper.formatPrice(currency, book.getPrice()) + "</td>");
                out.println("          <td>" + qty + "</td>");
                out.println("          <td>" + StoreHelper.formatPrice(currency, subtotal) + "</td>");
                out.println("          <td>");
                out.println("            <form method=\"post\" action=\""
                        + response.encodeURL(contextPath + "/cart") + "\">");
                out.println("              <input type=\"hidden\" name=\"action\" value=\"remove\">");
                out.println("              <input type=\"hidden\" name=\"id\" value=\"" + book.getId() + "\">");
                out.println("              <button class=\"btn btn-danger btn-sm\" type=\"submit\">Remove</button>");
                out.println("            </form>");
                out.println("          </td>");
                out.println("        </tr>");
            }

            out.println("      </tbody>");
            out.println("      <tfoot>");
            out.println("        <tr>");
            out.println("          <td colspan=\"4\" class=\"text-right\"><strong>Total</strong></td>");
            out.println("          <td colspan=\"2\"><strong>"
                    + StoreHelper.formatPrice(currency, grandTotal) + "</strong></td>");
            out.println("        </tr>");
            out.println("      </tfoot>");
            out.println("    </table>");
            out.println("  </div>");

            out.println("  <div class=\"actions-row right-align\">");
            out.println("    <form method=\"post\" action=\""
                    + response.encodeURL(contextPath + "/cart") + "\">");
            out.println("      <input type=\"hidden\" name=\"action\" value=\"clear\">");
            out.println("      <button class=\"btn btn-secondary\" type=\"submit\">Clear Cart</button>");
            out.println("    </form>");
            out.println("    <form method=\"post\" action=\""
                    + response.encodeURL(contextPath + "/checkout") + "\">");
            out.println("      <button class=\"btn btn-primary\" type=\"submit\">Checkout</button>");
            out.println("    </form>");
            out.println("  </div>");
        }

        out.println("</section>");
        request.getRequestDispatcher("/footer").include(request, response);
    }
}
