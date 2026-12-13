<%-- P07 - login form. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="P07 Login"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card" style="max-width:460px;margin:auto">
    <h1>Login</h1>
    <c:if test="${not empty error}"><div class="msg err">${error}</div></c:if>
    <c:if test="${not empty param.next}"><div class="msg info">Please log in to open <code><c:out value="${param.next}"/></code></div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/p07/login">
        <input type="hidden" name="next" value="<c:out value='${param.next}'/>">
        <label>Username</label><input name="username" value="<c:out value='${param.username}'/>" autofocus>
        <label>Password</label><input name="password" type="password">
        <button>Login</button>
        <a class="btn secondary" href="${pageContext.request.contextPath}/p07/register">Register</a>
    </form>
    <p class="muted">Demo users: <b>admin / admin123</b> (ADMIN), <b>sandeep / java123</b> (USER), <b>l1agent / agent123</b> (AGENT)</p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
