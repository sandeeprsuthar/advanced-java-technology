<%-- P07 - shown when AdminFilter stops the chain. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="403 Forbidden"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>403 - Forbidden</h1>
    <div class="msg err">${reason}</div>
    <h2>Chain this request passed through</h2>
    <ol style="list-style:none;padding:0"><c:forEach var="step" items="${chainTrace}"><li>${step}</li></c:forEach></ol>
    <p class="muted">The servlet never ran: a link earlier in the chain handled the request.</p>
    <a class="btn" href="${pageContext.request.contextPath}/p07/secure/dashboard">Back to dashboard</a>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
