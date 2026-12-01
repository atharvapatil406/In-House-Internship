package javax.servlet;

import java.io.IOException;

public interface RequestDispatcher {
    String ERROR_STATUS_CODE = "javax.servlet.error.status_code";
    String ERROR_MESSAGE = "javax.servlet.error.message";
    String ERROR_REQUEST_URI = "javax.servlet.error.request_uri";
    String ERROR_EXCEPTION = "javax.servlet.error.exception";

    void forward(ServletRequest request, ServletResponse response) throws ServletException, IOException;
    void include(ServletRequest request, ServletResponse response) throws ServletException, IOException;
}
