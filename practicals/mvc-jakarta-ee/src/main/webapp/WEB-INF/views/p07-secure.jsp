<%-- P07 - protected page; shows the chain the request passed through. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="P07 Secure area"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<div class="card">
    <h1>${adminPage ? 'Admin: all users' : 'Dashboard'}</h1>
    <h2>Chain this request passed through</h2>
    <ol style="list-style:none;padding:0"><c:forEach var="step" items="${chainTrace}"><li>&#10004; ${step}</li></c:forEach></ol>
    <c:if test="${adminPage}">
        <table>
            <tr><th>Id</th><th>Username</th><th>Name</th><th>Email</th><th>Role</th></tr>
            <c:forEach var="u" items="${users}">
                <tr><td>${u.id}</td><td>${u.username}</td><td><c:out value="${u.fullName}"/></td><td><c:out value="${u.email}"/></td><td>${u.role}</td></tr>
            </c:forEach>
        </table>
    </c:if>
    <p>
        <a class="btn" href="${ctx}/p07/secure/dashboard">Dashboard</a>
        <a class="btn" href="${ctx}/p07/secure/admin/users">Admin page</a>
        <a class="btn secondary" href="${ctx}/p08/tickets">Help desk (P08)</a>
    </p>
    <p class="muted">Log in as <b>sandeep</b> and open the admin page to see AdminFilter stop the chain.</p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
