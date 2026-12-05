<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Monitor Transactions" scope="request"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<%@ include file="/WEB-INF/jsp/common/sidebar-admin.jspf" %>

<div class="card">
    <div class="card-header">
        <h3>Global Transaction Search &amp; Filter</h3>
    </div>
    <div class="card-body">
        <form action="${pageContext.request.contextPath}/admin/transactions" method="get" class="filter-bar">
            <div class="form-group">
                <label for="type">Type</label>
                <select id="type" name="type" class="form-control">
                    <option value="">All Types</option>
                    <option value="OPENING_DEPOSIT" ${selectedType eq 'OPENING_DEPOSIT' ? 'selected' : ''}>Opening Deposit</option>
                    <option value="DEPOSIT" ${selectedType eq 'DEPOSIT' ? 'selected' : ''}>Deposit</option>
                    <option value="WITHDRAWAL" ${selectedType eq 'WITHDRAWAL' ? 'selected' : ''}>Withdrawal</option>
                    <option value="TRANSFER_OUT" ${selectedType eq 'TRANSFER_OUT' ? 'selected' : ''}>Transfer Out</option>
                    <option value="TRANSFER_IN" ${selectedType eq 'TRANSFER_IN' ? 'selected' : ''}>Transfer In</option>
                </select>
            </div>
            <div class="form-group">
                <label for="username">Username</label>
                <input type="text" id="username" name="username" class="form-control" value="${fn:escapeXml(usernameFilter)}" placeholder="e.g., alice">
            </div>
            <div class="form-group">
                <label for="accountNumber">Account #</label>
                <input type="text" id="accountNumber" name="accountNumber" class="form-control" value="${fn:escapeXml(accountNumberFilter)}" placeholder="CHK-...">
            </div>
            <div class="form-group">
                <label for="startDate">From Date</label>
                <input type="date" id="startDate" name="startDate" class="form-control" value="${fn:escapeXml(startDate)}">
            </div>
            <div class="form-group">
                <label for="endDate">To Date</label>
                <input type="date" id="endDate" name="endDate" class="form-control" value="${fn:escapeXml(endDate)}">
            </div>
            <div class="form-group">
                <label for="minAmount">Min ($)</label>
                <input type="number" id="minAmount" name="minAmount" class="form-control" step="0.01" min="0" value="${fn:escapeXml(minAmount)}">
            </div>
            <div class="form-group">
                <label for="maxAmount">Max ($)</label>
                <input type="number" id="maxAmount" name="maxAmount" class="form-control" step="0.01" min="0" value="${fn:escapeXml(maxAmount)}">
            </div>
            <div class="form-group">
                <label for="search">Ref / Memo</label>
                <input type="text" id="search" name="search" class="form-control" value="${fn:escapeXml(searchValue)}" placeholder="Keyword">
            </div>
            <div class="form-group">
                <button type="submit" class="btn btn-primary">Search</button>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/transactions">Reset</a>
            </div>
        </form>
    </div>
</div>

<div class="card">
    <div class="card-header">
        <h3>System Transaction Audit Log (${fn:length(transactions)} records)</h3>
    </div>
    <div class="table-responsive">
        <table class="data-table">
            <thead>
            <tr>
                <th>Reference #</th>
                <th>Timestamp</th>
                <th>Customer</th>
                <th>Type</th>
                <th>From Account</th>
                <th>To Account</th>
                <th>Description</th>
                <th class="text-right">Amount</th>
                <th class="text-right">Balance After</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="tx" items="${transactions}">
                <tr>
                    <td><code><c:out value="${tx.transactionNumber}"/></code></td>
                    <td><fmt:formatDate value="${tx.createdAt}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                    <td><c:out value="${tx.customerName}"/> (@<c:out value="${tx.username}"/>)</td>
                    <td><span class="badge badge-neutral"><c:out value="${tx.transactionType}"/></span></td>
                    <td><c:out value="${tx.fromAccountNumber}" default="-"/></td>
                    <td><c:out value="${tx.toAccountNumber}" default="-"/></td>
                    <td><c:out value="${tx.description}"/></td>
                    <td class="text-right"><strong>$<fmt:formatNumber value="${tx.amount}" minFractionDigits="2" maxFractionDigits="2"/></strong></td>
                    <td class="text-right">$<fmt:formatNumber value="${tx.balanceAfter}" minFractionDigits="2" maxFractionDigits="2"/></td>
                </tr>
            </c:forEach>
            <c:if test="${empty transactions}">
                <tr><td colspan="9" class="empty-state">No transactions matched your search criteria.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
