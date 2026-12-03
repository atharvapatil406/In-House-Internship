<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"
         import="java.util.ArrayList, java.util.List, com.tcet.Student" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Exercise 7 - Student List (JSTL c:forEach)</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<%
    request.setCharacterEncoding("UTF-8");
    String action = request.getParameter("action");

    @SuppressWarnings("unchecked")
    List<Student> students = (List<Student>) session.getAttribute("studentDirectory");
    if (students == null || "reset".equals(action)) {
        students = new ArrayList<>();
        students.add(new Student(101, "Ram Shah", "Computer Engineering", "Sem VI", 9.15));
        students.add(new Student(102, "Aarav Mehta", "Computer Engineering", "Sem VI", 8.70));
        students.add(new Student(103, "Priya Nair", "Information Technology", "Sem VI", 9.40));
        students.add(new Student(104, "Rohan Kulkarni", "AI & DS", "Sem IV", 8.25));
        students.add(new Student(105, "Sneha Verma", "Computer Engineering", "Sem VI", 8.95));
        session.setAttribute("studentDirectory", students);
    }

    if ("add".equals(action)) {
        String name = request.getParameter("name");
        String rollStr = request.getParameter("rollNo");
        String dept = request.getParameter("department");
        String sem = request.getParameter("semester");
        String cgpaStr = request.getParameter("cgpa");
        if (name != null && !name.trim().isEmpty() && rollStr != null && cgpaStr != null) {
            try {
                int rollNo = Integer.parseInt(rollStr.trim());
                double cgpa = Double.parseDouble(cgpaStr.trim());
                students.add(new Student(
                    rollNo,
                    name.trim(),
                    dept != null ? dept.trim() : "Computer Engineering",
                    sem != null ? sem.trim() : "Sem VI",
                    cgpa
                ));
            } catch (NumberFormatException ignored) {
                request.setAttribute("formError", "Roll No and CGPA must be valid numbers.");
            }
        }
    }

    request.setAttribute("students", students);
%>

<main class="container">
    <div class="page-header">
        <div>
            <h1>Exercise 7: Student List Using JSTL <code>&lt;c:forEach&gt;</code></h1>
            <p class="subtitle">Concepts: Iterating over a <code>List&lt;Student&gt;</code> collection in <code>requestScope</code> (Section 7.6)</p>
        </div>
    </div>

    <div class="card">
        <h2>Student Directory (<c:out value="${requestScope.students.size()}" /> Students)</h2>
        <table>
            <thead>
                <tr>
                    <th>#</th>
                    <th>Roll No</th>
                    <th>Student Name</th>
                    <th>Department</th>
                    <th>Semester</th>
                    <th>CGPA</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="student" items="${requestScope.students}" varStatus="status">
                    <tr>
                        <td><c:out value="${status.index + 1}" /></td>
                        <td><c:out value="${student.rollNo}" /></td>
                        <td><strong><c:out value="${student.name}" /></strong></td>
                        <td><c:out value="${student.department}" /></td>
                        <td><c:out value="${student.semester}" /></td>
                        <td><c:out value="${student.cgpa}" /></td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>

    <div class="card">
        <h2>Add Student to List</h2>
        <c:if test="${not empty requestScope.formError}">
            <div class="alert alert-error"><c:out value="${requestScope.formError}" /></div>
        </c:if>
        <form action="${pageContext.request.contextPath}/ex7_studentList.jsp" method="post">
            <input type="hidden" name="action" value="add">
            <div class="form-group">
                <label for="rollNo">Roll Number:</label>
                <input type="number" id="rollNo" name="rollNo" placeholder="e.g. 106" required>
            </div>
            <div class="form-group">
                <label for="name">Student Name:</label>
                <input type="text" id="name" name="name" placeholder="e.g. Kabir Sharma" required>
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
                <label for="semester">Semester:</label>
                <input type="text" id="semester" name="semester" value="Sem VI" required>
            </div>
            <div class="form-group">
                <label for="cgpa">CGPA:</label>
                <input type="number" id="cgpa" name="cgpa" step="0.01" min="0" max="10" placeholder="e.g. 8.85" required>
            </div>
            <div class="actions-row">
                <button class="btn" type="submit">Add Student</button>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/ex7_studentList.jsp?action=reset">Reset Sample List</a>
            </div>
        </form>
    </div>
</main>

</body>
</html>
