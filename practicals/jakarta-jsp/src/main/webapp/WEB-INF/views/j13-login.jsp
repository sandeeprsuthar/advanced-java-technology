<%-- J13 - login view. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="J13 Login"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card" style="max-width:440px;margin:auto">
    <h1>J13 - Login</h1>
    <c:if test="${not empty error}"><div class="msg err">${error}</div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/j13/login">
        <label>Username</label><input name="username" value="<c:out value='${param.username}'/>" autofocus>
        <label>Password</label><input name="password" type="password">
        <button>Login</button>
    </form>
    <p class="muted">Demo: <b>sandeep / java123</b> or <b>priya / priya123</b></p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
