<%-- M03 - "check your inbox" page. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Check your e-mail"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<div class="card" style="max-width:560px;margin:auto;text-align:center">
    <div style="font-size:56px">&#9993;</div>
    <h1>Check your e-mail</h1>
    <p>We sent a verification link to <b><c:out value="${email}"/></b>. It is valid for 24 hours.</p>
    <c:if test="${applicationScope.mailMode == 'CONSOLE'}">
        <div class="msg info">Console mode: no real e-mail was sent. Open the <a href="${ctx}/mail/outbox">Outbox</a>, open the newest
            e-mail and click the link in it.</div>
    </c:if>
    <p class="muted">No e-mail? Check the spam folder or <a href="${ctx}/m03/resend">send a new link</a>.</p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
