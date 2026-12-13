<%--
    J08 - Collection and Map management using a JavaBean in JSP.
    The bean (session scope) owns a List and two Maps. This page changes them only with
    <jsp:setProperty> and displays them only with EL + <c:forEach> - no Java code.
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setCharacterEncoding("UTF-8"); %>
<jsp:useBean id="lib" class="com.sandeeprsuthar.ajt.unit7.bean.LibraryBean" scope="session"/>

<c:if test="${pageContext.request.method == 'POST'}">
    <jsp:setProperty name="lib" property="genre" param="genre"/>
    <jsp:setProperty name="lib" property="addBook" param="title"/>
    <jsp:setProperty name="lib" property="removeBook" param="remove"/>
    <jsp:setProperty name="lib" property="updatePages" param="update"/>
    <jsp:setProperty name="lib" property="clear" param="clear"/>
    <c:redirect url="/j08-collections.jsp"/>
</c:if>

<c:set var="pageTitle" value="J08 Collections and maps"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>J08 - My reading list (List + Map in a JavaBean)</h1>
    <form method="post" class="row">
        <div><label>Book title</label><input name="title" required></div>
        <div><label>Genre</label><select name="genre"><option>Programming</option><option>Biography</option><option>Fiction</option><option>Self-help</option></select></div>
        <div><button>Add book</button></div>
    </form>

    <h2>List&lt;String&gt; books - ${lib.count} item(s), ${lib.totalPages} pages read</h2>
    <table>
        <tr><th>#</th><th>Title</th><th>Pages read (Map lookup)</th><th>Update</th><th></th></tr>
        <c:forEach var="b" items="${lib.books}" varStatus="s">
            <tr>
                <td>${s.count}</td>
                <td><c:out value="${b}"/> <c:if test="${s.first}"><span class="badge">first</span></c:if><c:if test="${s.last}"><span class="badge">last</span></c:if></td>
                <td>${lib.pagesRead[b]}</td>
                <td><form method="post" style="display:flex;gap:6px">
                        <input type="hidden" name="update" id="u${s.index}" value="">
                        <input type="number" min="0" style="width:90px" onchange="document.getElementById('u${s.index}').value='<c:out value="${b}"/>|'+this.value">
                        <button class="btn small">Save</button></form></td>
                <td><form method="post"><input type="hidden" name="remove" value="<c:out value='${b}'/>"><button class="btn small danger">Remove</button></form></td>
            </tr>
        </c:forEach>
        <c:if test="${empty lib.books}"><tr><td colspan="5">The list is empty.</td></tr></c:if>
    </table>

    <h2>Map&lt;String, Integer&gt; pagesRead - iterated as entries</h2>
    <p><c:forEach var="e" items="${lib.pagesRead}">
        <span class="badge" style="margin:2px"><c:out value="${e.key}"/> = ${e.value}</span>
    </c:forEach></p>

    <h2>Map&lt;String, List&lt;String&gt;&gt; byGenre - nested forEach</h2>
    <ul><c:forEach var="g" items="${lib.byGenre}">
        <li><b>${g.key}</b> (${g.value.size()}):
            <c:forEach var="t" items="${g.value}" varStatus="s"><c:out value="${t}"/>${s.last ? '' : ', '}</c:forEach></li>
    </c:forEach></ul>

    <form method="post"><input type="hidden" name="clear" value="yes"><button class="btn danger small">Clear all</button></form>
    <pre>&lt;jsp:setProperty name="lib" property="addBook" param="title"/&gt;   -> lib.setAddBook(request.getParameter("title"))
&lt;c:forEach var="e" items="${'${'}lib.pagesRead}"&gt; ${'${'}e.key} = ${'${'}e.value}   -> Map.Entry</pre>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
