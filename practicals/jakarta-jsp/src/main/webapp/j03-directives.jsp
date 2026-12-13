<%--
    J03 - Directives:  <%@ page ... %>   <%@ include file="..." %>   <%@ taglib ... %>
    Also compares the include DIRECTIVE (static, at translation time) with the
    <jsp:include> ACTION (dynamic, at request time), and shows errorPage / isErrorPage.
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8"
         pageEncoding="UTF-8"
         import="java.util.Locale, java.text.NumberFormat"
         session="true"
         buffer="16kb"
         autoFlush="true"
         isELIgnored="false"
         errorPage="j03-error.jsp"
         info="J03 directives demo by sandeeprsuthar" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="J03 Directives"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>J03 - Directives</h1>
    <h2>1. page directive attributes used on this page</h2>
    <table>
        <tr><th>Attribute</th><th>Value</th><th>Effect</th></tr>
        <tr><td>import</td><td>java.util.Locale, java.text.NumberFormat</td>
            <td>Rs. 1234567.5 formatted: <%= NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN")).format(1234567.5) %></td></tr>
        <tr><td>contentType / pageEncoding</td><td>text/html; UTF-8</td><td>Gujarati: &#2716;&#2759;&#2733;&#2728;&#2759;&#2735; works</td></tr>
        <tr><td>session</td><td>true</td><td>the implicit <code>session</code> object exists (id <%= session.getId().substring(0, 8) %>...)</td></tr>
        <tr><td>buffer / autoFlush</td><td>16kb / true</td><td>output is buffered before sending</td></tr>
        <tr><td>isELIgnored</td><td>false</td><td>EL works: 7 &times; 6 = ${7 * 6}</td></tr>
        <tr><td>errorPage</td><td>j03-error.jsp</td><td>uncaught exceptions go there (try below)</td></tr>
        <tr><td>info</td><td><%= getServletInfo() %></td><td>text returned by getServletInfo()</td></tr>
    </table>

    <h2>2. include directive vs &lt;jsp:include&gt; action</h2>
    <table>
        <tr><th></th><th><code>&lt;%@ include file="..." %&gt;</code></th><th><code>&lt;jsp:include page="..."/&gt;</code></th></tr>
        <tr><td>When</td><td>Translation time (copy-paste of source)</td><td>Request time (runs the other page)</td></tr>
        <tr><td>Result</td><td>One servlet</td><td>Two servlets</td></tr>
        <tr><td>Parameters</td><td>No</td><td>Yes, with &lt;jsp:param&gt;</td></tr>
        <tr><td>Change in included file</td><td>Parent must be re-translated</td><td>Visible immediately</td></tr>
        <tr><td>Used here for</td><td>header.jspf and footer.jspf</td><td>the clock below</td></tr>
    </table>
    <jsp:include page="WEB-INF/jspf/clock.jsp">
        <jsp:param name="city" value="Nadiad"/>
    </jsp:include>

    <h2>3. taglib directive</h2>
    <p><code>&lt;%@ taglib prefix="c" uri="jakarta.tags.core" %&gt;</code> makes <code>&lt;c:...&gt;</code> tags available.
        The <b>uri</b> is matched against the &lt;uri&gt; in a TLD file (see J12 for our own TLD).</p>

    <h2>4. errorPage and isErrorPage</h2>
    <form action="j03-divide.jsp"><div class="row">
        <div><label>Total fees</label><input name="a" value="120000"></div>
        <div><label>Number of instalments</label><input name="b" value="0"></div></div>
        <button>Divide (0 causes an exception)</button></form>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
