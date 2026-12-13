<%--
    J03 - A page that may throw an exception. Because of errorPage="j03-error.jsp",
    the user sees a friendly page instead of a stack trace.
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" errorPage="j03-error.jsp" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%
    long total = Long.parseLong(request.getParameter("a"));
    long parts = Long.parseLong(request.getParameter("b"));
    long each = total / parts;                     // b = 0 -> ArithmeticException -> j03-error.jsp
    request.setAttribute("each", each);
%>
<c:set var="pageTitle" value="J03 Instalments"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card"><h1>Each instalment: Rs. ${each}</h1><a href="j03-directives.jsp">Back</a></div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
