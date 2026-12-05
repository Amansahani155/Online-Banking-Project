<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Customer Dashboard" scope="request"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<%@ include file="/WEB-INF/jsp/common/sidebar-customer.jspf" %>

<div class="stats-grid">
    <div class="stat-card">
        <div class="stat-label">Total Portfolio Balance</div>
        <div class="stat-value">$<fmt:formatNumber value="${totalBalance}" type="number" minFractionDigits="2" maxFractionDigits="2"/></div>
        <div class="stat-sub">${fn:length(accounts)} total account(s)</div>
    </div>
    <div class="stat-card stat-card--emerald">
        <div class="stat-label">Checking Balance</div>
        <div class="stat-value">$<fmt:formatNumber value="${checkingTotal}" type="number" minFractionDigits="2" maxFractionDigits="2"/></div>
        <div class="stat-sub">Available for daily transactions</div>
    </div>
    <div class="stat-card stat-card--navy">
        <div class="stat-label">Savings Balance</div>
        <div class="stat-value">$<fmt:formatNumber value="${savingsTotal}" type="number" minFractionDigits="2" maxFractionDigits="2"/></div>
        <div class="stat-sub">Interest-bearing reserves</div>
    </div>
</div>

<div class="quick-actions">
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/customer/deposit">+ Deposit Funds</a>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/customer/withdraw">Withdraw Funds</a>
    <a class="btn btn-success" href="${pageContext.request.contextPath}/customer/transfer">Transfer Money</a>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/customer/accounts">Open New Account</a>
</div>

<div class="card">
    <div class="card-header">
        <h3>My Bank Accounts</h3>
        <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/customer/accounts">Manage Accounts</a>
    </div>
    <div class="table-responsive">
        <table class="data-table">
            <thead>
            <tr>
                <th>Account Number</th>
                <th>Type</th>
                <th>Interest Rate</th>
                <th>Status</th>
                <th class="text-right">Balance</th>
                <th class="text-right">Quick Actions</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="acc" items="${accounts}">
                <tr>
                    <td><code><c:out value="${acc.accountNumber}"/></code></td>
                    <td><span class="badge badge-info"><c:out value="${acc.accountType}"/></span></td>
                    <td><fmt:formatNumber value="${acc.interestRate}" minFractionDigits="2" maxFractionDigits="2"/>%</td>
                    <td>
                        <c:choose>
                            <c:when test="${acc.status eq 'ACTIVE'}"><span class="badge badge-success">ACTIVE</span></c:when>
                            <c:when test="${acc.status eq 'FROZEN'}"><span class="badge badge-warning">FROZEN</span></c:when>
                            <c:otherwise><span class="badge badge-danger"><c:out value="${acc.status}"/></span></c:otherwise>
                        </c:choose>
                    </td>
                    <td class="text-right"><strong>$<fmt:formatNumber value="${acc.balance}" minFractionDigits="2" maxFractionDigits="2"/></strong></td>
                    <td class="text-right">
                        <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/customer/deposit?accountId=${acc.accountId}">Deposit</a>
                        <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/customer/withdraw?accountId=${acc.accountId}">Withdraw</a>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty accounts}">
                <tr><td colspan="6" class="empty-state">No accounts found. Open a Checking or Savings account to begin.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<div class="card">
    <div class="card-header">
        <h3>Recent Transactions</h3>
        <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/customer/transactions">View All History</a>
    </div>
    <div class="table-responsive">
        <table class="data-table">
            <thead>
            <tr>
                <th>Reference</th>
                <th>Date &amp; Time</th>
                <th>Type</th>
                <th>From / To</th>
                <th>Description</th>
                <th class="text-right">Amount</th>
                <th class="text-right">Balance After</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="tx" items="${recentTransactions}">
                <tr>
                    <td><code><c:out value="${tx.transactionNumber}"/></code></td>
                    <td><fmt:formatDate value="${tx.createdAt}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                    <td><span class="badge badge-neutral"><c:out value="${tx.transactionType}"/></span></td>
                    <td>
                        <c:if test="${not empty tx.fromAccountNumber}">From: <c:out value="${tx.fromAccountNumber}"/><br></c:if>
                        <c:if test="${not empty tx.toAccountNumber}">To: <c:out value="${tx.toAccountNumber}"/></c:if>
                    </td>
                    <td><c:out value="${tx.description}"/></td>
                    <td class="text-right">
                        <c:choose>
                            <c:when test="${tx.transactionType eq 'WITHDRAWAL' or tx.transactionType eq 'TRANSFER_OUT'}">
                                <span class="amount-debit">-$<fmt:formatNumber value="${tx.amount}" minFractionDigits="2" maxFractionDigits="2"/></span>
                            </c:when>
                            <c:otherwise>
                                <span class="amount-credit">+$<fmt:formatNumber value="${tx.amount}" minFractionDigits="2" maxFractionDigits="2"/></span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td class="text-right">$<fmt:formatNumber value="${tx.balanceAfter}" minFractionDigits="2" maxFractionDigits="2"/></td>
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
