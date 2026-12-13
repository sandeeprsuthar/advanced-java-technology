<%--
    J05 - Standard actions with a JavaBean:
      <jsp:useBean>     find the bean in session scope, or create it
      <jsp:setProperty> property="*": copy every matching parameter (String -> int/boolean/String[] conversion is automatic)
                        property="x" param="y": copy one parameter with a different name
      <jsp:getProperty> print a property
      <jsp:forward> + <jsp:param>  go back to the form when the bean is invalid
      <jsp:include>     reuse the fee table fragment
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<% request.setCharacterEncoding("UTF-8"); %>
<jsp:useBean id="enroll" class="com.sandeeprsuthar.ajt.unit7.bean.EnrollmentBean" scope="session"/>
<%-- Unticked checkboxes send nothing, so reset them before copying the new values --%>
<jsp:setProperty name="enroll" property="student" value="false"/>
<jsp:setProperty name="enroll" property="addons" value="<%= new String[0] %>"/>
<jsp:setProperty name="enroll" property="*"/>

<c:if test="${not enroll.valid}">
    <c:set var="errors" value="${enroll.errors}" scope="request"/>
    <jsp:forward page="j05-bean-form.jsp">
        <jsp:param name="from" value="result"/>
    </jsp:forward>
</c:if>

<c:set var="pageTitle" value="J05 Enrollment summary"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card" style="max-width:760px;margin:auto">
    <h1>Enrollment summary</h1>
    <table>
        <tr><th>Name (&lt;jsp:getProperty&gt;)</th><td><jsp:getProperty name="enroll" property="name"/></td></tr>
        <tr><th>Email (EL)</th><td><c:out value="${enroll.email}"/></td></tr>
        <tr><th>Age</th><td>${enroll.age}</td></tr>
        <tr><th>Course</th><td>${enroll.courseTitle}</td></tr>
        <tr><th>Mode</th><td>${enroll.mode}</td></tr>
        <tr><th>Add-ons</th><td><c:forEach var="a" items="${enroll.addons}" varStatus="s">${a}${s.last ? '' : ', '}</c:forEach>
            <c:if test="${empty enroll.addons}">none</c:if></td></tr>
        <tr><th>Student?</th><td>${enroll.student ? 'Yes' : 'No'}</td></tr>
    </table>
    <jsp:include page="WEB-INF/jspf/fee-table.jsp"/>
    <a class="btn secondary" href="j05-bean-form.jsp">Edit</a>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
