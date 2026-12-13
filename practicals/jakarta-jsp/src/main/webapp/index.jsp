<%-- Home page: list of Unit 7 practicals (JSP and JSTL). Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Practicals"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<div class="card">
    <h1>Unit 7 - JSP and JSTL</h1>
    <p class="muted">Basic &rarr; advanced practicals. Database: <code>ajt_unit7</code> (run <code>database/setup.sql</code> first).</p>
    <table>
        <tr><th>#</th><th>Practical</th><th>Concepts</th><th>Level</th></tr>
        <tr><td>J01</td><td><a href="${ctx}/j01-lifecycle.jsp">JSP lifecycle</a></td><td>Translation &rarr; compilation &rarr; jspInit &rarr; _jspService &rarr; jspDestroy, hit counter</td><td>Basic</td></tr>
        <tr><td>J02</td><td><a href="${ctx}/j02-scripting.jsp">Scripting elements</a></td><td>Declaration, expression, scriptlet, JSP vs HTML comments</td><td>Basic</td></tr>
        <tr><td>J03</td><td><a href="${ctx}/j03-directives.jsp">Directives &amp; standard actions</a></td><td>page / include / taglib, errorPage, &lt;jsp:include&gt;, &lt;jsp:param&gt;, &lt;jsp:forward&gt;</td><td>Basic</td></tr>
        <tr><td>J04</td><td><a href="${ctx}/j04-implicit-objects.jsp?course=AJT">Implicit objects</a></td><td>request, response, session, application, config, out, pageContext, page, exception</td><td>Basic</td></tr>
        <tr><td>J05</td><td><a href="${ctx}/j05-bean-form.jsp">Lab 9: JSP + JavaBean course enrollment</a></td><td>useBean, setProperty "*", getProperty, validation, fee calculation</td><td>Intermediate</td></tr>
        <tr><td>J06</td><td><a href="${ctx}/j06-scopes.jsp">The four scopes</a></td><td>page, request, session, application, forward vs redirect</td><td>Intermediate</td></tr>
        <tr><td>J07</td><td><a href="${ctx}/j07-el.jsp?city=Nadiad&amp;skill=Java&amp;skill=SQL">Expression Language</a></td><td>Dot/bracket, nested beans, lists, maps, arrays, operators, empty, implicit EL objects</td><td>Intermediate</td></tr>
        <tr><td>J08</td><td><a href="${ctx}/j08-collections.jsp">Collections &amp; maps in a bean</a></td><td>Library manager: List and Map in a session bean, grouping, stats</td><td>Intermediate</td></tr>
        <tr><td>J09</td><td><a href="${ctx}/j09-jstl-core.jsp">JSTL core tags</a></td><td>set, out, if, choose, forEach, forTokens, url, param, import, redirect, catch, remove</td><td>Intermediate</td></tr>
        <tr><td>J10</td><td><a href="${ctx}/j10-jstl-fmt-fn.jsp">JSTL fmt &amp; functions</a></td><td>Fee receipt: currency, dates, locales, fn:length / split / join / contains...</td><td>Intermediate</td></tr>
        <tr><td>J11</td><td><a href="${ctx}/j11-jstl-sql.jsp">JSTL SQL tags with MySQL</a></td><td>setDataSource, query, update, param, transaction (commit and rollback)</td><td>Advanced</td></tr>
        <tr><td>J12</td><td><a href="${ctx}/j12-custom-tags.jsp">Custom tags, TLD &amp; tag files</a></td><td>SimpleTagSupport, attributes, body content, uri/prefix, .tld, .tag</td><td>Advanced</td></tr>
        <tr><td>J13</td><td><a href="${ctx}/j13/profile">Lab 10: MVC profile editor</a></td><td>User views and edits own MySQL record; validation; change password</td><td>Real world</td></tr>
        <tr><td>J14</td><td><a href="${ctx}/j14/result?enrollment=22IT001">University result portal</a></td><td>Marksheet with grades, SGPA, pass/fail rules, class ranking (EL + JSTL only)</td><td>Real world</td></tr>
    </table>
    <p class="muted">J13 logins: sandeep / java123 &middot; priya / priya123</p>
</div>
<div class="card">
    <h2>What happens to a JSP</h2>
    <pre>hello.jsp ──(1) translation──▶ hello_jsp.java ──(2) compilation──▶ hello_jsp.class
     ──(3) load + instantiate ──▶ (4) jspInit() once ──▶ (5) _jspService() for EVERY request ──▶ (6) jspDestroy() on undeploy
Steps 1-4 run only for the first request or after the .jsp file changes.</pre>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
