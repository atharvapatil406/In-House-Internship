<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Online Student Course Registration System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="navbar">
    <div><strong>College Course Portal</strong></div>
    <div>
        <c:choose>
            <c:when test="${not empty sessionScope.loggedUser}">
                <span>Welcome, ${sessionScope.loggedUser.name}</span>
                <a href="${pageContext.request.contextPath}/courses">Courses</a>
                <a href="${pageContext.request.contextPath}/mycourses">My Courses</a>
                <a href="${pageContext.request.contextPath}/logout">Logout</a>
            </c:when>
            <c:otherwise>
                <a href="${pageContext.request.contextPath}/login.jsp">Login</a>
                <a href="${pageContext.request.contextPath}/register.jsp">Register</a>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<div class="container">
    <div class="card" style="text-align:center; padding: 48px 24px;">
        <h1>Online Student Course Registration & Management System</h1>
        <p style="font-size: 16px; color: #475569; max-width: 650px; margin: 12px auto 28px;">
            Browse available semester courses, check real-time seat availability, and enroll online with instant confirmation.
        </p>
        <a href="${pageContext.request.contextPath}/login.jsp" class="btn btn-primary">Student / Admin Login</a>
        <a href="${pageContext.request.contextPath}/register.jsp" class="btn btn-success" style="margin-left: 10px;">New Student Registration</a>

        <div style="margin-top: 32px; font-size: 13px; color: #64748b;">
            <strong>Demo Credentials:</strong><br>
            Student: <code>rahul@college.edu</code> / <code>student123</code> &nbsp;|&nbsp;
            Admin: <code>admin@college.edu</code> / <code>admin123</code>
        </div>
    </div>
</div>
</body>
</html>
