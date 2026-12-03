<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Exercise 10 - Student Marks Result</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<main class="container">
    <div class="page-header">
        <div>
            <h1>Exercise 10: Student Result (MVC View)</h1>
            <p class="subtitle">Model: <code>StudentMarks</code> &bull; Controller: <code>MarksServlet</code> &bull; View: <code>ex10_resultMarks.jsp</code></p>
        </div>
    </div>

    <div class="card">
        <c:choose>
            <c:when test="${not empty requestScope.studentMarks}">
                <h2>Marksheet Summary</h2>
                <table>
                    <tbody>
                        <tr>
                            <th>Student Name</th>
                            <td><strong><c:out value="${requestScope.studentMarks.name}" /></strong></td>
                        </tr>
                        <tr>
                            <th>Roll Number</th>
                            <td><c:out value="${requestScope.studentMarks.rollNo}" /></td>
                        </tr>
                        <tr>
                            <th>Subject 1</th>
                            <td><c:out value="${requestScope.studentMarks.subject1}" /> / 100</td>
                        </tr>
                        <tr>
                            <th>Subject 2</th>
                            <td><c:out value="${requestScope.studentMarks.subject2}" /> / 100</td>
                        </tr>
                        <tr>
                            <th>Subject 3</th>
                            <td><c:out value="${requestScope.studentMarks.subject3}" /> / 100</td>
                        </tr>
                        <tr>
                            <th>Total Marks</th>
                            <td><strong><c:out value="${requestScope.studentMarks.total}" /> / 300</strong></td>
                        </tr>
                        <tr>
                            <th>Percentage</th>
                            <td><strong><c:out value="${requestScope.studentMarks.formattedPercentage}" />%</strong></td>
                        </tr>
                        <tr>
                            <th>Grade</th>
                            <td><c:out value="${requestScope.studentMarks.grade}" /></td>
                        </tr>
                        <tr>
                            <th>Final Result</th>
                            <td>
                                <c:choose>
                                    <c:when test="${requestScope.studentMarks.result == 'PASS'}">
                                        <span class="badge badge-pass">PASS</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-fail">FAIL</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </c:when>
            <c:otherwise>
                <div class="alert alert-error">
                    No marks data found. Please submit the marks form first.
                </div>
            </c:otherwise>
        </c:choose>

        <div class="actions-row">
            <a class="btn" href="${pageContext.request.contextPath}/ex10_marks.jsp">Calculate Another Result</a>
        </div>
    </div>

    <c:if test="${not empty sessionScope.marksHistory}">
        <div class="card">
            <h2>All Evaluated Students (Session)</h2>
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
                            <td><strong><c:out value="${rec.total}" /></strong></td>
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
        </div>
    </c:if>
</main>

</body>
</html>
