<%-- P08 - ticket details; agents can change the status. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Ticket #${ticket.id}"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>#${ticket.id} ${ticket.title}</h1>
    <p><span class="badge ${ticket.priority}">${ticket.priority}</span> <span class="badge ${ticket.status}">${ticket.status}</span>
       <span class="badge">${ticket.category}</span> <c:if test="${ticket.overdue}"><span class="badge CRITICAL">OVERDUE</span></c:if></p>
    <p style="white-space:pre-wrap">${ticket.description}</p>
    <table>
        <tr><th>Raised by</th><td>${ticket.raisedBy}</td></tr>
        <tr><th>Assigned to (by the chain)</th><td><b>${ticket.assignedTo}</b></td></tr>
        <tr><th>SLA</th><td>${ticket.slaHours} hours</td></tr>
        <tr><th>Created</th><td><fmt:formatDate value="${ticket.createdAt}" pattern="dd MMM yyyy, hh:mm a"/></td></tr>
        <tr><th>Last update</th><td><fmt:formatDate value="${ticket.updatedAt}" pattern="dd MMM yyyy, hh:mm a"/></td></tr>
    </table>
    <c:if test="${sessionScope.user.agent}">
        <form method="post" action="${pageContext.request.contextPath}/p08/tickets" style="display:flex;gap:10px;align-items:end">
            <input type="hidden" name="action" value="status"><input type="hidden" name="id" value="${ticket.id}">
            <div><label>Change status</label><select name="status">
                <c:forEach var="s" items="${statuses}"><option ${ticket.status == s ? 'selected' : ''}>${s}</option></c:forEach></select></div>
            <button>Update</button>
        </form>
    </c:if>
    <p><a href="${pageContext.request.contextPath}/p08/tickets">&larr; All tickets</a></p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
