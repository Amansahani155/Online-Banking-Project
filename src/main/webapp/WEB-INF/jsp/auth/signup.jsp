<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Register - <c:out value="${bankName}" default="Apex Trust Bank"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body class="auth-page">
<div class="auth-card auth-card--wide">
    <div class="brand-header">
        <span class="brand-logo">AB</span>
        <div>
            <h1 class="brand-title">Open Your Customer Profile</h1>
            <p class="brand-subtitle"><c:out value="${bankName}" default="Apex Trust Bank"/> &bull; Instant Checking Account</p>
        </div>
    </div>

    <c:if test="${not empty errorMessage}">
        <div class="alert alert-error"><c:out value="${errorMessage}"/></div>
    </c:if>

    <c:choose>
        <c:when test="${registrationOpen eq false}">
            <div class="alert alert-info">
                Public customer registration is currently disabled by the administrator.
            </div>
        </c:when>
        <c:otherwise>
            <form action="${pageContext.request.contextPath}/signup" method="post" data-validate-password="true">
                <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">

                <div class="form-grid">
                    <div class="form-group">
                        <label for="username">Username *</label>
                        <input type="text" id="username" name="username" class="form-control"
                               value="${fn:escapeXml(usernameValue)}" required minlength="3" maxlength="50"
                               placeholder="e.g., john.doe">
                        <span class="form-hint">3-50 chars: letters, digits, ., _, -</span>
                    </div>
                    <div class="form-group">
                        <label for="fullName">Full Name *</label>
                        <input type="text" id="fullName" name="fullName" class="form-control"
                               value="${fn:escapeXml(fullNameValue)}" required minlength="2" maxlength="100"
                               placeholder="John Doe">
                    </div>
                </div>

                <div class="form-grid">
                    <div class="form-group">
                        <label for="email">Email Address *</label>
                        <input type="email" id="email" name="email" class="form-control"
                               value="${fn:escapeXml(emailValue)}" required maxlength="120"
                               placeholder="john@example.com">
                    </div>
                    <div class="form-group">
                        <label for="phone">Phone Number</label>
                        <input type="text" id="phone" name="phone" class="form-control"
                               value="${fn:escapeXml(phoneValue)}" maxlength="20"
                               placeholder="+1-555-0199">
                    </div>
                </div>

                <div class="form-group">
                    <label for="address">Mailing Address</label>
                    <input type="text" id="address" name="address" class="form-control"
                           value="${fn:escapeXml(addressValue)}" maxlength="255"
                           placeholder="123 Main Street, City, State">
                </div>

                <div class="form-grid">
                    <div class="form-group">
                        <label for="password">Password *</label>
                        <input type="password" id="password" name="password" class="form-control"
                               required minlength="8" maxlength="72">
                        <span class="form-hint">Min 8 chars with upper, lower &amp; digit</span>
                    </div>
                    <div class="form-group">
                        <label for="confirmPassword">Confirm Password *</label>
                        <input type="password" id="confirmPassword" name="confirmPassword" class="form-control"
                               required minlength="8" maxlength="72">
                    </div>
                </div>

                <button type="submit" class="btn btn-primary btn-block">Create Account</button>
            </form>
        </c:otherwise>
    </c:choose>

    <div class="auth-footer">
        Already registered? <a href="${pageContext.request.contextPath}/login">Return to Sign In</a>
    </div>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
