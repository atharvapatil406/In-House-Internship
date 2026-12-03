<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="my" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="myapi" uri="/WEB-INF/tlds/mytags.tld" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Exercise 8 - Custom Tags</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<main class="container">
    <div class="page-header">
        <div>
            <h1>Exercise 8: Custom Tags for College Information</h1>
            <p class="subtitle">Concepts: JSP Tag File (<code>WEB-INF/tags/welcome.tag</code>) &amp; <code>SimpleTagSupport</code> Java Handler (<code>HelloTag</code>)</p>
        </div>
    </div>

    <div class="card">
        <h2>1. Custom Tag Using a JSP Tag File (<code>&lt;my:welcome /&gt;</code>)</h2>
        <p>Defined in <code>/WEB-INF/tags/welcome.tag</code> and imported with <code>&lt;%@ taglib prefix="my" tagdir="/WEB-INF/tags" %&gt;</code>:</p>
        <my:welcome />
    </div>

    <div class="card">
        <h2>2. Custom Tag Using Java Tag Extension API (<code>&lt;myapi:hello /&gt;</code>)</h2>
        <p>Implemented by <code>com.tcet.HelloTag</code> extending <code>SimpleTagSupport</code>, mapped in <code>/WEB-INF/tlds/mytags.tld</code>:</p>
        <myapi:hello />
    </div>

    <div class="card">
        <h2>Tag Extension API Summary</h2>
        <table>
            <thead>
                <tr><th>Type</th><th>Purpose</th></tr>
            </thead>
            <tbody>
                <tr><td><code>SimpleTag</code></td><td>Interface for simple tag handlers.</td></tr>
                <tr><td><code>SimpleTagSupport</code></td><td>Convenient base class implementing <code>SimpleTag</code>.</td></tr>
                <tr><td><code>JspContext</code></td><td>Provides access to JSP context and attributes.</td></tr>
                <tr><td><code>JspWriter</code></td><td>Writes output to the JSP response.</td></tr>
            </tbody>
        </table>
    </div>
</main>

</body>
</html>
