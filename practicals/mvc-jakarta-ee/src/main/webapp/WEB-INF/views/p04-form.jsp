<%--
    P04 - View: add / edit form. Shows validation errors from the model next to each field.
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="P04 Student form"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>${student.id == 0 ? 'Add' : 'Edit'} student</h1>
    <c:if test="${not empty errors}"><div class="msg err">Please correct ${errors.size()} error(s) below.</div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/p04/students">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="id" value="${student.id}">
        <div class="row">
            <div><label>Roll no</label><input name="rollNo" value="<c:out value='${student.rollNo}'/>" placeholder="22IT001">
                <span class="muted" style="color:#b91c1c">${errors.rollNo}</span></div>
            <div><label>Name</label><input name="name" value="<c:out value='${student.name}'/>">
                <span class="muted" style="color:#b91c1c">${errors.name}</span></div>
            <div><label>Email</label><input name="email" value="<c:out value='${student.email}'/>">
                <span class="muted" style="color:#b91c1c">${errors.email}</span></div>
            <div><label>Branch</label>
                <select name="branch">
                    <option value="">-- choose --</option>
                    <c:forEach var="b" items="IT,CE,EC,ME,CL"><option ${student.branch == b ? 'selected' : ''}>${b}</option></c:forEach>
                </select>
                <span class="muted" style="color:#b91c1c">${errors.branch}</span></div>
            <div><label>CGPA</label><input name="cgpa" type="number" step="0.01" min="0" max="10" value="${student.cgpa < 0 ? '' : student.cgpa}">
                <span class="muted" style="color:#b91c1c">${errors.cgpa}</span></div>
        </div>
        <button>Save</button>
        <a class="btn secondary" href="${pageContext.request.contextPath}/p04/students">Cancel</a>
    </form>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
