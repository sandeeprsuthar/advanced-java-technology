<%--
    P04 - View: student list with Add, Edit and Delete.
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="P04 Student CRUD"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="base" value="${pageContext.request.contextPath}/p04/students"/>
<div class="card">
    <h1>P04 - MVC CRUD: student management</h1>
    <form action="${base}" style="display:flex;gap:10px;align-items:end">
        <div style="flex:1"><label>Search</label><input name="q" value="<c:out value='${param.q}'/>"></div>
        <button>Search</button>
        <a class="btn" href="${base}?action=new">+ Add student</a>
    </form>
    <table>
        <tr><th>Roll no</th><th>Name</th><th>Email</th><th>Branch</th><th>CGPA</th><th>Actions</th></tr>
        <c:forEach var="s" items="${students}">
            <tr>
                <td>${s.rollNo}</td><td><c:out value="${s.name}"/></td><td><c:out value="${s.email}"/></td>
                <td>${s.branch}</td><td>${s.cgpa}</td>
                <td>
                    <a class="btn small" href="${base}?action=edit&id=${s.id}">Edit</a>
                    <form method="post" action="${base}" style="display:inline" onsubmit="return confirm('Delete ${s.rollNo}?')">
                        <input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${s.id}">
                        <button class="btn small danger">Delete</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty students}"><tr><td colspan="6">No students yet.</td></tr></c:if>
    </table>
    <p class="muted">Delete uses POST (never GET) so a link preview or a search engine cannot delete data.
        After every POST the controller redirects (Post/Redirect/Get), so refreshing does not submit twice.</p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
