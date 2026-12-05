<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Withdraw Funds" scope="request"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<%@ include file="/WEB-INF/jsp/common/sidebar-customer.jspf" %>

<div class="card">
    <div class="card-header">
        <h3>Make a Withdrawal</h3>
    </div>
    <div class="card-body">
        <form action="${pageContext.request.contextPath}/customer/withdraw" method="post" data-validate-amount="true">
            <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">

            <div class="form-grid">
                <div class="form-group">
                    <label for="accountId">Source Account</label>
                    <select id="accountId" name="accountId" class="form-control" required>
                        <option value="">-- Select Account --</option>
                        <c:forEach var="acc" items="${accounts}">
                            <c:if test="${acc.status eq 'ACTIVE'}">
                                <option value="${acc.accountId}" ${selectedAccountId eq acc.accountId ? 'selected' : ''}>
                                    <c:out value="${acc.accountNumber}"/> (<c:out value="${acc.accountType}"/>) - Available: $<fmt:formatNumber value="${acc.balance}" minFractionDigits="2" maxFractionDigits="2"/>
                                </option>
                            </c:if>
                        </c:forEach>
                    </select>
                </div>

                <div class="form-group">
                    <label for="amount">Amount ($)</label>
                    <input type="number" id="amount" name="amount" class="form-control"
                           step="0.01" min="0.01" required placeholder="0.00">
                    <span class="form-hint">Cannot exceed your available account balance.</span>
                </div>
            </div>

            <div class="form-group">
                <label for="description">Memo / Description (Optional)</label>
                <input type="text" id="description" name="description" class="form-control"
                       maxlength="255" placeholder="e.g., Cash withdrawal, utility payment">
            </div>

            <button type="submit" class="btn btn-primary">Submit Withdrawal</button>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/customer/dashboard">Cancel</a>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
