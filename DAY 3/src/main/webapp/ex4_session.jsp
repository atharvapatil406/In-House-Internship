<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%!
    private String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;");
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Exercise 4 - JSP Implicit Objects</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<main class="container">
    <div class="page-header">
        <div>
            <h1>Exercise 4: JSP Implicit Objects &amp; Session Scope</h1>
            <p class="subtitle">Concepts: <code>request</code>, <code>session</code>, <code>application</code>, and <code>out</code> (Section 5.3)</p>
        </div>
    </div>

    <%
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        if ("clear".equals(action)) {
            session.removeAttribute("studentName");
        } else {
            String submittedName = request.getParameter("name");
            if (submittedName != null && !submittedName.trim().isEmpty()) {
                session.setAttribute("studentName", submittedName.trim());
            }
        }
        application.setAttribute("college", "TCET (Thakur College of Engineering and Technology)");
        String storedStudent = (String) session.getAttribute("studentName");
    %>

    <div class="card">
        <h2>Update Student Name in Session</h2>
        <form action="${pageContext.request.contextPath}/ex4_session.jsp" method="get">
            <div class="form-group">
                <label for="name">Student Name:</label>
                <input type="text" id="name" name="name" placeholder="Enter student name (e.g. Ram)"
                       value="<%= escapeHtml(storedStudent) %>" required>
            </div>
            <div class="actions-row">
                <button class="btn" type="submit">Save in Session</button>
                <a class="btn btn-danger" href="${pageContext.request.contextPath}/ex4_session.jsp?action=clear">Clear Session Attribute</a>
            </div>
        </form>
    </div>

    <div class="card">
        <h2>Output Written via Implicit <code>out</code> Object</h2>
        <div class="alert alert-success">
            <%
                if (storedStudent != null) {
                    out.println("<strong>Student Name (from session):</strong> " + escapeHtml(storedStudent));
                } else {
                    out.println("<strong>Student Name (from session):</strong> <em>Not set yet — submit the form above.</em>");
                }
                out.println("<br><strong>College (from application):</strong> " + escapeHtml((String) application.getAttribute("college")));
                out.println("<br><strong>Session ID:</strong> " + escapeHtml(session.getId()));
            %>
        </div>
    </div>

    <div class="card">
        <h2>Nine JSP Implicit Objects Reference</h2>
        <table>
            <thead>
                <tr><th>Object</th><th>Purpose</th></tr>
            </thead>
            <tbody>
                <tr><td><code>request</code></td><td>Represents the client's HTTP request; reads parameters and attributes.</td></tr>
                <tr><td><code>response</code></td><td>Represents the HTTP response being created.</td></tr>
                <tr><td><code>out</code></td><td>JSP writer used to write content to the response.</td></tr>
                <tr><td><code>session</code></td><td>Stores data associated with a user's HTTP session.</td></tr>
                <tr><td><code>application</code></td><td><code>ServletContext</code>; shares application-wide attributes.</td></tr>
                <tr><td><code>config</code></td><td><code>ServletConfig</code> for the JSP Servlet.</td></tr>
                <tr><td><code>pageContext</code></td><td>Provides access to page context, scopes, and other JSP objects.</td></tr>
                <tr><td><code>page</code></td><td>Reference to the current generated Servlet instance (<code>this</code>).</td></tr>
                <tr><td><code>exception</code></td><td>Throwable available on an error page configured with <code>isErrorPage=true</code>.</td></tr>
            </tbody>
        </table>
    </div>
</main>

</body>
</html>
