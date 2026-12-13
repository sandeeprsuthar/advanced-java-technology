<%--
    P01 - JavaBean as the model, used directly from a JSP.
    <jsp:useBean> creates (or finds) the bean, <jsp:setProperty property="*"> copies every
    matching request parameter into the bean's setters, and EL reads the getters.
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="P01 JavaBean"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<jsp:useBean id="student" class="com.sandeeprsuthar.ajt.unit5.model.StudentBean" scope="request"/>
<jsp:setProperty name="student" property="*"/>

<div class="card">
    <h1>P01 - JavaBean as a Model</h1>
    <p class="muted">Fill the form. The JSP creates a <code>StudentBean</code> and the container calls
        <code>setRollNo()</code>, <code>setName()</code>... for every matching parameter name.</p>
    <form method="post">
        <div class="row">
            <div><label>Roll no</label><input name="rollNo" value="${student.rollNo}" placeholder="22IT001"></div>
            <div><label>Name</label><input name="name" value="<c:out value='${student.name}'/>"></div>
            <div><label>Email</label><input name="email" value="<c:out value='${student.email}'/>"></div>
            <div><label>Branch</label>
                <select name="branch">
                    <c:forEach var="b" items="IT,CE,EC,ME,CL">
                        <option ${student.branch == b ? 'selected' : ''}>${b}</option>
                    </c:forEach>
                </select></div>
            <div><label>CGPA</label><input name="cgpa" type="number" step="0.01" value="${student.cgpa}"></div>
        </div>
        <button>Create bean</button>
    </form>
</div>

<c:if test="${pageContext.request.method == 'POST'}">
    <div class="card">
        <h2>The bean after &lt;jsp:setProperty property="*"&gt;</h2>
        <table>
            <tr><th>Property</th><th>&lt;jsp:getProperty&gt;</th><th>EL</th></tr>
            <tr><td>rollNo</td><td><jsp:getProperty name="student" property="rollNo"/></td><td>${student.rollNo}</td></tr>
            <tr><td>name</td><td><c:out value="${student.name}"/></td><td><c:out value="${student.name}"/></td></tr>
            <tr><td>email</td><td><c:out value="${student.email}"/></td><td><c:out value="${student.email}"/></td></tr>
            <tr><td>branch</td><td><jsp:getProperty name="student" property="branch"/></td><td>${student.branch}</td></tr>
            <tr><td>cgpa (String converted to double)</td><td><jsp:getProperty name="student" property="cgpa"/></td><td>${student.cgpa}</td></tr>
            <tr><td>grade (derived, read-only)</td><td>-</td><td><b>${student.grade}</b></td></tr>
        </table>
        <c:set var="errors" value="${student.validate()}"/>
        <c:choose>
            <c:when test="${empty errors}"><div class="msg ok">Valid bean: business rules in the model passed.</div></c:when>
            <c:otherwise>
                <div class="msg err">The model's validate() found problems:
                    <ul><c:forEach var="e" items="${errors}"><li>${e.key}: ${e.value}</li></c:forEach></ul></div>
            </c:otherwise>
        </c:choose>
    </div>
</c:if>

<div class="card">
    <h2>JavaBean rules</h2>
    <ol>
        <li>Public class with a public no-argument constructor</li>
        <li>Private fields exposed through <code>getXxx()</code>/<code>setXxx()</code> (<code>isXxx()</code> for boolean)</li>
        <li>Implements <code>Serializable</code> so it can live in a session</li>
        <li>Holds data and business rules (validation, derived values) - no HTML and no HTTP code</li>
    </ol>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
