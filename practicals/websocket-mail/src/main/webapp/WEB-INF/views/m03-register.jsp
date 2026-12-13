<%-- M03 - sign-up view (Lab 12). Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="M03 Register"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="e" value="${requestScope.errors}"/>
<div class="card" style="max-width:520px;margin:auto">
    <h1>M03 - Create an account</h1>
    <p class="muted">You will receive an e-mail with a link to verify your address (lab experiment 12).</p>
    <form method="post" action="${pageContext.request.contextPath}/m03/register">
        <label>Full name</label><input name="fullName" value="<c:out value='${param.fullName}'/>"><small style="color:#b91c1c">${e.fullName}</small>
        <label>Email</label><input name="email" type="email" value="<c:out value='${param.email}'/>"><small style="color:#b91c1c">${e.email}</small>
        <label>Password (8+ with a letter and a digit)</label><input name="password" type="password"><small style="color:#b91c1c">${e.password}</small>
        <label>Confirm password</label><input name="confirm" type="password"><small style="color:#b91c1c">${e.confirm}</small>
        <button>Register</button>
    </form>
    <p>Already registered? <a href="${pageContext.request.contextPath}/m03/login">Log in</a></p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
