<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Exercise 6 - JSTL Conditional Result</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<main class="container">
    <div class="page-header">
        <div>
            <h1>Exercise 6: Student Result Using JSTL Conditionals</h1>
            <p class="subtitle">Concepts: JSTL <code>&lt;c:if&gt;</code>, <code>&lt;c:choose&gt;</code>, <code>&lt;c:when&gt;</code>, and <code>&lt;c:otherwise&gt;</code> (Section 7.3&ndash;7.4)</p>
        </div>
    </div>

    <c:set var="studentName" value="${not empty param.name ? param.name : 'Ram Shah'}" />
    <c:catch var="parseErr">
        <c:set var="rawMarks" value="${not empty param.marks ? param.marks : 75}" />
        <c:set var="marks" value="${rawMarks + 0}" />
    </c:catch>

    <div class="card">
        <h2>Evaluate Marks</h2>
        <form action="${pageContext.request.contextPath}/ex6_jstlResult.jsp" method="get">
            <div class="form-group">
                <label for="name">Student Name:</label>
                <input type="text" id="name" name="name" value="<c:out value='${studentName}' />" required>
            </div>
            <div class="form-group">
                <label for="marks">Marks (0 &ndash; 100):</label>
                <input type="number" id="marks" name="marks" min="0" max="100"
                       value="<c:out value='${empty parseErr ? marks : 75}' />" required>
            </div>
            <button class="btn" type="submit">Check Result</button>
        </form>
    </div>

    <div class="card">
        <h2>Evaluation Output</h2>
        <c:choose>
            <c:when test="${not empty parseErr or marks < 0 or marks > 100}">
                <div class="alert alert-error">Please enter valid numeric marks between 0 and 100.</div>
            </c:when>
            <c:otherwise>
                <table>
                    <tbody>
                        <tr>
                            <th>Student Name</th>
                            <td><c:out value="${studentName}" /></td>
                        </tr>
                        <tr>
                            <th>Marks Obtained</th>
                            <td><c:out value="${marks}" /> / 100</td>
                        </tr>
                        <tr>
                            <th><code>&lt;c:if&gt;</code> Status</th>
                            <td>
                                <c:if test="${marks >= 40}">
                                    <span class="badge badge-pass">PASS</span>
                                </c:if>
                                <c:if test="${marks < 40}">
                                    <span class="badge badge-fail">FAIL</span>
                                </c:if>
                            </td>
                        </tr>
                        <tr>
                            <th><code>&lt;c:choose&gt;</code> Classification</th>
                            <td>
                                <c:choose>
                                    <c:when test="${marks >= 75}">
                                        <span class="badge badge-distinction">Distinction</span>
                                    </c:when>
                                    <c:when test="${marks >= 40}">
                                        <span class="badge badge-pass">Pass</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-fail">Fail</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>
</main>

</body>
</html>
