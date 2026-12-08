<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Admin Dashboard - Course Management</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/app.js"></script>
</head>
<body>
<div class="navbar">
    <div><strong>Admin Panel - Course Management</strong></div>
    <div>
        <span>Admin: ${sessionScope.loggedUser.name}</span>
        <a href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a>
        <a href="${pageContext.request.contextPath}/courses">Student View</a>
        <a href="${pageContext.request.contextPath}/logout">Logout</a>
    </div>
</div>

<div class="container">
    <c:if test="${not empty param.success}">
        <div class="alert alert-success">${param.success}</div>
    </c:if>
    <c:if test="${not empty param.error}">
        <div class="alert alert-error">${param.error}</div>
    </c:if>
    <c:if test="${not empty requestScope.error}">
        <div class="alert alert-error">${requestScope.error}</div>
    </c:if>

    <div class="card">
        <h3>Add New Course</h3>
        <form id="addCourseForm" action="${pageContext.request.contextPath}/admin/course" method="post">
            <input type="hidden" name="action" value="add">
            <div class="grid-2">
                <div class="form-group">
                    <label>Course Name</label>
                    <input type="text" name="name" required placeholder="e.g., Spring Boot Microservices">
                </div>
                <div class="form-group">
                    <label>Instructor</label>
                    <input type="text" name="instructor" required placeholder="e.g., Dr. S. Joshi">
                </div>
                <div class="form-group">
                    <label>Duration</label>
                    <input type="text" name="duration" required placeholder="e.g., 8 Weeks">
                </div>
                <div class="form-group">
                    <label>Total Seats</label>
                    <input type="number" id="totalSeats" name="totalSeats" min="1" required placeholder="40">
                </div>
            </div>
            <button type="submit" class="btn btn-primary">Add Course</button>
        </form>
    </div>

    <div class="card">
        <h3>Manage Courses (Update / Delete)</h3>
        <table>
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Course Name</th>
                    <th>Instructor</th>
                    <th>Duration</th>
                    <th>Total Seats</th>
                    <th>Available Seats</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="c" items="${courses}">
                    <tr>
                        <form action="${pageContext.request.contextPath}/admin/course" method="post">
                            <input type="hidden" name="action" value="update">
                            <input type="hidden" name="id" value="${c.id}">
                            <td>${c.id}</td>
                            <td><input type="text" name="name" value="${c.name}" required style="width:160px;"></td>
                            <td><input type="text" name="instructor" value="${c.instructor}" required style="width:130px;"></td>
                            <td><input type="text" name="duration" value="${c.duration}" required style="width:85px;"></td>
                            <td><input type="number" name="totalSeats" value="${c.totalSeats}" min="1" required style="width:65px;"></td>
                            <td><input type="number" name="availableSeats" value="${c.availableSeats}" min="0" required style="width:65px;"></td>
                            <td style="white-space: nowrap;">
                                <button type="submit" class="btn btn-success" style="padding:6px 10px;">Update</button>
                        </form>
                        <form action="${pageContext.request.contextPath}/admin/course" method="post" style="display:inline;" onsubmit="return confirm('Delete this course?');">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${c.id}">
                            <button type="submit" class="btn btn-danger" style="padding:6px 10px;">Delete</button>
                        </form>
                            </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>

    <div class="card">
        <h3>Course-Wise Registration Report (Java Streams Grouping)</h3>
        <table>
            <thead>
                <tr>
                    <th>Course Name</th>
                    <th>Total Enrolled Students</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="entry" items="${courseReport}">
                    <tr>
                        <td><strong>${entry.key}</strong></td>
                        <td><span class="badge badge-reg">${entry.value} Student(s)</span></td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>

    <div class="card">
        <h3>All Student Registrations</h3>
        <table>
            <thead>
                <tr>
                    <th>Reg ID</th>
                    <th>Student Name</th>
                    <th>Student Email</th>
                    <th>Course Name</th>
                    <th>Instructor</th>
                    <th>Registration Date</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="reg" items="${allRegistrations}">
                    <tr>
                        <td>#${reg.registrationId}</td>
                        <td>${reg.studentName}</td>
                        <td>${reg.studentEmail}</td>
                        <td><strong>${reg.courseName}</strong></td>
                        <td>${reg.instructor}</td>
                        <td>${reg.registrationDate}</td>
                    </tr>
                </c:forEach>
                <c:if test="${empty allRegistrations}">
                    <tr><td colspan="6" style="text-align:center;">No registrations found yet.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>
</body>
</html>
