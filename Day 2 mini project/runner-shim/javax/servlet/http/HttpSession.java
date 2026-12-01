package javax.servlet.http;

import javax.servlet.ServletContext;

public interface HttpSession {
    String getId();
    ServletContext getServletContext();
    Object getAttribute(String name);
    void setAttribute(String name, Object value);
    void removeAttribute(String name);
    void invalidate();
}
