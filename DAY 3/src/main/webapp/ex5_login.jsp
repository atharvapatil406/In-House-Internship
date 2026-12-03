<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Exercise 5 - Student Login</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<main class="container">
    <div class="page-header">
        <div>
            <h1>Exercise 5: Login Form &amp; Expression Language</h1>
            <p class="subtitle">Concepts: HTML Forms and EL (<code>\${param.*}</code>) (Section 6)</p>
        </div>
    </div>

    <div class="card">
        <h2>Student Portal Login</h2>
        <form action="${pageContext.request.contextPath}/ex5_welcome.jsp" method="post">
            <div class="form-group">
                <label for="username">Student Name / Username:</label>
                <input type="text" id="username" name="username" placeholder="e.g. Ram" required>
            </div>
            <div class="form-group">
                <label for="rollNo">Roll Number:</label>
                <input type="text" id="rollNo" name="rollNo" placeholder="e.g. 101" required>
            </div>
            <div class="form-group">
                <label for="department">Department:</label>
                <select id="department" name="department">
                    <option value="Computer Engineering">Computer Engineering</option>
                    <option value="Information Technology">Information Technology</option>
                    <option value="AI & DS">AI &amp; DS</option>
                </select>
            </div>
            <div class="form-group">
                <label for="password">Password:</label>
                <input type="password" id="password" name="password" placeholder="Enter password" required>
            </div>
            <button class="btn" type="submit">Login &amp; View Welcome Page</button>
        </form>
    </div>
</main>

</body>
</html>
