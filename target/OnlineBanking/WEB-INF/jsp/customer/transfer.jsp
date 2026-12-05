<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Transfer Money" scope="request"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<%@ include file="/WEB-INF/jsp/common/sidebar-customer.jspf" %>

<div class="card">
    <div class="card-header">
        <h3>Funds Transfer</h3>
    </div>
    <div class="card-body">
        <form action="${pageContext.request.contextPath}/customer/transfer" method="post" data-validate-amount="true">
            <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">

            <div class="form-grid">
                <div class="form-group">
                    <label for="sourceAccountId">From Account</label>
                    <select id="sourceAccountId" name="sourceAccountId" class="form-control" required>
                        <option value="">-- Select Source Account --</option>
                        <c:forEach var="acc" items="${accounts}">
                            <c:if test="${acc.status eq 'ACTIVE'}">
                                <option value="${acc.accountId}">
                                    <c:out value="${acc.accountNumber}"/> (<c:out value="${acc.accountType}"/>) - Available: $<fmt:formatNumber value="${acc.balance}" minFractionDigits="2" maxFractionDigits="2"/>
                                </option>
                            </c:if>
                        </c:forEach>
                    </select>
                </div>

                <div class="form-group">
                    <label for="transferMode">Recipient Type</label>
                    <select id="transferMode" name="transferMode" class="form-control">
                        <option value="own">My Own Account</option>
                        <option value="external">Another Account Number</option>
                    </select>
                </div>
            </div>

            <div class="form-grid">
                <div class="form-group" id="ownDestGroup">
                    <label for="destinationAccountId">To My Account</label>
                    <select id="destinationAccountId" name="destinationAccountId" class="form-control">
                        <option value="">-- Select Destination Account --</option>
                        <c:forEach var="acc" items="${accounts}">
                            <c:if test="${acc.status eq 'ACTIVE'}">
                                <option value="${acc.accountId}">
                                    <c:out value="${acc.accountNumber}"/> (<c:out value="${acc.accountType}"/>) - $<fmt:formatNumber value="${acc.balance}" minFractionDigits="2" maxFractionDigits="2"/>
                                </option>
                            </c:if>
                        </c:forEach>
                    </select>
                </div>

                <div class="form-group hidden" id="externalDestGroup">
                    <label for="destinationAccountNumber">Destination Account Number</label>
                    <input type="text" id="destinationAccountNumber" name="destinationAccountNumber" class="form-control"
                           maxlength="30" placeholder="e.g., CHK-1002-0001">
                    <span class="form-hint">Enter an active Checking or Savings account number.</span>
                </div>

                <div class="form-group">
                    <label for="amount">Amount ($)</label>
                    <input type="number" id="amount" name="amount" class="form-control"
                           step="0.01" min="0.01" required placeholder="0.00">
                </div>
            </div>

            <div class="form-group">
                <label for="description">Transfer Note (Optional)</label>
                <input type="text" id="description" name="description" class="form-control"
                       maxlength="200" placeholder="e.g., Monthly savings transfer, rent">
            </div>

            <button type="submit" class="btn btn-success">Execute Transfer</button>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/customer/dashboard">Cancel</a>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
