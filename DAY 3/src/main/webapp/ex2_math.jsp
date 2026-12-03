<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%!
    long square(int number) {
        return (long) number * number;
    }

    long cube(int number) {
        return (long) number * number * number;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Exercise 2 - Square &amp; Cube Calculator</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<main class="container">
    <div class="page-header">
        <div>
            <h1>Exercise 2: Square &amp; Cube Calculator</h1>
            <p class="subtitle">Concepts: Scripting Elements — Declaration (<code>&lt;%! %&gt;</code>), Scriptlet (<code>&lt;% %&gt;</code>), and Expression (<code>&lt;%= %&gt;</code>)</p>
        </div>
    </div>

    <div class="card">
        <h2>Enter a Number</h2>
        <form action="${pageContext.request.contextPath}/ex2_math.jsp" method="get">
            <div class="form-group">
                <label for="num">Integer Value:</label>
                <input type="number" id="num" name="num" placeholder="e.g. 5"
                       value="<%= request.getParameter("num") != null ? request.getParameter("num") : "5" %>" required>
            </div>
            <button class="btn" type="submit">Calculate Square &amp; Cube</button>
        </form>
    </div>

    <%
        String numParam = request.getParameter("num");
        int number = 5;
        boolean valid = true;
        String errorMsg = null;

        if (numParam != null && !numParam.trim().isEmpty()) {
            try {
                number = Integer.parseInt(numParam.trim());
            } catch (NumberFormatException e) {
                valid = false;
                errorMsg = "Please enter a valid 32-bit integer.";
            }
        }
    %>

    <div class="card">
        <h2>Calculation Result</h2>
        <% if (!valid) { %>
            <div class="alert alert-error"><%= errorMsg %></div>
        <% } else {
            long sq = square(number);
            long cb = cube(number);
        %>
            <table>
                <tbody>
                    <tr>
                        <th>Input Number</th>
                        <td><strong><%= number %></strong></td>
                    </tr>
                    <tr>
                        <th>Square (<code>square(<%= number %>)</code>)</th>
                        <td><strong><%= sq %></strong></td>
                    </tr>
                    <tr>
                        <th>Cube (<code>cube(<%= number %>)</code>)</th>
                        <td><strong><%= cb %></strong></td>
                    </tr>
                </tbody>
            </table>
        <% } %>
    </div>
</main>

</body>
</html>
