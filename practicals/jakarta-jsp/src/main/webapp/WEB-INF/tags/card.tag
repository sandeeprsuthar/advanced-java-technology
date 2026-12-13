<%--
    J12 - A TAG FILE: a custom tag written in JSP syntax instead of Java. No TLD is needed;
    pages use it with  <%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>  and  <ui:card title="...">body</ui:card>
    Author: sandeeprsuthar
--%>
<%@ tag description="A styled card with a title and any body content" pageEncoding="UTF-8" %>
<%@ attribute name="title" required="true" %>
<%@ attribute name="color" required="false" %>
<div class="card" style="border-left:6px solid ${empty color ? '#2563eb' : color}">
    <h2 style="margin-top:0">${title}</h2>
    <jsp:doBody/>
</div>
