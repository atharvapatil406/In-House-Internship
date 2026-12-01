package javax.servlet.http;

import javax.servlet.ServletResponse;
import java.io.IOException;

public interface HttpServletResponse extends ServletResponse {
    int SC_OK = 200;
    int SC_FOUND = 302;
    int SC_BAD_REQUEST = 400;
    int SC_UNAUTHORIZED = 401;
    int SC_NOT_FOUND = 404;
    int SC_INTERNAL_SERVER_ERROR = 500;

    void setStatus(int sc);
    int getStatus();
    void setHeader(String name, String value);
    void setDateHeader(String name, long date);
    void addCookie(Cookie cookie);
    void sendError(int sc) throws IOException;
    void sendError(int sc, String msg) throws IOException;
    void sendRedirect(String location) throws IOException;
    String encodeURL(String url);
    String encodeRedirectURL(String url);
}
