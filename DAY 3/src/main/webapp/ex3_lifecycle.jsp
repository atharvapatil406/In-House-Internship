<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%!
    private int serviceCallCount = 0;

    public void jspInit() {
        System.out.println("JSP Initialized");
    }

    public void jspDestroy() {
        System.out.println("JSP Destroyed");
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Exercise 3 - JSP Life Cycle</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<main class="container">
    <div class="page-header">
        <div>
            <h1>Exercise 3: JSP Life Cycle Demonstration</h1>
            <p class="subtitle">Concepts: <code>jspInit()</code>, <code>_jspService()</code>, and <code>jspDestroy()</code> (Section 3.2)</p>
        </div>
    </div>

    <%
        serviceCallCount++;
        System.out.println("Request processed by JSP service method (Hit #" + serviceCallCount + ")");
    %>

    <div class="card">
        <h2>Server Console &amp; Request Counter</h2>
        <div class="alert alert-info">
            Check the terminal / Tomcat console output! Refreshing this page logs
            <code>Request processed by JSP service method</code> on every request, while
            <code>JSP Initialized</code> logs once when the JSP Servlet initializes, and
            <code>JSP Destroyed</code> logs when the server shuts down.
        </div>
        <p><strong>Welcome to JSP Internship.</strong></p>
        <p>Total <code>_jspService()</code> invocations since initialization: <strong><%= serviceCallCount %></strong></p>
        <div class="actions-row">
            <a class="btn" href="${pageContext.request.contextPath}/ex3_lifecycle.jsp">Refresh Page (Trigger _jspService)</a>
        </div>
    </div>

    <div class="card">
        <h2>JSP Life Cycle Phases</h2>
        <table>
            <thead>
                <tr>
                    <th>Phase</th>
                    <th>Explanation</th>
                </tr>
            </thead>
            <tbody>
                <tr><td>1. Translation</td><td>The JSP container translates the JSP file into Java Servlet source code.</td></tr>
                <tr><td>2. Compilation</td><td>The generated Java source is compiled into a <code>.class</code> file.</td></tr>
                <tr><td>3. Class Loading</td><td>The container loads the generated Servlet class.</td></tr>
                <tr><td>4. Instantiation</td><td>The container creates an instance of the generated class.</td></tr>
                <tr><td>5. Initialization</td><td><code>jspInit()</code> is called once to initialize resources for that JSP Servlet instance.</td></tr>
                <tr><td>6. Request Processing</td><td>The container invokes <code>_jspService()</code> for each incoming request.</td></tr>
                <tr><td>7. Destruction</td><td><code>jspDestroy()</code> is called before the JSP Servlet instance is removed.</td></tr>
            </tbody>
        </table>
    </div>
</main>

</body>
</html>
