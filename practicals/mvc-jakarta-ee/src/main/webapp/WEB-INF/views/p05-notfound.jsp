<%-- P05 - 404 view chosen by the front controller. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Not found"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>404 - Not found</h1>
    <div class="msg err">Nothing is registered for <code><c:out value="${empty missingPath ? 'this product' : missingPath}"/></code>.</div>
    <p class="muted">Dispatch: ${dispatchInfo} &middot; <a href="${pageContext.request.contextPath}/app/home">Home</a></p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
