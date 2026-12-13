<%-- M03 - request a new verification link. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Resend verification"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card" style="max-width:460px;margin:auto">
    <h1>Resend verification link</h1>
    <c:if test="${not empty error}"><div class="msg err"><c:out value="${error}"/></div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/m03/resend">
        <label>Email you registered with</label><input name="email" type="email" required>
        <button>Send new link</button>
    </form>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
