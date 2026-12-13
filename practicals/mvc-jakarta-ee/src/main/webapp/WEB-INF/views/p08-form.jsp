<%-- P08 - new ticket form. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="P08 New ticket"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card" style="max-width:720px;margin:auto">
    <h1>Raise a ticket</h1>
    <c:if test="${not empty error}"><div class="msg err">${error}</div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/p08/tickets">
        <input type="hidden" name="action" value="create">
        <label>Title</label><input name="title" value="${ticket.title}" maxlength="120">
        <label>Description</label><textarea name="description" rows="4" maxlength="1000">${ticket.description}</textarea>
        <div class="row">
            <div><label>Category</label><select name="category">
                <c:forEach var="c" items="${categories}"><option ${ticket.category == c ? 'selected' : ''}>${c}</option></c:forEach></select></div>
            <div><label>Priority</label><select name="priority">
                <c:forEach var="p" items="${priorities}"><option ${ticket.priority == p ? 'selected' : ''}>${p}</option></c:forEach></select></div>
        </div>
        <button>Submit</button>
        <a class="btn secondary" href="${pageContext.request.contextPath}/p08/tickets">Cancel</a>
    </form>
    <h2>Routing chain</h2>
    <table>
        <tr><th>Handler</th><th>Accepts when</th><th>SLA</th></tr>
        <tr><td>Escalation</td><td>priority CRITICAL (not ACCOUNT)</td><td>4 h</td></tr>
        <tr><td>Security</td><td>ACCOUNT and (CRITICAL, or text mentions "hack"/"unauthorised")</td><td>2 h</td></tr>
        <tr><td>Billing</td><td>category BILLING</td><td>24 h</td></tr>
        <tr><td>L2 Engineering</td><td>TECHNICAL and HIGH</td><td>8 h</td></tr>
        <tr><td>L1 Support</td><td>other TECHNICAL or ACCOUNT</td><td>24 h</td></tr>
        <tr><td>General Queue</td><td>anything left</td><td>72 h</td></tr>
    </table>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
