<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Available Courses</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
    <script>const contextPath = "${pageContext.request.contextPath}";</script>
    <script src="${pageContext.request.contextPath}/js/app.js"></script>
</head>
<body>
<div class="navbar">
    <div><strong>College Course Portal</strong></div>
    <div>
        <span>Hello, ${sessionScope.loggedUser.name}</span>
        <a href="${pageContext.request.contextPath}/courses">Available Courses</a>
        <a href="${pageContext.request.contextPath}/mycourses">My Courses</a>
        <c:if test="${sessionScope.loggedUser.role == 'ADMIN'}">
            <a href="${pageContext.request.contextPath}/admin/dashboard">Admin Dashboard</a>
        </c:if>
        <a href="${pageContext.request.contextPath}/logout">Logout</a>
    </div>
</div>

<div class="container">
    <div class="card">
        <h2>Available Courses</h2>

        <c:if test="${not empty param.success}">
            <div class="alert alert-success">${param.success}</div>
        </c:if>
        <c:if test="${not empty param.error}">
            <div class="alert alert-error">${param.error}</div>
        </c:if>
        <c:if test="${not empty requestScope.error}">
            <div class="alert alert-error">${requestScope.error}</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/courses" method="get" class="filter-bar" style="margin-bottom: 18px;">
            <div>
                <label><strong>Filter by Duration:</strong></label><br>
                <select name="duration" style="padding: 8px; border-radius: 6px; border: 1px solid #cbd5e1;">
                    <option value="ALL">All Durations</option>
                    <c:forEach var="dur" items="${durations}">
                        <option value="${dur}" ${param.duration == dur ? 'selected' : ''}>${dur}</option>
                    </c:forEach>
                </select>
            </div>
            <div>
                <label><strong>Sort By:</strong></label><br>
                <select name="sortBy" style="padding: 8px; border-radius: 6px; border: 1px solid #cbd5e1;">
                    <option value="name" ${param.sortBy == 'name' ? 'selected' : ''}>Course Name (A-Z)</option>
                    <option value="seats" ${param.sortBy == 'seats' ? 'selected' : ''}>Available Seats (High-Low)</option>
                    <option value="duration" ${param.sortBy == 'duration' ? 'selected' : ''}>Duration</option>
                </select>
            </div>
            <div>
                <label>
                    <input type="checkbox" name="onlyAvailable" value="true" ${param.onlyAvailable == 'true' ? 'checked' : ''}>
                    Only Show Available Seats (&gt; 0)
                </label>
            </div>
            <div>
                <button type="submit" class="btn btn-primary">Apply Filter / Sort</button>
                <a href="${pageContext.request.contextPath}/courses" class="btn btn-secondary">Reset</a>
            </div>
        </form>

        <table>
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Course Name</th>
                    <th>Instructor</th>
                    <th>Duration</th>
                    <th>Seats (Available / Total)</th>
                    <th>Live Check (AJAX)</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="c" items="${courses}">
                    <tr>
                        <td>${c.id}</td>
                        <td><strong>${c.name}</strong></td>
                        <td>${c.instructor}</td>
                        <td>${c.duration}</td>
                        <td>
                            <c:choose>
                                <c:when test="${c.availableSeats > 0}">
                                    <span class="badge badge-open">${c.availableSeats} / ${c.totalSeats} Open</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge badge-full">0 / ${c.totalSeats} Full</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <button type="button" class="btn btn-secondary check-seats-btn" data-course-id="${c.id}" style="padding: 6px 10px; font-size: 12px;">
                                Check Live
                            </button>
                            <span id="seat-status-${c.id}" style="font-size: 12px; margin-left: 6px; color: #2563eb;"></span>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${registeredIds.contains(c.id)}">
                                    <span class="badge badge-reg">Already Registered</span>
                                </c:when>
                                <c:when test="${c.availableSeats <= 0}">
                                    <button class="btn" disabled>Seats Full</button>
                                </c:when>
                                <c:otherwise>
                                    <form action="${pageContext.request.contextPath}/registerCourse" method="post" class="register-course-form" style="margin:0;">
                                        <input type="hidden" name="courseId" value="${c.id}">
                                        <button type="submit" class="btn btn-success">Register</button>
                                    </form>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty courses}">
                    <tr><td colspan="7" style="text-align:center;">No courses match your filter criteria.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>
</body>
</html>
