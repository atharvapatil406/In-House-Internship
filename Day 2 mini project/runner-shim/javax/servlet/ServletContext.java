package javax.servlet;

public interface ServletContext {
    String getInitParameter(String name);
    Object getAttribute(String name);
    void setAttribute(String name, Object object);
    void removeAttribute(String name);
    void log(String msg);
    void log(String message, Throwable throwable);
    String getContextPath();
}
