<%-- Error page for 404, 500 and uncaught exceptions (configured in web.xml). Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Error"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>Error ${requestScope['jakarta.servlet.error.status_code']}</h1>
    <div class="msg err">
        <c:out value="${empty requestScope['jakarta.servlet.error.message'] ? 'Something went wrong' : requestScope['jakarta.servlet.error.message']}"/>
    </div>
    <c:if test="${not empty pageContext.exception}">
        <p><b>Cause:</b> <c:out value="${pageContext.exception}"/></p>
        <c:if test="${not empty pageContext.exception.cause}"><p class="muted"><c:out value="${pageContext.exception.cause}"/></p></c:if>
        <p class="muted">Tip: database errors usually mean MySQL is not running, the password in
            <code>db.properties</code> is wrong, or <code>database/setup.sql</code> was not run.</p>
    </c:if>
    <p class="muted">Requested: <c:out value="${requestScope['jakarta.servlet.error.request_uri']}"/></p>
    <a class="btn" href="${pageContext.request.contextPath}/">Home</a>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
