<%-- P07 - registration form validated by a hand-written Chain of Responsibility. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="P07 Register"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card" style="max-width:620px;margin:auto">
    <h1>Register</h1>
    <c:if test="${not empty error}"><div class="msg err">Rejected by <b>${error}</b></div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/p07/register">
        <div class="row">
            <div><label>Username</label><input name="username" value="<c:out value='${form.username}'/>"></div>
            <div><label>Full name</label><input name="fullName" value="<c:out value='${form.fullName}'/>"></div>
        </div>
        <label>Email</label><input name="email" value="<c:out value='${form.email}'/>">
        <div class="row">
            <div><label>Password</label><input type="password" name="password"></div>
            <div><label>Confirm password</label><input type="password" name="confirm"></div>
        </div>
        <button>Create account</button>
    </form>
    <h2>Validation chain</h2>
    <pre>RequiredFields -> UsernameFormat -> EmailFormat -> PasswordStrength -> PasswordsMatch -> UniqueUsername (DB)</pre>
    <p class="muted">Each handler checks one rule and either stops the chain with an error or passes the form on.
        The database is queried only if every cheaper check passed.</p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
