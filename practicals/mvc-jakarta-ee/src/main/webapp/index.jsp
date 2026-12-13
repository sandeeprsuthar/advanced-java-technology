<%-- Home page: list of Unit 5 practicals and an overview of Jakarta EE components. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Practicals"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<div class="card">
    <h1>Unit 5 - Introduction to MVC, Java EE and Jakarta EE components</h1>
    <p class="muted">JavaBean as the model, Servlet as the controller, JSP as the view, plus the Decorator,
        MVC and Chain of Responsibility design patterns. Database: MySQL <code>ajt_unit5</code>.</p>
    <table>
        <tr><th>#</th><th>Practical</th><th>Concepts</th><th>Level</th></tr>
        <tr><td>P01</td><td><a href="${ctx}/p01-javabean.jsp">JavaBean as a model</a></td><td>Bean rules, &lt;jsp:useBean&gt;, setProperty "*", derived properties, validation in the model</td><td>Basic</td></tr>
        <tr><td>P02</td><td><a href="${ctx}/p02-model1.jsp">Model 1</a> vs <a href="${ctx}/p02/emi?amount=500000&rate=9.5&months=60">Model 2 (MVC)</a></td><td>Loan EMI calculator written both ways</td><td>Basic</td></tr>
        <tr><td>P03</td><td><a href="${ctx}/p03/students">MVC with MySQL: student directory</a></td><td>Controller + DAO + JSTL view, search and filter</td><td>Intermediate</td></tr>
        <tr><td>P04</td><td><a href="${ctx}/p04/students">MVC CRUD: student management</a></td><td>Create/read/update/delete, validation, Post-Redirect-Get, flash messages</td><td>Intermediate</td></tr>
        <tr><td>P05</td><td><a href="${ctx}/app/home">Front Controller + Command</a></td><td>One servlet for /app/*, action map, view resolver (how Spring MVC works)</td><td>Advanced</td></tr>
        <tr><td>P06</td><td><a href="${ctx}/p06/wall">Decorator: request &amp; response wrappers</a></td><td>HttpServletRequestWrapper (XSS cleaning), HttpServletResponseWrapper (banner, word masking)</td><td>Advanced</td></tr>
        <tr><td>P07</td><td><a href="${ctx}/p07/secure/dashboard">Chain of Responsibility</a> &middot; <a href="${ctx}/p07/register">register</a></td><td>Filter chain (log &rarr; auth &rarr; admin), hand-written validation chain</td><td>Advanced</td></tr>
        <tr><td>P08</td><td><a href="${ctx}/p08/tickets">Capstone: help-desk ticket system</a></td><td>MVC + DAO + routing chain + decorator + login filter</td><td>Real world</td></tr>
    </table>
    <p class="muted">Logins: admin / admin123 &middot; sandeep / java123 &middot; l1agent / agent123</p>
</div>

<div class="card">
    <h2>MVC architecture</h2>
    <pre>  Browser ──request──▶ CONTROLLER (Servlet)  ── reads parameters, validates, calls the model
                              │
                              ▼
                         MODEL (JavaBean + DAO + business logic) ◀──▶ MySQL
                              │  request.setAttribute("data", ...)
                              ▼
  Browser ◀──HTML──── VIEW (JSP + EL + JSTL)  ── only displays the data</pre>
</div>

<div class="card">
    <h2>Java EE &rarr; Jakarta EE: main components</h2>
    <p class="muted">Java EE moved to the Eclipse Foundation in 2017 and became Jakarta EE. From Jakarta EE 9 the
        package names changed from <code>javax.*</code> to <code>jakarta.*</code>; Tomcat 10+ needs the new names.</p>
    <table>
        <tr><th>Component</th><th>Package</th><th>Purpose</th><th>Unit</th></tr>
        <tr><td>Servlet</td><td><code>jakarta.servlet</code></td><td>Handle HTTP requests (controller)</td><td>5, 6</td></tr>
        <tr><td>Server Pages (JSP)</td><td><code>jakarta.servlet.jsp</code></td><td>HTML templates (view)</td><td>5, 7</td></tr>
        <tr><td>Expression Language</td><td><code>jakarta.el</code></td><td><code>${'${'}bean.property}</code> in pages</td><td>7</td></tr>
        <tr><td>Standard Tag Library</td><td><code>jakarta.tags.core</code></td><td>&lt;c:forEach&gt;, &lt;c:if&gt; ... (no Java in JSP)</td><td>7</td></tr>
        <tr><td>WebSocket</td><td><code>jakarta.websocket</code></td><td>Two-way real-time communication</td><td>8</td></tr>
        <tr><td>Mail</td><td><code>jakarta.mail</code></td><td>Send e-mail</td><td>8</td></tr>
        <tr><td>Persistence (JPA)</td><td><code>jakarta.persistence</code></td><td>Object-relational mapping</td><td>-</td></tr>
        <tr><td>CDI</td><td><code>jakarta.inject</code></td><td>Dependency injection</td><td>-</td></tr>
        <tr><td>RESTful Web Services</td><td><code>jakarta.ws.rs</code></td><td>REST APIs</td><td>-</td></tr>
    </table>
    <p class="muted">Tomcat is a web container: it implements Servlet, JSP, EL and WebSocket. Full application
        servers (GlassFish, Payara, WildFly) implement the whole platform.</p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
