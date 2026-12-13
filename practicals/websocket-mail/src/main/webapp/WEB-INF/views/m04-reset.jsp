<%-- M04 - enter OTP and new password. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="M04 Reset password"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<div class="card" style="max-width:460px;margin:auto">
    <h1>Enter the code</h1>
    <c:if test="${not empty error}"><div class="msg err"><c:out value="${error}"/></div></c:if>
    <c:if test="${applicationScope.mailMode == 'CONSOLE'}"><div class="msg info">Console mode: read the code in the <a href="${ctx}/mail/outbox">Outbox</a>.</div></c:if>
    <form method="post" action="${ctx}/m04/reset">
        <label>Email</label><input name="email" type="email" value="<c:out value='${not empty param.email ? param.email : sessionScope.resetEmail}'/>" required>
        <label>6-digit code</label><input name="otp" inputmode="numeric" maxlength="6" pattern="[0-9]{6}" autocomplete="one-time-code" required>
        <label>New password (8+ with a letter and a digit)</label><input name="password" type="password" required>
        <label>Confirm new password</label><input name="confirm" type="password" required>
        <button>Change password</button>
    </form>
    <p><a href="${ctx}/m04/forgot">Send a new code</a></p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
