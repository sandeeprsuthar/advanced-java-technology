<%-- M03 - login view. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="M03 Login"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<div class="card" style="max-width:460px;margin:auto">
    <h1>Log in</h1>
    <c:if test="${not empty error}"><div class="msg err"><c:out value="${error}"/>
        <c:if test="${unverified}"> <a href="${ctx}/m03/resend">Send a new link</a></c:if></div></c:if>
    <form method="post" action="${ctx}/m03/login">
        <label>Email</label><input name="email" type="email" value="<c:out value='${param.email}'/>" autofocus>
        <label>Password</label><input name="password" type="password">
        <button>Log in</button>
    </form>
    <p><a href="${ctx}/m04/forgot">Forgot password?</a> &middot; <a href="${ctx}/m03/register">Create an account</a></p>
    <p class="muted">Demo: sandeep@example.com / Java@123</p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
