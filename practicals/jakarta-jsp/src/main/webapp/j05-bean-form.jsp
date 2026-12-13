<%--
    J05 - Lab experiment 9: a JSP-based web application that uses a JavaBean.
    Page 1 (this page): the form. Its field names match the bean's property names.
    Page 2 (j05-bean-result.jsp): <jsp:useBean> + <jsp:setProperty property="*"/>.
    If the bean is invalid, page 2 sends the user back here with <jsp:forward>.
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:useBean id="enroll" class="com.sandeeprsuthar.ajt.unit7.bean.EnrollmentBean" scope="session"/>
<c:set var="pageTitle" value="J05 JavaBean form"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card" style="max-width:760px;margin:auto">
    <h1>J05 - Short-term course enrollment</h1>
    <c:if test="${not empty requestScope.errors}">
        <div class="msg err">Please fix: <c:forEach var="e" items="${requestScope.errors}" varStatus="s">${e}${s.last ? '' : '; '}</c:forEach></div>
    </c:if>
    <form method="post" action="j05-bean-result.jsp">
        <div class="row">
            <div><label>Full name</label><input name="name" value="<c:out value='${enroll.name}'/>"></div>
            <div><label>Email</label><input name="email" value="<c:out value='${enroll.email}'/>"></div>
            <div><label>Age</label><input name="age" type="number" value="${enroll.age == 0 ? '' : enroll.age}"></div>
        </div>
        <label>Course</label>
        <select name="course">
            <option value="">-- choose --</option>
            <option value="JAVA"   ${enroll.course == 'JAVA'   ? 'selected' : ''}>Full Stack Java (Rs. 18,000)</option>
            <option value="PYTHON" ${enroll.course == 'PYTHON' ? 'selected' : ''}>Python for Data Science (Rs. 15,000)</option>
            <option value="WEB"    ${enroll.course == 'WEB'    ? 'selected' : ''}>Modern Web Development (Rs. 12,000)</option>
            <option value="CLOUD"  ${enroll.course == 'CLOUD'  ? 'selected' : ''}>Cloud and DevOps (Rs. 20,000)</option>
        </select>
        <label>Mode</label>
        <span style="margin-right:16px"><input type="radio" name="mode" value="CLASSROOM" style="width:auto" ${enroll.mode == 'CLASSROOM' ? 'checked' : ''}> Classroom</span>
        <span><input type="radio" name="mode" value="ONLINE" style="width:auto" ${enroll.mode == 'ONLINE' ? 'checked' : ''}> Online (Rs. 1,000 off)</span>
        <label>Add-ons</label>
        <span style="margin-right:16px"><input type="checkbox" name="addons" value="CERT" style="width:auto" ${enroll.hasAddon('CERT') ? 'checked' : ''}> Certificate (Rs. 1,500)</span>
        <span style="margin-right:16px"><input type="checkbox" name="addons" value="PROJECT" style="width:auto" ${enroll.hasAddon('PROJECT') ? 'checked' : ''}> Live project (Rs. 2,500)</span>
        <span><input type="checkbox" name="addons" value="PLACEMENT" style="width:auto" ${enroll.hasAddon('PLACEMENT') ? 'checked' : ''}> Placement support (Rs. 3,000)</span>
        <p><input type="checkbox" name="student" value="true" style="width:auto" ${enroll.student ? 'checked' : ''}> I am a college student (20% discount)</p>
        <button>Calculate fee</button>
    </form>
    <p class="muted">The bean lives in <b>session</b> scope, so your answers are still here if you come back.</p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
