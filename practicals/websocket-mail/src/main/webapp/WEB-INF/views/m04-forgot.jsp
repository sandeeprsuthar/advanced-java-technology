<%-- M04 - forgot password: ask for e-mail. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="M04 Forgot password"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card" style="max-width:460px;margin:auto">
    <h1>M04 - Forgot password</h1>
    <p class="muted">We e-mail a 6-digit code (OTP) that is valid for 10 minutes.</p>
    <c:if test="${not empty error}"><div class="msg err"><c:out value="${error}"/></div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/m04/forgot">
        <label>Your account email</label><input name="email" type="email" value="<c:out value='${param.email}'/>" required>
        <button>Send code</button>
    </form>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
