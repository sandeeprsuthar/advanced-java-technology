<%--
    J06 - Variable scopes in JSP: page, request, session, application.
    EL searches them in that order when no scope is given: ${note} -> page, request, session, application.
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Same name "note" in all four scopes --%>
<c:set var="note" value="I live only in THIS page" scope="page"/>
<c:set var="note" value="I live for this request (survive a forward)" scope="request"/>
<c:if test="${empty sessionScope.note}"><c:set var="note" value="I live in your session (set at ${pageContext.session.id.substring(0, 6)}...)" scope="session"/></c:if>
<c:if test="${empty applicationScope.note}"><c:set var="note" value="I am shared by every user of the app" scope="application"/></c:if>

<%-- jsp:useBean in different scopes: counters --%>
<jsp:useBean id="pageCounter" class="java.util.concurrent.atomic.AtomicInteger" scope="page"/>
<jsp:useBean id="sessionCounter" class="java.util.concurrent.atomic.AtomicInteger" scope="session"/>
<jsp:useBean id="appCounter" class="java.util.concurrent.atomic.AtomicInteger" scope="application"/>
${pageCounter.incrementAndGet() > 0 ? '' : ''}${sessionCounter.incrementAndGet() > 0 ? '' : ''}${appCounter.incrementAndGet() > 0 ? '' : ''}

<c:if test="${param.forward == 'yes'}"><jsp:forward page="WEB-INF/views/j06-forwarded.jsp"/></c:if>

<c:set var="pageTitle" value="J06 Scopes"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>J06 - page, request, session and application scope</h1>
    <table>
        <tr><th>Scope</th><th>EL</th><th>Value of "note"</th><th>Counter</th></tr>
        <tr><td>page</td><td><code>${'${'}pageScope.note}</code></td><td>${pageScope.note}</td><td>${pageCounter} (always 1)</td></tr>
        <tr><td>request</td><td><code>${'${'}requestScope.note}</code></td><td>${requestScope.note}</td><td>-</td></tr>
        <tr><td>session</td><td><code>${'${'}sessionScope.note}</code></td><td>${sessionScope.note}</td><td>${sessionCounter} (your visits)</td></tr>
        <tr><td>application</td><td><code>${'${'}applicationScope.note}</code></td><td>${applicationScope.note}</td><td>${appCounter} (everyone)</td></tr>
    </table>
    <p><code>${'${'}note}</code> without a scope finds the nearest one: <b>${note}</b></p>
    <p><a class="btn" href="j06-scopes.jsp?forward=yes">Forward to another JSP</a>
       to see which scopes it can still read.</p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
