<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Student Registration</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/app.js"></script>
</head>
<body>
<div class="navbar">
    <div><strong>College Course Portal</strong></div>
    <div>
        <a href="${pageContext.request.contextPath}/index.jsp">Home</a>
        <a href="${pageContext.request.contextPath}/login.jsp">Login</a>
    </div>
</div>

<div class="container">
    <div class="card auth-card">
        <h2>Student Registration</h2>

        <c:if test="${not empty requestScope.error}">
            <div class="alert alert-error">${requestScope.error}</div>
        </c:if>

        <form id="registerForm" action="${pageContext.request.contextPath}/register" method="post">
            <div class="form-group">
                <label for="name">Full Name</label>
                <input type="text" id="name" name="name" placeholder="Enter your full name">
                <span id="nameError" class="error-msg"></span>
            </div>
            <div class="form-group">
                <label for="email">Email Address</label>
                <input type="email" id="email" name="email" placeholder="student@college.edu">
                <span id="emailError" class="error-msg"></span>
            </div>
            <div class="form-group">
                <label for="mobile">Mobile Number (10 digits)</label>
                <input type="text" id="mobile" name="mobile" placeholder="9876543210">
                <span id="mobileError" class="error-msg"></span>
            </div>
            <div class="form-group">
                <label for="password">Password (min 6 characters)</label>
                <input type="password" id="password" name="password" placeholder="Create a password">
                <span id="passwordError" class="error-msg"></span>
            </div>
            <button type="submit" class="btn btn-success" style="width:100%;">Create Account</button>
        </form>

        <p style="margin-top: 16px; font-size: 14px; text-align: center;">
            Already registered? <a href="${pageContext.request.contextPath}/login.jsp">Login here</a>
        </p>
    </div>
</div>
</body>
</html>
