<%--
    J09 - JSTL core tags (prefix c, uri jakarta.tags.core):
      set, out, remove, if, choose/when/otherwise, forEach, forTokens, url, param, import, redirect, catch
    Arrays, collections and maps are all iterated with <c:forEach>.
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" import="java.util.*" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%
    // Sample data (normally a servlet would put these in request scope)
    request.setAttribute("weekdays", new String[]{"Mon", "Tue", "Wed", "Thu", "Fri", "Sat"});
    request.setAttribute("toppers", Arrays.asList("Priya Mehta", "Sneha Joshi", "Sandeep R. Suthar"));
    Map<String, Integer> seats = new LinkedHashMap<>();
    seats.put("IT", 120); seats.put("CE", 180); seats.put("EC", 60); seats.put("ME", 0);
    request.setAttribute("seats", seats);
%>
<%-- c:redirect must run before anything is written --%>
<c:if test="${param.go == 'home'}"><c:redirect url="/index.jsp"/></c:if>

<c:set var="pageTitle" value="J09 JSTL core"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>J09 - JSTL core tags</h1>

    <h2>c:set, c:out, c:remove</h2>
    <c:set var="college" value="DDU Nadiad"/>
    <c:set var="visits" value="${empty sessionScope.visits ? 1 : sessionScope.visits + 1}" scope="session"/>
    <jsp:useBean id="profile" class="java.util.HashMap" scope="page"/>
    <c:set target="${profile}" property="city" value="Nadiad"/>
    <p>college = <c:out value="${college}"/> &middot; session visits = ${visits}
       &middot; map set with target/property: city = ${profile.city}</p>
    <p>c:out with default: <c:out value="${param.nickname}" default="(no nickname sent)"/>
       &middot; escapeXml="true" (default): <c:out value="<b>bold?</b>"/></p>
    <c:set var="temp" value="delete me"/><c:remove var="temp"/>
    <p>after c:remove, temp is empty: ${empty temp}</p>

    <h2>c:if and c:choose / c:when / c:otherwise</h2>
    <c:set var="marks" value="${empty param.marks ? 73 : param.marks}"/>
    <form style="display:flex;gap:8px;align-items:end"><div><label>Marks</label><input name="marks" value="${marks}" style="width:100px"></div><button>Check</button></form>
    <c:if test="${marks >= 40}"><span class="badge RESOLVED">Pass</span></c:if>
    <c:if test="${marks < 40}"><span class="badge CRITICAL">Fail</span></c:if>
    Grade:
    <c:choose>
        <c:when test="${marks >= 85}"><b>AA</b> - outstanding</c:when>
        <c:when test="${marks >= 70}"><b>BB</b> - very good</c:when>
        <c:when test="${marks >= 55}"><b>CC</b> - good</c:when>
        <c:when test="${marks >= 40}"><b>DD</b> - pass</c:when>
        <c:otherwise><b>FF</b> - repeat the exam</c:otherwise>
    </c:choose>

    <h2>c:forEach</h2>
    <p>Number range with step: <c:forEach var="i" begin="0" end="100" step="20">${i} </c:forEach></p>
    <p>Array: <c:forEach var="d" items="${weekdays}" varStatus="s">${d}${s.last ? '' : ' | '}</c:forEach></p>
    <table>
        <tr><th>index</th><th>count</th><th>first?</th><th>last?</th><th>List item</th></tr>
        <c:forEach var="t" items="${toppers}" varStatus="s">
            <tr><td>${s.index}</td><td>${s.count}</td><td>${s.first}</td><td>${s.last}</td><td>${t}</td></tr>
        </c:forEach>
    </table>
    <table>
        <tr><th>Branch (key)</th><th>Seats (value)</th></tr>
        <c:forEach var="e" items="${seats}">
            <tr><td>${e.key}</td><td>${e.value == 0 ? 'Full' : e.value}</td></tr>
        </c:forEach>
    </table>
    <p>Only part of a list (begin=1 end=1): <c:forEach var="t" items="${toppers}" begin="1" end="1">${t}</c:forEach></p>

    <h2>c:forTokens</h2>
    <c:set var="csv" value="Java,JSP,Servlet;JSTL,EL"/>
    <p>Split "${csv}" on comma and semicolon:
        <c:forTokens var="tok" items="${csv}" delims=",;"><span class="badge">${tok}</span> </c:forTokens></p>

    <h2>c:url and c:param</h2>
    <c:url var="searchUrl" value="/j09-jstl-core.jsp">
        <c:param name="nickname" value="Sandy & Co"/>
        <c:param name="marks" value="91"/>
    </c:url>
    <p>c:url adds the context path and encodes parameters: <a href="${searchUrl}"><code>${searchUrl}</code></a></p>

    <h2>c:import</h2>
    <div class="msg info"><c:import url="/WEB-INF/jspf/notice.html"/></div>

    <h2>c:redirect</h2>
    <p><a href="${pageContext.request.contextPath}/j09-jstl-core.jsp?go=home">Redirect to the home page</a> (a <code>&lt;c:redirect&gt;</code> at the top of this page)</p>

    <h2>c:catch</h2>
    <c:catch var="problem">
        <c:set var="bad" value="${Integer.parseInt('abc')}"/>
    </c:catch>
    <c:if test="${not empty problem}"><div class="msg err">Caught: ${problem}</div></c:if>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
