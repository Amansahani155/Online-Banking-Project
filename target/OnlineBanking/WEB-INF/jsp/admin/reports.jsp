<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Transaction Reports &amp; Statistics" scope="request"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<%@ include file="/WEB-INF/jsp/common/sidebar-admin.jspf" %>

<div class="stats-grid">
    <div class="stat-card">
        <div class="stat-label">Checking Holdings</div>
        <div class="stat-value">$<fmt:formatNumber value="${stats.totalCheckingBalance}" minFractionDigits="2" maxFractionDigits="2"/></div>
        <div class="stat-sub">Total across all checking accounts</div>
    </div>
    <div class="stat-card stat-card--emerald">
        <div class="stat-label">Savings Holdings</div>
        <div class="stat-value">$<fmt:formatNumber value="${stats.totalSavingsBalance}" minFractionDigits="2" maxFractionDigits="2"/></div>
        <div class="stat-sub">Total across all savings accounts</div>
    </div>
    <div class="stat-card stat-card--navy">
        <div class="stat-label">Cumulative Deposits</div>
        <div class="stat-value">$<fmt:formatNumber value="${stats.totalDepositVolume}" minFractionDigits="2" maxFractionDigits="2"/></div>
        <div class="stat-sub">Includes opening deposits</div>
    </div>
    <div class="stat-card stat-card--amber">
        <div class="stat-label">Cumulative Withdrawals</div>
        <div class="stat-value">$<fmt:formatNumber value="${stats.totalWithdrawalVolume}" minFractionDigits="2" maxFractionDigits="2"/></div>
        <div class="stat-sub">Transfer volume: $<fmt:formatNumber value="${stats.totalTransferVolume}" minFractionDigits="2" maxFractionDigits="2"/></div>
    </div>
</div>

<div class="card">
    <div class="card-header">
        <h3>Transaction Volume Breakdown by Type</h3>
    </div>
    <div class="table-responsive">
        <table class="data-table">
            <thead>
            <tr>
                <th>Transaction Type</th>
                <th class="text-right">Transaction Count</th>
                <th class="text-right">Total Volume ($)</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="entry" items="${stats.transactionCountsByType}">
                <tr>
                    <td><span class="badge badge-info"><c:out value="${entry.key}"/></span></td>
                    <td class="text-right"><c:out value="${entry.value}"/></td>
                    <td class="text-right"><strong>$<fmt:formatNumber value="${stats.transactionVolumesByType[entry.key]}" minFractionDigits="2" maxFractionDigits="2"/></strong></td>
                </tr>
            </c:forEach>
            <c:if test="${empty stats.transactionCountsByType}">
                <tr><td colspan="3" class="empty-state">No transaction data available for reporting.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
