<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Exercise 9 - Registration Details</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<main class="container">
    <div class="page-header">
        <div>
            <h1>Exercise 9: Registration Confirmation</h1>
            <p class="subtitle">Processed by <code>RegistrationServlet</code> and forwarded to <code>ex9_result.jsp</code></p>
        </div>
    </div>

    <div class="card">
        <c:choose>
            <c:when test="${not empty requestScope.name}">
                <div class="alert alert-success">
                    Student registration processed successfully!
                </div>
                <table>
                    <tbody>
                        <tr>
                            <th>Student Name</th>
                            <td><strong><c:out value="${requestScope.name}" /></strong></td>
                        </tr>
                        <tr>
                            <th>Roll Number</th>
                            <td><c:out value="${requestScope.roll}" /></td>
                        </tr>
                        <tr>
                            <th>Email</th>
                            <td><c:out value="${requestScope.email}" /></td>
                        </tr>
                        <tr>
                            <th>Department</th>
                            <td><c:out value="${requestScope.department}" /></td>
                        </tr>
                        <tr>
                            <th>Semester</th>
                            <td><c:out value="${requestScope.semester}" /></td>
                        </tr>
                        <tr>
                            <th>Registered At</th>
                            <td><c:out value="${requestScope.registeredAt}" /></td>
                        </tr>
                    </tbody>
                </table>
            </c:when>
            <c:otherwise>
                <div class="alert alert-error">
                    No registration data found. Please submit the registration form first.
                </div>
            </c:otherwise>
        </c:choose>

        <div class="actions-row">
            <a class="btn" href="${pageContext.request.contextPath}/ex9_register.jsp">Register Another Student</a>
        </div>
    </div>
</main>

</body>
</html>
