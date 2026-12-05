<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="${receiptTitle}" scope="request"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<%@ include file="/WEB-INF/jsp/common/sidebar-customer.jspf" %>

<div class="card">
    <div class="card-header">
        <h3><c:out value="${receiptTitle}" default="Operation Successful"/></h3>
        <span class="badge badge-success">Completed</span>
    </div>
    <div class="card-body">
        <div class="alert alert-success">
            <c:out value="${receiptMessage}"/>
        </div>

        <c:if test="${not empty receiptTx}">
            <dl class="receipt-list">
                <dt>Transaction Reference</dt>
                <dd><code><c:out value="${receiptTx.transactionNumber}"/></code></dd>

                <dt>Type</dt>
                <dd><c:out value="${receiptTx.transactionType}"/></dd>

                <dt>Amount</dt>
                <dd>$<fmt:formatNumber value="${receiptTx.amount}" type="number" minFractionDigits="2" maxFractionDigits="2"/></dd>

                <c:if test="${not empty receiptTx.fromAccountNumber}">
                    <dt>From Account</dt>
                    <dd><c:out value="${receiptTx.fromAccountNumber}"/></dd>
                </c:if>

                <c:if test="${not empty receiptTx.toAccountNumber}">
                    <dt>To Account</dt>
                    <dd><c:out value="${receiptTx.toAccountNumber}"/></dd>
                </c:if>

                <dt>Updated Balance</dt>
                <dd>$<fmt:formatNumber value="${receiptTx.balanceAfter}" type="number" minFractionDigits="2" maxFractionDigits="2"/></dd>

                <dt>Description</dt>
                <dd><c:out value="${receiptTx.description}"/></dd>
            </dl>
        </c:if>

        <div class="quick-actions" style="margin-top: 1.5rem; margin-bottom: 0;">
            <c:if test="${not empty receiptBackUrl}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}${fn:escapeXml(receiptBackUrl)}">
                    <c:out value="${receiptBackLabel}" default="New Transaction"/>
                </a>
            </c:if>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/customer/transactions">View Transaction History</a>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/customer/dashboard">Back to Dashboard</a>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
