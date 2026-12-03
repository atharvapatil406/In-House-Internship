<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Exercise 10 - Student Marks Calculator (MVC)</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<main class="container">
    <div class="page-header">
        <div>
            <h1>Exercise 10: Student Marks Management (MVC)</h1>
            <p class="subtitle">Concepts: Model (<code>StudentMarks</code>), Controller (<code>MarksServlet</code> @ <code>/calculate</code>), View (<code>ex10_marks.jsp</code> &amp; <code>ex10_resultMarks.jsp</code>)</p>
        </div>
    </div>

    <div class="card">
        <h2>Enter Student Marks</h2>

        <c:if test="${not empty requestScope.error}">
            <div class="alert alert-error"><c:out value="${requestScope.error}" /></div>
        </c:if>

        <form action="${pageContext.request.contextPath}/calculate" method="post">
            <div class="form-group">
                <label for="name">Student Name:</label>
                <input type="text" id="name" name="name" placeholder="e.g. Ram"
                       value="<c:out value='${param.name}' />" required>
            </div>
            <div class="form-group">
                <label for="rollNo">Roll Number:</label>
                <input type="text" id="rollNo" name="rollNo" placeholder="e.g. 101"
                       value="<c:out value='${param.rollNo}' />">
            </div>
            <div class="form-group">
                <label for="m1">Subject 1 Marks (0 &ndash; 100):</label>
                <input type="number" id="m1" name="m1" min="0" max="100" placeholder="e.g. 80"
                       value="<c:out value='${param.m1}' />" required>
            </div>
            <div class="form-group">
                <label for="m2">Subject 2 Marks (0 &ndash; 100):</label>
                <input type="number" id="m2" name="m2" min="0" max="100" placeholder="e.g. 75"
                       value="<c:out value='${param.m2}' />" required>
            </div>
            <div class="form-group">
                <label for="m3">Subject 3 Marks (0 &ndash; 100):</label>
                <input type="number" id="m3" name="m3" min="0" max="100" placeholder="e.g. 85"
                       value="<c:out value='${param.m3}' />" required>
            </div>
            <button class="btn" type="submit">Calculate Result</button>
        </form>
    </div>

    <c:if test="${not empty sessionScope.marksHistory}">
        <div class="card">
            <h2>Recent Marks Records (Session)</h2>
            <table>
                <thead>
                    <tr>
                        <th>Roll No</th>
                        <th>Name</th>
                        <th>Sub 1</th>
                        <th>Sub 2</th>
                        <th>Sub 3</th>
                        <th>Total</th>
                        <th>%</th>
                        <th>Grade</th>
                        <th>Result</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="rec" items="${sessionScope.marksHistory}">
                        <tr>
                            <td><c:out value="${rec.rollNo}" /></td>
                            <td><c:out value="${rec.name}" /></td>
                            <td><c:out value="${rec.subject1}" /></td>
                            <td><c:out value="${rec.subject2}" /></td>
                            <td><c:out value="${rec.subject3}" /></td>
                            <td><strong><c:out value="${rec.total}" /> / 300</strong></td>
                            <td><c:out value="${rec.formattedPercentage}" />%</td>
                            <td><c:out value="${rec.grade}" /></td>
                            <td>
                                <span class="badge ${rec.result == 'PASS' ? 'badge-pass' : 'badge-fail'}">
                                    <c:out value="${rec.result}" />
                                </span>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
            <form action="${pageContext.request.contextPath}/calculate" method="post" class="actions-row">
                <input type="hidden" name="action" value="clearHistory">
                <button class="btn btn-danger" type="submit">Clear Session History</button>
            </form>
        </div>
    </c:if>
</main>

</body>
</html>
