<%--
    J07 - Expression Language (EL):  ${expression}
    Operators, the empty operator, ternary, . and [] access, bean / list / array / map
    properties, method calls, and the EL implicit objects. EL is null-safe: a missing value
    prints as nothing instead of throwing NullPointerException.
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:useBean id="student" class="com.sandeeprsuthar.ajt.unit7.bean.StudentBean" scope="request"/>
<c:set var="pageTitle" value="J07 Expression Language"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="fees" value="125000"/>
<div class="card">
    <h1>J07 - Expression Language</h1>
    <p><a href="j07-el.jsp?city=Nadiad&amp;skill=Java&amp;skill=JSP&amp;q=%3Cscript%3E">Reload with parameters</a></p>

    <h2>1. Operators</h2>
    <table>
        <tr><th>Expression</th><th>Result</th></tr>
        <tr><td><code>${'${'}10 + 5 * 2}</code></td><td>${10 + 5 * 2}</td></tr>
        <tr><td><code>${'${'}17 / 4}</code> and <code>${'${'}17 div 4}</code></td><td>${17 / 4} (always decimal)</td></tr>
        <tr><td><code>${'${'}17 % 4}</code> and <code>${'${'}17 mod 4}</code></td><td>${17 mod 4}</td></tr>
        <tr><td><code>${'${'}fees > 100000}</code> / <code>gt</code></td><td>${fees gt 100000}</td></tr>
        <tr><td><code>${'${'}student.cgpa >= 8 and student.semester == 5}</code></td><td>${student.cgpa >= 8 and student.semester eq 5}</td></tr>
        <tr><td><code>${'${'}not student.hostel}</code></td><td>${not student.hostel}</td></tr>
        <tr><td><code>${'${'}student.cgpa >= 9 ? 'Distinction' : 'First class'}</code></td><td>${student.cgpa >= 9 ? 'Distinction' : 'First class'}</td></tr>
        <tr><td><code>${'${'}'Hello ' += student.name}</code> (string concat, EL 3.0+)</td><td>${'Hello ' += student.name}</td></tr>
        <tr><td><code>${'${'}empty param.city}</code></td><td>${empty param.city}</td></tr>
        <tr><td><code>${'${'}empty student.middleName}</code> (null is empty)</td><td>${empty student.middleName}</td></tr>
    </table>

    <h2>2. Beans, nested beans, lists, arrays and maps</h2>
    <table>
        <tr><td><code>${'${'}student.name}</code> calls getName()</td><td>${student.name}</td></tr>
        <tr><td><code>${'${'}student.address.city}</code> nested</td><td>${student.address.city}, ${student.address.state} - ${student.address.pin}</td></tr>
        <tr><td><code>${'${'}student.skills[0]}</code> list index</td><td>${student.skills[0]}</td></tr>
        <tr><td><code>${'${'}student.skills.size()}</code> method call</td><td>${student.skills.size()}</td></tr>
        <tr><td><code>${'${'}student.semesterMarks[2]}</code> array</td><td>${student.semesterMarks[2]}</td></tr>
        <tr><td><code>${'${'}student.marks.AJT}</code> map with dot</td><td>${student.marks.AJT}</td></tr>
        <tr><td><code>${'${'}student.marks['DBMS']}</code> map with []</td><td>${student.marks['DBMS']}</td></tr>
        <tr><td><code>${'${'}student.marks.containsKey('OS')}</code></td><td>${student.marks.containsKey('OS')}</td></tr>
        <tr><td><code>${'${'}student.skills[10]}</code> out of range</td><td>"${student.skills[10]}" (no exception)</td></tr>
    </table>

    <h2>3. EL implicit objects</h2>
    <table>
        <tr><td><code>${'${'}param.city}</code></td><td><c:out value="${param.city}" default="(not sent)"/></td></tr>
        <tr><td><code>${'${'}paramValues.skill[1]}</code></td><td><c:out value="${paramValues.skill[1]}" default="(not sent)"/></td></tr>
        <tr><td><code>${'${'}header['User-Agent']}</code></td><td><c:out value="${header['User-Agent']}"/></td></tr>
        <tr><td><code>${'${'}cookie.JSESSIONID.value}</code></td><td>${cookie.JSESSIONID.value}</td></tr>
        <tr><td><code>${'${'}initParam.institute}</code> (context-param)</td><td>${initParam.institute}</td></tr>
        <tr><td><code>${'${'}pageContext.request.contextPath}</code></td><td>${pageContext.request.contextPath}</td></tr>
        <tr><td><code>${'${'}applicationScope.appName}</code></td><td>${applicationScope.appName}</td></tr>
    </table>

    <h2>4. Escaping user input</h2>
    <p>Parameter q = <code>&lt;script&gt;</code>. Printed with <code>&lt;c:out&gt;</code>: <b><c:out value="${param.q}"/></b>
        &middot; Plain <code>${'${'}param.q}</code> would insert raw HTML, so always use <code>&lt;c:out&gt;</code> (or <code>fn:escapeXml</code>) for user data.</p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
