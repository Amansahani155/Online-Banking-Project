<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Manage Bank Accounts" scope="request"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<%@ include file="/WEB-INF/jsp/common/sidebar-admin.jspf" %>

<div class="two-col-grid">
    <div class="card">
        <div class="card-header">
            <h3>Open Account for Customer</h3>
        </div>
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/admin/accounts" method="post">
                <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">
                <input type="hidden" name="action" value="create">

                <div class="form-grid">
                    <div class="form-group">
                        <label for="customerId">Customer</label>
                        <select id="customerId" name="customerId" class="form-control" required>
                            <option value="">-- Select Customer --</option>
                            <c:forEach var="cust" items="${customers}">
                                <option value="${cust.userId}">
                                    <c:out value="${cust.fullName}"/> (@<c:out value="${cust.username}"/>)
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="accountType">Account Type</label>
                        <select id="accountType" name="accountType" class="form-control" required>
                            <option value="CHECKING">CHECKING</option>
                            <option value="SAVINGS">SAVINGS</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="initialDeposit">Opening Deposit ($)</label>
                        <input type="number" id="initialDeposit" name="initialDeposit" class="form-control" step="0.01" min="0" value="0.00">
                    </div>
                </div>
                <button type="submit" class="btn btn-success">Open Customer Account</button>
            </form>
        </div>
    </div>

    <div class="card">
        <div class="card-header">
            <h3>Filter Accounts</h3>
        </div>
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/admin/accounts" method="get" class="filter-bar">
                <div class="form-group">
                    <label for="type">Type</label>
                    <select id="type" name="type" class="form-control">
                        <option value="ALL">All Types</option>
                        <option value="CHECKING" ${typeFilter eq 'CHECKING' ? 'selected' : ''}>CHECKING</option>
                        <option value="SAVINGS" ${typeFilter eq 'SAVINGS' ? 'selected' : ''}>SAVINGS</option>
                    </select>
                </div>
                <div class="form-group">
                    <label for="status">Status</label>
                    <select id="status" name="status" class="form-control">
                        <option value="ALL">All Statuses</option>
                        <option value="ACTIVE" ${statusFilter eq 'ACTIVE' ? 'selected' : ''}>ACTIVE</option>
                        <option value="FROZEN" ${statusFilter eq 'FROZEN' ? 'selected' : ''}>FROZEN</option>
                        <option value="CLOSED" ${statusFilter eq 'CLOSED' ? 'selected' : ''}>CLOSED</option>
                    </select>
                </div>
                <div class="form-group">
                    <label for="search">Search</label>
                    <input type="text" id="search" name="search" class="form-control" value="${fn:escapeXml(searchValue)}" placeholder="Account # or owner">
                </div>
                <div class="form-group">
                    <button type="submit" class="btn btn-primary">Filter</button>
                    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/accounts">Reset</a>
                </div>
            </form>
        </div>
    </div>
</div>

<div class="card">
    <div class="card-header">
        <h3>All Bank Accounts (${fn:length(accounts)})</h3>
    </div>
    <div class="table-responsive">
        <table class="data-table">
            <thead>
            <tr>
                <th>Account Number</th>
                <th>Owner</th>
                <th>Type</th>
                <th class="text-right">Balance</th>
                <th>Status</th>
                <th>Rate (%)</th>
                <th class="text-right">Update Status / Rate</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="acc" items="${accounts}">
                <tr>
                    <td><code><c:out value="${acc.accountNumber}"/></code></td>
                    <td><c:out value="${acc.ownerFullName}"/> (@<c:out value="${acc.ownerUsername}"/>)</td>
                    <td><span class="badge badge-info"><c:out value="${acc.accountType}"/></span></td>
                    <td class="text-right"><strong>$<fmt:formatNumber value="${acc.balance}" minFractionDigits="2" maxFractionDigits="2"/></strong></td>
                    <td>
                        <c:choose>
                            <c:when test="${acc.status eq 'ACTIVE'}"><span class="badge badge-success">ACTIVE</span></c:when>
                            <c:when test="${acc.status eq 'FROZEN'}"><span class="badge badge-warning">FROZEN</span></c:when>
                            <c:otherwise><span class="badge badge-danger"><c:out value="${acc.status}"/></span></c:otherwise>
                        </c:choose>
                    </td>
                    <td><fmt:formatNumber value="${acc.interestRate}" minFractionDigits="2" maxFractionDigits="2"/>%</td>
                    <td class="text-right">
                        <form action="${pageContext.request.contextPath}/admin/accounts" method="post" class="inline-form">
                            <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">
                            <input type="hidden" name="action" value="update">
                            <input type="hidden" name="accountId" value="${acc.accountId}">
                            <select name="status" class="form-control" style="width: auto;">
                                <option value="ACTIVE" ${acc.status eq 'ACTIVE' ? 'selected' : ''}>ACTIVE</option>
                                <option value="FROZEN" ${acc.status eq 'FROZEN' ? 'selected' : ''}>FROZEN</option>
                                <option value="CLOSED" ${acc.status eq 'CLOSED' ? 'selected' : ''}>CLOSED</option>
                            </select>
                            <input type="number" name="interestRate" class="form-control" style="width: 85px;"
                                   step="0.01" min="0" max="25" value="${acc.interestRate}">
                            <button type="submit" class="btn btn-sm btn-primary">Save</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty accounts}">
                <tr><td colspan="7" class="empty-state">No accounts matched your criteria.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
