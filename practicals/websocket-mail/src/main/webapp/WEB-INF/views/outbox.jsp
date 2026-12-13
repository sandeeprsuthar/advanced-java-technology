<%-- Outbox list: every e-mail the app built. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Outbox"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<div class="card">
    <h1>Outbox <span class="badge">mail.mode = ${applicationScope.mailMode}</span></h1>
    <p class="muted">${applicationScope.mailMode == 'CONSOLE'
        ? 'Console mode: e-mails are built with Jakarta Mail and saved here instead of being sent. Set mail.mode=smtp in mail.properties to send real e-mails.'
        : 'SMTP mode: e-mails are really sent; this page keeps a copy of each one.'}
        E-mails sent in the background (M03, M04) appear after a second - refresh the page.</p>
    <table>
        <tr><th>#</th><th>When</th><th>To</th><th>Subject</th><th>Attachments</th><th>Status</th><th></th></tr>
        <c:forEach var="m" items="${mails}">
            <tr>
                <td>${m.id}</td>
                <td><fmt:formatDate value="${m.created_at}" pattern="dd MMM HH:mm:ss"/></td>
                <td><c:out value="${m.to_addr}"/><c:if test="${not empty m.cc}"><br><small>CC <c:out value="${m.cc}"/></small></c:if><c:if test="${not empty m.bcc}"><br><small>BCC <c:out value="${m.bcc}"/></small></c:if></td>
                <td><c:out value="${m.subject}"/></td>
                <td><small><c:out value="${m.attachments}"/></small></td>
                <td><span class="badge ${m.status}">${m.status}</span><c:if test="${not empty m.error}"><br><small style="color:#b91c1c"><c:out value="${m.error}"/></small></c:if></td>
                <td><a href="${ctx}/mail/outbox/view?id=${m.id}">Open</a> &middot; <a href="${ctx}/mail/outbox/eml?id=${m.id}">.eml</a></td>
            </tr>
        </c:forEach>
        <c:if test="${empty mails}"><tr><td colspan="7" class="muted">No e-mails yet. Try M01, M02, M03 or M04.</td></tr></c:if>
    </table>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
