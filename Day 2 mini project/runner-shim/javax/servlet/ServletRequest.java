package javax.servlet;

public interface ServletRequest {
    Object getAttribute(String name);
    void setAttribute(String name, Object o);
    void removeAttribute(String name);
    String getParameter(String name);
    DispatcherType getDispatcherType();
    RequestDispatcher getRequestDispatcher(String path);
}
