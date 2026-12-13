<%-- M03 - member home page (only for verified, logged-in users). Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Member home"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="u" value="${sessionScope.user}"/>
<div class="card">
    <h1>Welcome, <c:out value="${u.fullName}"/></h1>
    <table>
        <tr><th>Email</th><td><c:out value="${u.email}"/> <span class="badge RESOLVED">verified</span></td></tr>
        <tr><th>Chat name</th><td>${u.chatName}</td></tr>
    </table>
    <p>
        <a class="btn" href="${ctx}/w03-chat.jsp?user=${u.chatName}&amp;room=general">Join the group chat</a>
        <a class="btn secondary" href="${ctx}/w04-poll.jsp">Vote in the live poll (your name appears in the feed)</a>
        <a class="btn secondary" href="${ctx}/m04/forgot">Change password by OTP</a>
    </p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
