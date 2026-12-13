<%--
    J03 / J04 - isErrorPage="true" gives this page the implicit object "exception".
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Error"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>Oops - the calculation failed</h1>
    <div class="msg err">
        <%= exception == null ? "Unknown error" : exception.getClass().getSimpleName() + ": " + exception.getMessage() %>
    </div>
    <p>This page has <code>isErrorPage="true"</code>, so the implicit object <code>exception</code> is available
        (also as <code>${'${'}pageContext.exception}</code> in EL).</p>
    <p class="muted">Hint: the number of instalments cannot be 0, and both fields must be whole numbers.</p>
    <a class="btn" href="j03-directives.jsp">Try again</a>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
