<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Manage Users" scope="request"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<%@ include file="/WEB-INF/jsp/common/sidebar-admin.jspf" %>

<div class="two-col-grid">
    <div class="card">
        <div class="card-header">
            <h3>
                <c:choose>
                    <c:when test="${not empty editUser}">Edit User: <c:out value="${editUser.username}"/></c:when>
                    <c:otherwise>Create Customer / User</c:otherwise>
                </c:choose>
            </h3>
            <c:if test="${not empty editUser}">
                <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/admin/users">Cancel Edit</a>
            </c:if>
        </div>
        <div class="card-body">
            <c:choose>
                <c:when test="${not empty editUser}">
                    <form action="${pageContext.request.contextPath}/admin/users" method="post">
                        <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="userId" value="${editUser.userId}">

                        <div class="form-grid">
                            <div class="form-group">
                                <label for="editFullName">Full Name *</label>
                                <input type="text" id="editFullName" name="fullName" class="form-control"
                                       value="${fn:escapeXml(editUser.fullName)}" required maxlength="100">
                            </div>
                            <div class="form-group">
                                <label for="editEmail">Email *</label>
                                <input type="email" id="editEmail" name="email" class="form-control"
                                       value="${fn:escapeXml(editUser.email)}" required maxlength="120">
                            </div>
                        </div>

                        <div class="form-grid">
                            <div class="form-group">
                                <label for="editPhone">Phone</label>
                                <input type="text" id="editPhone" name="phone" class="form-control"
                                       value="${fn:escapeXml(editUser.phone)}" maxlength="20">
                            </div>
                            <div class="form-group">
                                <label for="editRole">Role</label>
                                <select id="editRole" name="role" class="form-control">
                                    <option value="CUSTOMER" ${editUser.role eq 'CUSTOMER' ? 'selected' : ''}>CUSTOMER</option>
                                    <option value="ADMIN" ${editUser.role eq 'ADMIN' ? 'selected' : ''}>ADMIN</option>
                                </select>
                            </div>
                        </div>

                        <div class="form-grid">
                            <div class="form-group">
                                <label for="editStatus">Status</label>
                                <select id="editStatus" name="status" class="form-control">
                                    <option value="ACTIVE" ${editUser.status eq 'ACTIVE' ? 'selected' : ''}>ACTIVE</option>
                                    <option value="LOCKED" ${editUser.status eq 'LOCKED' ? 'selected' : ''}>LOCKED</option>
                                    <option value="INACTIVE" ${editUser.status eq 'INACTIVE' ? 'selected' : ''}>INACTIVE</option>
                                </select>
                            </div>
                            <div class="form-group">
                                <label for="editAddress">Address</label>
                                <input type="text" id="editAddress" name="address" class="form-control"
                                       value="${fn:escapeXml(editUser.address)}" maxlength="255">
                            </div>
                        </div>

                        <button type="submit" class="btn btn-primary">Save User Updates</button>
                    </form>
                </c:when>
                <c:otherwise>
                    <form action="${pageContext.request.contextPath}/admin/users" method="post">
                        <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">
                        <input type="hidden" name="action" value="create">

                        <div class="form-grid">
                            <div class="form-group">
                                <label for="username">Username *</label>
                                <input type="text" id="username" name="username" class="form-control" required minlength="3" maxlength="50">
                            </div>
                            <div class="form-group">
                                <label for="fullName">Full Name *</label>
                                <input type="text" id="fullName" name="fullName" class="form-control" required maxlength="100">
                            </div>
                        </div>

                        <div class="form-grid">
                            <div class="form-group">
                                <label for="email">Email *</label>
                                <input type="email" id="email" name="email" class="form-control" required maxlength="120">
                            </div>
                            <div class="form-group">
                                <label for="password">Initial Password *</label>
                                <input type="password" id="password" name="password" class="form-control" required minlength="8" maxlength="72">
                                <span class="form-hint">Min 8 chars, upper + lower + digit</span>
                            </div>
                        </div>

                        <div class="form-grid">
                            <div class="form-group">
                                <label for="phone">Phone</label>
                                <input type="text" id="phone" name="phone" class="form-control" maxlength="20">
                            </div>
                            <div class="form-group">
                                <label for="role">Role</label>
                                <select id="role" name="role" class="form-control">
                                    <option value="CUSTOMER">CUSTOMER</option>
                                    <option value="ADMIN">ADMIN</option>
                                </select>
                            </div>
                        </div>

                        <div class="form-grid">
                            <div class="form-group">
                                <label for="initialAccountType">Initial Account (Customers)</label>
                                <select id="initialAccountType" name="initialAccountType" class="form-control">
                                    <option value="CHECKING">Checking Account</option>
                                    <option value="SAVINGS">Savings Account</option>
                                </select>
                            </div>
                            <div class="form-group">
                                <label for="initialDeposit">Opening Deposit ($)</label>
                                <input type="number" id="initialDeposit" name="initialDeposit" class="form-control" step="0.01" min="0" value="0.00">
                            </div>
                        </div>

                        <div class="form-group">
                            <label for="address">Address</label>
                            <input type="text" id="address" name="address" class="form-control" maxlength="255">
                        </div>

                        <button type="submit" class="btn btn-success">Create User</button>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="card">
        <div class="card-header">
            <h3>Search Users</h3>
        </div>
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/admin/users" method="get" class="filter-bar">
                <div class="form-group">
                    <label for="roleFilter">Role</label>
                    <select id="roleFilter" name="role" class="form-control">
                        <option value="ALL">All Roles</option>
                        <option value="CUSTOMER" ${roleFilter eq 'CUSTOMER' ? 'selected' : ''}>Customer</option>
                        <option value="ADMIN" ${roleFilter eq 'ADMIN' ? 'selected' : ''}>Admin</option>
                    </select>
                </div>
                <div class="form-group">
                    <label for="search">Name, Username or Email</label>
                    <input type="text" id="search" name="search" class="form-control" value="${fn:escapeXml(searchValue)}" placeholder="Search...">
                </div>
                <div class="form-group">
                    <button type="submit" class="btn btn-primary">Filter</button>
                    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/users">Reset</a>
                </div>
            </form>
        </div>
    </div>
