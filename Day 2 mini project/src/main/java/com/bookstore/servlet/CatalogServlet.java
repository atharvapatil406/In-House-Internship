package com.bookstore.servlet;

import com.bookstore.model.Book;
import com.bookstore.util.StoreHelper;

import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Displays the shared book catalogue (or a single book by ?id=) and reads
 * currency configuration from ServletConfig init-params at startup.
 */
public class CatalogServlet extends HttpServlet {

    private String currency = "Rs.";

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        String configuredCurrency = config.getInitParameter("currency");
        if (configuredCurrency != null && !configuredCurrency.isBlank()) {
            this.currency = configuredCurrency.trim();
        }

        ServletContext context = getServletContext();
        context.setAttribute(StoreHelper.ATTR_CURRENCY, this.currency);

        if (context.getAttribute(StoreHelper.ATTR_CATALOG) == null) {
            context.setAttribute(StoreHelper.ATTR_CATALOG, StoreHelper.createInitialBooks());
        }

        List<Book> books = StoreHelper.getCatalog(context);
        context.log("[CatalogServlet] init() loaded " + books.size() + " books with currency=" + this.currency);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Inspect request header as part of HTTP request handling
        String userAgent = request.getHeader("User-Agent");
        if (userAgent != null) {
            getServletContext().log("[CatalogServlet] Catalogue requested by: " + userAgent);
        }

        String idParam = request.getParameter("id");
        if (idParam != null && !idParam.isBlank()) {
            renderSingleBook(request, response, idParam.trim());
            return;
        }

        renderCatalogTable(request, response);
    }

    private void renderSingleBook(HttpServletRequest request, HttpServletResponse response, String idParam)
            throws ServletException, IOException {
        int bookId;
        try {
            bookId = Integer.parseInt(idParam);
        } catch (NumberFormatException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid book id: " + idParam);
            return;
        }

        Book book = StoreHelper.findBookById(getServletContext(), bookId);
        if (book == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Book not found with id: " + bookId);
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        request.setAttribute("pageTitle", book.getTitle());
        request.getRequestDispatcher("/header").include(request, response);

        String contextPath = request.getContextPath();
        PrintWriter out = response.getWriter();
        out.println("<section class=\"card\">");
        out.println("  <h1>" + StoreHelper.escapeHtml(book.getTitle()) + "</h1>");
        out.println("  <p class=\"subtitle\">Book ID #" + book.getId() + " &middot; Author: "
                + StoreHelper.escapeHtml(book.getAuthor()) + "</p>");
        out.println("  <p class=\"price-tag\">" + StoreHelper.formatPrice(currency, book.getPrice()) + "</p>");
        out.println("  <div class=\"actions-row\">");
        out.println("    <form method=\"post\" action=\"" + response.encodeURL(contextPath + "/cart") + "\">");
        out.println("      <input type=\"hidden\" name=\"action\" value=\"add\">");
        out.println("      <input type=\"hidden\" name=\"id\" value=\"" + book.getId() + "\">");
        out.println("      <button class=\"btn btn-primary\" type=\"submit\">Add to cart</button>");
        out.println("    </form>");
        out.println("    <a class=\"btn btn-secondary\" href=\""
                + response.encodeURL(contextPath + "/catalog") + "\">Back to Catalogue</a>");
        out.println("  </div>");
        out.println("</section>");

        request.getRequestDispatcher("/footer").include(request, response);
    }

    private void renderCatalogTable(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setAttribute("pageTitle", "Catalogue");
        request.getRequestDispatcher("/header").include(request, response);

        List<Book> books = StoreHelper.getCatalog(getServletContext());
        String contextPath = request.getContextPath();
        PrintWriter out = response.getWriter();

        out.println("<section class=\"card\">");
        out.println("  <div class=\"section-header\">");
        out.println("    <div>");
        out.println("      <h1>Book Catalogue</h1>");
        out.println("      <p class=\"subtitle\">All prices shown in " + StoreHelper.escapeHtml(currency) + "</p>");
        out.println("    </div>");
        out.println("    <a class=\"btn btn-secondary\" href=\""
                + response.encodeURL(contextPath + "/cart") + "\">Go to Cart</a>");
        out.println("  </div>");

        out.println("  <div class=\"table-wrap\">");
        out.println("    <table>");
        out.println("      <thead>");
        out.println("        <tr>");
        out.println("          <th>ID</th>");
        out.println("          <th>Title</th>");
        out.println("          <th>Author</th>");
        out.println("          <th>Price</th>");
        out.println("          <th>Action</th>");
        out.println("        </tr>");
        out.println("      </thead>");
        out.println("      <tbody>");

        for (Book book : books) {
            String detailUrl = response.encodeURL(contextPath + "/catalog?id=" + book.getId());
            out.println("        <tr>");
            out.println("          <td>" + book.getId() + "</td>");
            out.println("          <td><a href=\"" + detailUrl + "\">"
                    + StoreHelper.escapeHtml(book.getTitle()) + "</a></td>");
            out.println("          <td>" + StoreHelper.escapeHtml(book.getAuthor()) + "</td>");
            out.println("          <td>" + StoreHelper.formatPrice(currency, book.getPrice()) + "</td>");
            out.println("          <td>");
            out.println("            <form method=\"post\" action=\""
                    + response.encodeURL(contextPath + "/cart") + "\">");
            out.println("              <input type=\"hidden\" name=\"action\" value=\"add\">");
            out.println("              <input type=\"hidden\" name=\"id\" value=\"" + book.getId() + "\">");
            out.println("              <button class=\"btn btn-primary btn-sm\" type=\"submit\">Add to cart</button>");
            out.println("            </form>");
            out.println("          </td>");
            out.println("        </tr>");
        }

        out.println("      </tbody>");
        out.println("    </table>");
        out.println("  </div>");
        out.println("</section>");

        request.getRequestDispatcher("/footer").include(request, response);
    }

    @Override
    public void destroy() {
        String message = "[CatalogServlet] destroy() invoked; releasing catalogue resources.";
        if (getServletContext() != null) {
            getServletContext().log(message);
        }
        System.out.println(message);
    }
}
