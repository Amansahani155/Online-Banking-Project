<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign In - <c:out value="${bankName}" default="Apex Trust Bank"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body class="auth-page">
<div class="auth-card">
    <div class="brand-header">
        <span class="brand-logo">AB</span>
        <div>
            <h1 class="brand-title"><c:out value="${bankName}" default="Apex Trust Bank"/></h1>
            <p class="brand-subtitle">Secure Online Banking Portal</p>
        </div>
    </div>

    <c:if test="${not empty successMessage}">
        <div class="alert alert-success"><c:out value="${successMessage}"/></div>
    </c:if>
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-error"><c:out value="${errorMessage}"/></div>
    </c:if>

    <form action="${pageContext.request.contextPath}/login" method="post">
        <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">

        <div class="form-group">
            <label for="username">Username</label>
            <input type="text" id="username" name="username" class="form-control"
                   value="${fn:escapeXml(usernameValue)}" required autofocus maxlength="50"
                   placeholder="Enter your username">
        </div>

        <div class="form-group">
            <label for="password">Password</label>
            <input type="password" id="password" name="password" class="form-control"
                   required maxlength="72" placeholder="Enter your password">
        </div>

        <button type="submit" class="btn btn-primary btn-block">Sign In</button>
    </form>

    <div class="auth-footer">
        New customer? <a href="${pageContext.request.contextPath}/signup">Create an online banking account</a>
    </div>

    <div class="demo-box">
        <strong>Local Demo Accounts:</strong><br>
        Customer: <code>alice</code> / <code>Bank@1234</code> (or <code>bob</code>)<br>
        Administrator: <code>admin</code> / <code>Admin@1234</code>
    </div>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
