<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Exercise 9 - Student Registration</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<main class="container">
    <div class="page-header">
        <div>
            <h1>Exercise 9: Student Registration (JSP + Servlet)</h1>
            <p class="subtitle">Concepts: Submitting HTML form to <code>RegistrationServlet</code> (<code>/register</code>) and forwarding to <code>ex9_result.jsp</code></p>
        </div>
    </div>

    <div class="card">
        <h2>Student Registration Form</h2>

        <c:if test="${not empty requestScope.error}">
            <div class="alert alert-error"><c:out value="${requestScope.error}" /></div>
        </c:if>

        <form action="${pageContext.request.contextPath}/register" method="post">
            <div class="form-group">
                <label for="name">Student Name:</label>
                <input type="text" id="name" name="name" placeholder="e.g. Ram Shah"
                       value="<c:out value='${param.name}' />" required>
            </div>
            <div class="form-group">
                <label for="roll">Roll Number:</label>
                <input type="text" id="roll" name="roll" placeholder="e.g. 101"
                       value="<c:out value='${param.roll}' />" required>
            </div>
            <div class="form-group">
                <label for="email">Email Address:</label>
                <input type="email" id="email" name="email" placeholder="e.g. ram@tcetmumbai.in"
                       value="<c:out value='${param.email}' />">
            </div>
            <div class="form-group">
                <label for="department">Department:</label>
                <select id="department" name="department">
                    <option value="Computer Engineering">Computer Engineering</option>
                    <option value="Information Technology">Information Technology</option>
                    <option value="AI & DS">AI &amp; DS</option>
                    <option value="Electronics & Telecommunication">Electronics &amp; Telecommunication</option>
                </select>
            </div>
            <div class="form-group">
                <label for="semester">Semester:</label>
                <select id="semester" name="semester">
                    <option value="Semester I">Semester I</option>
                    <option value="Semester II">Semester II</option>
                    <option value="Semester III">Semester III</option>
                    <option value="Semester IV">Semester IV</option>
                    <option value="Semester V">Semester V</option>
                    <option value="Semester VI" selected>Semester VI</option>
                    <option value="Semester VII">Semester VII</option>
                    <option value="Semester VIII">Semester VIII</option>
                </select>
            </div>
            <button class="btn" type="submit">Register Student</button>
        </form>
    </div>
</main>

</body>
</html>
