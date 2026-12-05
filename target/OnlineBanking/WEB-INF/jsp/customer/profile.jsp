<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="My Profile" scope="request"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<%@ include file="/WEB-INF/jsp/common/sidebar-customer.jspf" %>

<div class="card">
    <div class="card-header">
        <h3>Profile Information</h3>
        <span class="badge badge-success"><c:out value="${profileUser.status}"/></span>
    </div>
    <div class="card-body">
        <form action="${pageContext.request.contextPath}/customer/profile" method="post">
            <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">

            <div class="form-grid">
                <div class="form-group">
                    <label>Username</label>
                    <input type="text" class="form-control" value="${fn:escapeXml(profileUser.username)}" disabled>
                    <span class="form-hint">Usernames cannot be changed.</span>
                </div>

                <div class="form-group">
                    <label for="fullName">Full Name *</label>
                    <input type="text" id="fullName" name="fullName" class="form-control"
                           value="${fn:escapeXml(profileUser.fullName)}" required minlength="2" maxlength="100">
                </div>
            </div>

            <div class="form-grid">
                <div class="form-group">
                    <label for="email">Email Address *</label>
                    <input type="email" id="email" name="email" class="form-control"
                           value="${fn:escapeXml(profileUser.email)}" required maxlength="120">
                </div>

                <div class="form-group">
                    <label for="phone">Phone Number</label>
                    <input type="text" id="phone" name="phone" class="form-control"
                           value="${fn:escapeXml(profileUser.phone)}" maxlength="20">
                </div>
            </div>

            <div class="form-group">
                <label for="address">Mailing Address</label>
                <input type="text" id="address" name="address" class="form-control"
                       value="${fn:escapeXml(profileUser.address)}" maxlength="255">
            </div>

            <button type="submit" class="btn btn-primary">Save Profile Changes</button>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/customer/change-password">Change Password</a>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
