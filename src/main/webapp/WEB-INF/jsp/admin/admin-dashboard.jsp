<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Admin Dashboard" scope="request"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<%@ include file="/WEB-INF/jsp/common/sidebar-admin.jspf" %>

<div class="stats-grid">
    <div class="stat-card">
        <div class="stat-label">Registered Customers</div>
        <div class="stat-value"><c:out value="${stats.totalCustomers}"/></div>
        <div class="stat-sub"><c:out value="${stats.activeCustomers}"/> active customer(s)</div>
    </div>
    <div class="stat-card stat-card--emerald">
        <div class="stat-label">Total Deposits Held</div>
        <div class="stat-value">$<fmt:formatNumber value="${stats.totalBalance}" minFractionDigits="2" maxFractionDigits="2"/></div>
        <div class="stat-sub"><c:out value="${stats.activeAccounts}"/> active / <c:out value="${stats.totalAccounts}"/> total accounts</div>
    </div>
    <div class="stat-card stat-card--navy">
        <div class="stat-label">Total Transactions</div>
        <div class="stat-value"><c:out value="${stats.totalTransactions}"/></div>
        <div class="stat-sub">Transfer vol: $<fmt:formatNumber value="${stats.totalTransferVolume}" minFractionDigits="2" maxFractionDigits="2"/></div>
    </div>
    <div class="stat-card stat-card--amber">
        <div class="stat-label">Deposit vs Withdrawal</div>
        <div class="stat-value">$<fmt:formatNumber value="${stats.totalDepositVolume}" minFractionDigits="2" maxFractionDigits="2"/></div>
        <div class="stat-sub">Withdrawals: $<fmt:formatNumber value="${stats.totalWithdrawalVolume}" minFractionDigits="2" maxFractionDigits="2"/></div>
    </div>
</div>

<div class="quick-actions">
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/users">Manage Customers &amp; Users</a>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/accounts">View All Accounts</a>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/transactions">Monitor Transactions</a>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/reports">Transaction Reports</a>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/settings">System Settings</a>
</div>

<div class="card">
    <div class="card-header">
        <h3>Latest System Transactions</h3>
        <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/admin/transactions">Search All Transactions</a>
    </div>
    <div class="table-responsive">
        <table class="data-table">
            <thead>
            <tr>
                <th>Reference</th>
                <th>Customer</th>
                <th>Type</th>
                <th>From / To</th>
                <th>Description</th>
                <th class="text-right">Amount</th>
                <th>Date</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="tx" items="${recentTransactions}">
                <tr>
                    <td><code><c:out value="${tx.transactionNumber}"/></code></td>
                    <td><c:out value="${tx.customerName}"/> (<c:out value="${tx.username}"/>)</td>
                    <td><span class="badge badge-neutral"><c:out value="${tx.transactionType}"/></span></td>
                    <td>
                        <c:if test="${not empty tx.fromAccountNumber}">From: <c:out value="${tx.fromAccountNumber}"/><br></c:if>
                        <c:if test="${not empty tx.toAccountNumber}">To: <c:out value="${tx.toAccountNumber}"/></c:if>
                    </td>
                    <td><c:out value="${tx.description}"/></td>
                    <td class="text-right"><strong>$<fmt:formatNumber value="${tx.amount}" minFractionDigits="2" maxFractionDigits="2"/></strong></td>
                    <td><fmt:formatDate value="${tx.createdAt}" pattern="yyyy-MM-dd HH:mm"/></td>
                </tr>
            </c:forEach>
            <c:if test="${empty recentTransactions}">
                <tr><td colspan="7" class="empty-state">No transactions recorded yet.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
