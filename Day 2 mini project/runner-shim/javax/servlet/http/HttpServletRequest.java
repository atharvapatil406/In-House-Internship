package javax.servlet.http;

import javax.servlet.ServletRequest;

public interface HttpServletRequest extends ServletRequest {
    String getMethod();
    String getRequestURI();
    String getQueryString();
    String getContextPath();
    String getHeader(String name);
    Cookie[] getCookies();
    HttpSession getSession();
    HttpSession getSession(boolean create);
}
