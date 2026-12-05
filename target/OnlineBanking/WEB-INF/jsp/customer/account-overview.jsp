<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Account Overview" scope="request"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<%@ include file="/WEB-INF/jsp/common/sidebar-customer.jspf" %>

<div class="two-col-grid">
    <div class="card">
        <div class="card-header">
            <h3>Your Bank Accounts</h3>
            <span class="badge badge-info">Total: $<fmt:formatNumber value="${totalBalance}" minFractionDigits="2" maxFractionDigits="2"/></span>
        </div>
        <div class="table-responsive">
            <table class="data-table">
                <thead>
                <tr>
                    <th>Account Number</th>
                    <th>Type</th>
                    <th>Rate</th>
                    <th>Status</th>
                    <th class="text-right">Balance</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="acc" items="${accounts}">
                    <tr>
                        <td>
                            <strong><code><c:out value="${acc.accountNumber}"/></code></strong><br>
                            <small>Opened <fmt:formatDate value="${acc.createdAt}" pattern="yyyy-MM-dd"/></small>
                        </td>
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
                    </tr>
                </c:forEach>
                <c:if test="${empty accounts}">
                    <tr><td colspan="5" class="empty-state">You have no bank accounts yet.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div class="card">
        <div class="card-header">
            <h3>Open a New Bank Account</h3>
        </div>
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/customer/accounts" method="post">
                <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">

                <div class="form-group">
                    <label for="accountType">Account Type</label>
                    <select id="accountType" name="accountType" class="form-control" required>
                        <option value="CHECKING">Checking Account (0.00% APY)</option>
                        <option value="SAVINGS">Savings Account (<fmt:formatNumber value="${defaultInterestRate}" minFractionDigits="2" maxFractionDigits="2"/>% APY)</option>
                    </select>
                </div>

                <div class="form-group">
                    <label for="initialDeposit">Opening Deposit ($)</label>
                    <input type="number" id="initialDeposit" name="initialDeposit" class="form-control"
                           step="0.01" min="0" max="${maxDepositLimit}" value="0.00" required>
                    <span class="form-hint">Optional initial deposit (0.00 up to $<fmt:formatNumber value="${maxDepositLimit}" minFractionDigits="2" maxFractionDigits="2"/>).</span>
                </div>

                <button type="submit" class="btn btn-primary btn-block">Open Account</button>
            </form>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
