<%--
    J04 - The 9 implicit objects: available in every JSP without being declared.
      request      HttpServletRequest       response   HttpServletResponse
      out          JspWriter                session    HttpSession
      application  ServletContext           config     ServletConfig
      pageContext  PageContext              page       this (the servlet object)
      exception    Throwable (only in pages with isErrorPage="true", see j03-error.jsp)
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%
    // response: add a header and a cookie
    response.setHeader("X-Powered-By-Student", "sandeeprsuthar");
    // session: count this user's visits
    Integer v = (Integer) session.getAttribute("j04Visits");
    session.setAttribute("j04Visits", v == null ? 1 : v + 1);
    // application: count everyone's visits
    synchronized (application) {
        Integer all = (Integer) application.getAttribute("j04All");
        application.setAttribute("j04All", all == null ? 1 : all + 1);
    }
    // pageContext: store an attribute in PAGE scope
    pageContext.setAttribute("pageNote", "stored with pageContext.setAttribute()");
%>
<c:set var="pageTitle" value="J04 Implicit objects"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>J04 - Implicit objects</h1>
    <table>
        <tr><th>Object</th><th>Type</th><th>Used here for</th><th>Result</th></tr>
        <tr><td>request</td><td>HttpServletRequest</td><td>method, IP, browser</td>
            <td><%= request.getMethod() %> from <%= request.getRemoteAddr() %>, <%= request.getHeader("User-Agent") == null ? "-" : request.getHeader("User-Agent").split(" ")[0] %></td></tr>
        <tr><td>response</td><td>HttpServletResponse</td><td>added header</td><td>X-Powered-By-Student: sandeeprsuthar</td></tr>
        <tr><td>out</td><td>JspWriter</td><td>write text directly</td><td><% out.print("written with out.print()"); %></td></tr>
        <tr><td>session</td><td>HttpSession</td><td>your visits</td><td><%= session.getAttribute("j04Visits") %></td></tr>
        <tr><td>application</td><td>ServletContext</td><td>everyone's visits, server</td><td><%= application.getAttribute("j04All") %> &middot; <%= application.getServerInfo() %></td></tr>
        <tr><td>config</td><td>ServletConfig</td><td>servlet name, init-param from web.xml</td>
            <td><%= config.getServletName() %> &middot; owner = <%= config.getInitParameter("owner") %></td></tr>
        <tr><td>pageContext</td><td>PageContext</td><td>page-scope attribute; access to all others</td><td><%= pageContext.getAttribute("pageNote") %></td></tr>
        <tr><td>page</td><td>Object (this)</td><td>the generated servlet</td><td><%= page.getClass().getSimpleName() %></td></tr>
        <tr><td>exception</td><td>Throwable</td><td>only in error pages</td><td><a href="j03-divide.jsp?a=100&amp;b=0">see j03-error.jsp</a></td></tr>
    </table>
    <h2>The same values with EL implicit objects (no Java)</h2>
    <table>
        <tr><td><code>${'${'}pageContext.request.method}</code></td><td>${pageContext.request.method}</td></tr>
        <tr><td><code>${'${'}sessionScope.j04Visits}</code></td><td>${sessionScope.j04Visits}</td></tr>
        <tr><td><code>${'${'}applicationScope.j04All}</code></td><td>${applicationScope.j04All}</td></tr>
        <tr><td><code>${'${'}pageScope.pageNote}</code></td><td>${pageScope.pageNote}</td></tr>
        <tr><td><code>${'${'}header['User-Agent']}</code></td><td><c:out value="${header['User-Agent']}"/></td></tr>
    </table>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
