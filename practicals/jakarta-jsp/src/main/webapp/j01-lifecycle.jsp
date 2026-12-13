<%--
    J01 - JSP life cycle and phases.
    A JSP is turned into a servlet by the container (Jasper in Tomcat):
      1. Translation  : j01-lifecycle.jsp  ->  j01_002dlifecycle_jsp.java
      2. Compilation  : .java -> .class
      3. Loading + instantiation
      4. jspInit()          once
      5. _jspService()      for every request (your HTML + scriptlets end up here)
      6. jspDestroy()       once, when the app stops
    Steps 1-2 happen only on the first request or after the JSP file changes.
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" import="java.time.LocalDateTime, java.time.format.DateTimeFormatter" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%!
    // Declarations become FIELDS and METHODS of the generated servlet class
    private String initTime;
    private final java.util.concurrent.atomic.AtomicInteger hits = new java.util.concurrent.atomic.AtomicInteger();

    @Override
    public void jspInit() {
        initTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm:ss a"));
        getServletContext().log("J01 jspInit() called");
    }

    @Override
    public void jspDestroy() {
        getServletContext().log("J01 jspDestroy() called after " + hits.get() + " requests");
    }
%>
<c:set var="pageTitle" value="J01 JSP life cycle"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>J01 - JSP life cycle</h1>
    <table>
        <tr><th>Generated servlet class</th><td><code><%= this.getClass().getName() %></code></td></tr>
        <tr><th>Its parent class</th><td><code><%= this.getClass().getSuperclass().getName() %></code></td></tr>
        <tr><th>jspInit() ran at</th><td><%= initTime %></td></tr>
        <tr><th>_jspService() calls (this request is #)</th><td><b><%= hits.incrementAndGet() %></b></td></tr>
        <tr><th>Thread</th><td><%= Thread.currentThread().getName() %></td></tr>
    </table>
    <h2>Phases</h2>
    <pre>  j01-lifecycle.jsp
        │ 1. translation (Jasper)       only when the JSP is new or changed
        ▼
  j01_002dlifecycle_jsp.java   (extends HttpJspBase -> HttpServlet)
        │ 2. compilation
        ▼
  .class ── 3. load + instantiate ── 4. jspInit() once
                                        5. _jspService(request, response)  every request
                                        6. jspDestroy() once</pre>
    <p class="muted">Refresh: the counter grows but jspInit time stays the same. Edit and save this file:
        the container re-translates it, so jspInit runs again. Tomcat keeps the generated .java in
        <code>work/Catalina/localhost/unit7-jsp/org/apache/jsp/</code>.</p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
