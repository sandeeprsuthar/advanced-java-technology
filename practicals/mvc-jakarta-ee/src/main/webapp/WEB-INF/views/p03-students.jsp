<%--
    P03 - View: student list from MySQL with search and branch filter.
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="P03 Student list"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>P03 - MVC with MySQL: student directory</h1>
    <form action="${pageContext.request.contextPath}/p03/students" class="row">
        <div><label>Search name / roll no / email</label><input name="q" value="<c:out value='${param.q}'/>"></div>
        <div><label>Branch</label>
            <select name="branch">
                <option value="">All</option>
                <c:forEach var="b" items="IT,CE,EC,ME,CL"><option ${param.branch == b ? 'selected' : ''}>${b}</option></c:forEach>
            </select></div>
        <div><button>Search</button></div>
    </form>

    <c:if test="${not empty error}"><div class="msg err">${error}</div></c:if>

    <p class="muted">${students.size()} student(s) found, average CGPA
        <b><fmt:formatNumber value="${avgCgpa}" maxFractionDigits="2"/></b></p>
    <table>
        <tr><th>#</th><th>Roll no</th><th>Name</th><th>Email</th><th>Branch</th><th>CGPA</th><th>Grade</th></tr>
        <c:forEach var="s" items="${students}" varStatus="st">
            <tr>
                <td>${st.count}</td><td>${s.rollNo}</td><td><c:out value="${s.name}"/></td>
                <td><c:out value="${s.email}"/></td><td>${s.branch}</td><td>${s.cgpa}</td><td>${s.grade}</td>
            </tr>
        </c:forEach>
        <c:if test="${empty students}"><tr><td colspan="7">No students match.</td></tr></c:if>
    </table>
    <p class="muted">Flow: browser &rarr; <code>StudentListController</code> &rarr; <code>StudentDAO</code> &rarr; MySQL
        &rarr; <code>request.setAttribute("students", ...)</code> &rarr; this JSP.</p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
