<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Error - <c:out value="${bankName}" default="Apex Trust Bank"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body class="auth-page">
<div class="auth-card">
    <div class="brand-header">
        <span class="brand-logo">!</span>
        <div>
            <h1 class="brand-title">Something Went Wrong</h1>
            <p class="brand-subtitle">
                Status Code: <c:out value="${requestScope['jakarta.servlet.error.status_code']}" default="500"/>
            </p>
        </div>
    </div>

    <div class="alert alert-error">
        <c:choose>
            <c:when test="${requestScope['jakarta.servlet.error.status_code'] == 404}">
                The requested page could not be found. Please check the URL or return to your dashboard.
            </c:when>
            <c:otherwise>
                An unexpected error occurred while processing your request. No funds were modified.
            </c:otherwise>
        </c:choose>
    </div>

    <a class="btn btn-primary btn-block" href="${pageContext.request.contextPath}/">Return to Home</a>
</div>
</body>
</html>
