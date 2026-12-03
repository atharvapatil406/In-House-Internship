<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"
         import="java.util.Date, java.time.LocalDateTime, java.time.format.DateTimeFormatter" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Exercise 1 - Student Information</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<main class="container">
    <div class="page-header">
        <div>
            <h1>Exercise 1: Student Information</h1>
            <p class="subtitle">Concepts: JSP Basics — Page Directives (<code>&lt;%@ page %&gt;</code>) and Expression Tags (<code>&lt;%= ... %&gt;</code>)</p>
        </div>
    </div>

    <div class="card">
        <h2>Student Profile</h2>
        <table>
            <tbody>
                <tr>
                    <th>Student Name</th>
                    <td><%= "Ram Shah" %></td>
                </tr>
                <tr>
                    <th>Roll Number</th>
                    <td><%= 101 %></td>
                </tr>
                <tr>
                    <th>Department</th>
                    <td><%= "Computer Engineering" %></td>
                </tr>
                <tr>
                    <th>Semester</th>
                    <td><%= "Semester VI (Third Year)" %></td>
                </tr>
                <tr>
                    <th>College</th>
                    <td><%= "Thakur College of Engineering and Technology (TCET)" %></td>
                </tr>
                <tr>
                    <th>Current Server Date (java.util.Date)</th>
                    <td><%= new Date() %></td>
                </tr>
                <tr>
                    <th>Formatted Timestamp (java.time)</th>
                    <td><%= LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm:ss a")) %></td>
                </tr>
            </tbody>
        </table>
    </div>
</main>

</body>
</html>
