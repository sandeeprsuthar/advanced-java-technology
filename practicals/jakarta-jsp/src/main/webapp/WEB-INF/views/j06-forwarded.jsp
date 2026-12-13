<%-- J06 - reached with <jsp:forward>: page scope of the first JSP is gone, request scope survives. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="J06 Forwarded"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>Forwarded page (j06-forwarded.jsp)</h1>
    <table>
        <tr><th>page</th><td>${empty pageScope.note ? '(empty - page scope belongs to the first JSP)' : pageScope.note}</td></tr>
        <tr><th>request</th><td>${requestScope.note}</td></tr>
        <tr><th>session</th><td>${sessionScope.note}</td></tr>
        <tr><th>application</th><td>${applicationScope.note}</td></tr>
    </table>
    <a class="btn" href="${pageContext.request.contextPath}/j06-scopes.jsp">Back</a>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
