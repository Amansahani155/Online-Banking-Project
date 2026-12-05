<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Change Password" scope="request"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<%@ include file="/WEB-INF/jsp/common/sidebar-customer.jspf" %>

<div class="card">
    <div class="card-header">
        <h3>Update Account Password</h3>
    </div>
    <div class="card-body">
        <form action="${pageContext.request.contextPath}/customer/change-password" method="post" data-validate-password="true">
            <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">

            <div class="form-group">
                <label for="currentPassword">Current Password *</label>
                <input type="password" id="currentPassword" name="currentPassword" class="form-control"
                       required maxlength="72">
            </div>

            <div class="form-grid">
                <div class="form-group">
                    <label for="newPassword">New Password *</label>
                    <input type="password" id="newPassword" name="newPassword" class="form-control"
                           required minlength="8" maxlength="72">
                    <span class="form-hint">8-72 chars with uppercase, lowercase, and at least one digit.</span>
                </div>

                <div class="form-group">
                    <label for="confirmPassword">Confirm New Password *</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" class="form-control"
                           required minlength="8" maxlength="72">
                </div>
            </div>

            <button type="submit" class="btn btn-primary">Update Password</button>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/customer/profile">Back to Profile</a>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
