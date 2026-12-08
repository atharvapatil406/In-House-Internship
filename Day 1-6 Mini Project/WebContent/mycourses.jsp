<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>My Registered Courses</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/app.js"></script>
</head>
<body>
<div class="navbar">
    <div><strong>College Course Portal</strong></div>
    <div>
        <span>Hello, ${sessionScope.loggedUser.name}</span>
        <a href="${pageContext.request.contextPath}/courses">Available Courses</a>
        <a href="${pageContext.request.contextPath}/mycourses">My Courses</a>
        <a href="${pageContext.request.contextPath}/logout">Logout</a>
    </div>
</div>

<div class="container">
    <div class="card">
        <h2>My Registered Courses</h2>

        <c:if test="${not empty param.success}">
            <div class="alert alert-success">${param.success}</div>
        </c:if>
        <c:if test="${not empty requestScope.error}">
            <div class="alert alert-error">${requestScope.error}</div>
        </c:if>

        <table>
            <thead>
                <tr>
                    <th>Reg ID</th>
                    <th>Course Name</th>
                    <th>Instructor</th>
                    <th>Duration</th>
                    <th>Registration Date</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="r" items="${myRegistrations}">
                    <tr>
                        <td>#${r.registrationId}</td>
                        <td><strong>${r.courseName}</strong></td>
                        <td>${r.instructor}</td>
                        <td>${r.duration}</td>
                        <td>${r.registrationDate}</td>
                    </tr>
                </c:forEach>
                <c:if test="${empty myRegistrations}">
                    <tr>
                        <td colspan="5" style="text-align:center;">
                            You have not registered for any courses yet.
                            <a href="${pageContext.request.contextPath}/courses">Browse Courses</a>
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>
</body>
</html>
