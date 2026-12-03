<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Exercise 5 - Personalized Welcome</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<main class="container">
    <div class="page-header">
        <div>
            <h1>Exercise 5: Personalized Welcome Page</h1>
            <p class="subtitle">Concepts: Accessing Request Parameters via EL (<code>\${param.*}</code>)</p>
        </div>
    </div>

    <div class="card">
        <c:choose>
            <c:when test="${not empty param.username}">
                <div class="alert alert-success">
                    <h2>Welcome, <c:out value="${param.username}" />!</h2>
                    <p>You have logged in to the TCET Student Portal.</p>
                </div>
                <table>
                    <tbody>
                        <tr>
                            <th>Username (<code>\${param.username}</code>)</th>
                            <td><c:out value="${param.username}" /></td>
                        </tr>
                        <tr>
                            <th>Roll Number (<code>\${param.rollNo}</code>)</th>
                            <td><c:out value="${param.rollNo}" /></td>
                        </tr>
                        <tr>
                            <th>Department (<code>\${param.department}</code>)</th>
                            <td><c:out value="${param.department}" /></td>
                        </tr>
                        <tr>
                            <th>HTTP Method (<code>\${pageContext.request.method}</code>)</th>
                            <td>${pageContext.request.method}</td>
                        </tr>
                    </tbody>
                </table>
            </c:when>
            <c:otherwise>
                <div class="alert alert-error">
                    No login details received. Please submit the login form first.
                </div>
            </c:otherwise>
        </c:choose>

        <div class="actions-row">
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/ex5_login.jsp">Back to Login Form</a>
        </div>
    </div>
</main>

</body>
</html>
