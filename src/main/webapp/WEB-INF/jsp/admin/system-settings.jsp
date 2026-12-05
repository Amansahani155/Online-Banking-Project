<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="System Settings" scope="request"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<%@ include file="/WEB-INF/jsp/common/sidebar-admin.jspf" %>

<div class="card">
    <div class="card-header">
        <h3>Banking Parameters &amp; Policy Settings</h3>
    </div>
    <div class="card-body">
        <form action="${pageContext.request.contextPath}/admin/settings" method="post">
            <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">

            <div class="table-responsive">
                <table class="data-table">
                    <thead>
                    <tr>
                        <th>Setting Key</th>
                        <th>Description</th>
                        <th>Value</th>
                        <th>Last Updated</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="s" items="${settings}">
                        <tr>
                            <td><code><c:out value="${s.settingKey}"/></code></td>
                            <td><c:out value="${s.description}"/></td>
                            <td>
                                <c:choose>
                                    <c:when test="${s.settingKey eq 'allow_customer_registration'}">
                                        <select name="setting_${fn:escapeXml(s.settingKey)}" class="form-control">
                                            <option value="true" ${s.settingValue eq 'true' ? 'selected' : ''}>true (Enabled)</option>
                                            <option value="false" ${s.settingValue eq 'false' ? 'selected' : ''}>false (Disabled)</option>
                                        </select>
                                    </c:when>
                                    <c:otherwise>
                                        <input type="text" name="setting_${fn:escapeXml(s.settingKey)}" class="form-control"
                                               value="${fn:escapeXml(s.settingValue)}" required maxlength="255">
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:out value="${s.updatedBy}"/><br>
                                <small><fmt:formatDate value="${s.updatedAt}" pattern="yyyy-MM-dd HH:mm"/></small>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>

            <div style="margin-top: 1.25rem;">
                <button type="submit" class="btn btn-primary">Save All Settings</button>
            </div>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