</div>

<div class="card">
    <div class="card-header">
        <h3>Registered Users (${fn:length(users)})</h3>
    </div>
    <div class="table-responsive">
        <table class="data-table">
            <thead>
            <tr>
                <th>Username</th>
                <th>Full Name</th>
                <th>Email &amp; Phone</th>
                <th>Role</th>
                <th>Status</th>
                <th>Joined</th>
                <th class="text-right">Actions</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="u" items="${users}">
                <tr>
                    <td><strong><c:out value="${u.username}"/></strong></td>
                    <td><c:out value="${u.fullName}"/></td>
                    <td>
                        <c:out value="${u.email}"/><br>
                        <small><c:out value="${u.phone}" default="No phone"/></small>
                    </td>
                    <td><span class="badge ${u.role eq 'ADMIN' ? 'badge-info' : 'badge-neutral'}"><c:out value="${u.role}"/></span></td>
                    <td>
                        <c:choose>
                            <c:when test="${u.status eq 'ACTIVE'}"><span class="badge badge-success">ACTIVE</span></c:when>
                            <c:when test="${u.status eq 'LOCKED'}"><span class="badge badge-warning">LOCKED</span></c:when>
                            <c:otherwise><span class="badge badge-danger"><c:out value="${u.status}"/></span></c:otherwise>
                        </c:choose>
                    </td>
                    <td><fmt:formatDate value="${u.createdAt}" pattern="yyyy-MM-dd"/></td>
                    <td class="text-right">
                        <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/admin/users?editId=${u.userId}">Edit</a>
                        <c:if test="${u.userId ne sessionScope.userId}">
                            <form action="${pageContext.request.contextPath}/admin/users" method="post" class="inline-form"
                                  data-confirm="Delete user '${fn:escapeXml(u.username)}' and all associated accounts?">
                                <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="userId" value="${u.userId}">
                                <button type="submit" class="btn btn-sm btn-danger">Delete</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty users}">
                <tr><td colspan="7" class="empty-state">No users found.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
