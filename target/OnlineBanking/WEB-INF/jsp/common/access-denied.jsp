<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Access Denied - <c:out value="${bankName}" default="Apex Trust Bank"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body class="auth-page">
<div class="auth-card">
    <div class="brand-header">
        <span class="brand-logo">403</span>
        <div>
            <h1 class="brand-title"><c:out value="${errorTitle}" default="Access Denied (403)"/></h1>
            <p class="brand-subtitle">Security Policy Enforcement</p>
        </div>
    </div>

    <div class="alert alert-error">
        <c:out value="${errorMessage}" default="You do not have authorization to view this resource or perform this action."/>
    </div>

    <a class="btn btn-primary btn-block" href="${pageContext.request.contextPath}/">Return to Portal</a>
</div>
</body>
</html>
