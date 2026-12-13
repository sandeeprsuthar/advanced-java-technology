<%-- P08 - ticket list and dashboard. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="P08 Help desk"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="base" value="${pageContext.request.contextPath}/p08/tickets"/>
<div class="card">
    <h1>P08 - Help desk ${sessionScope.user.agent ? '(agent view: all tickets)' : '(my tickets)'}</h1>
    <p>
        <a href="${base}">All</a>
        <c:forEach var="e" items="${counts}"> | <a href="${base}?status=${e.key}">${e.key}</a> <span class="badge ${e.key}">${e.value}</span></c:forEach>
        <a class="btn" style="float:right;margin:0" href="${base}?action=new">+ New ticket</a>
    </p>
    <table>
        <tr><th>#</th><th>Title</th><th>Category</th><th>Priority</th><th>Status</th><th>Assigned to</th><th>SLA</th><th>Raised</th></tr>
        <c:forEach var="t" items="${tickets}">
            <tr>
                <td>${t.id}</td>
                <td><a href="${base}?action=view&id=${t.id}">${t.title}</a></td>
                <td>${t.category}</td>
                <td><span class="badge ${t.priority}">${t.priority}</span></td>
                <td><span class="badge ${t.status}">${t.status}</span> <c:if test="${t.overdue}"><span class="badge CRITICAL">OVERDUE</span></c:if></td>
                <td>${t.assignedTo}</td><td>${t.slaHours} h</td>
                <td>${t.raisedBy}<br><span class="muted"><fmt:formatDate value="${t.createdAt}" pattern="dd MMM, hh:mm a"/></span></td>
            </tr>
        </c:forEach>
        <c:if test="${empty tickets}"><tr><td colspan="8">No tickets. Create one to see the routing chain at work.</td></tr></c:if>
    </table>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
