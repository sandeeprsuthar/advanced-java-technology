<%--
    P06 - Comment wall view. Messages are stored already HTML-escaped by the decorator,
    so they are printed with ${...} (escaping again would show &lt; to the user).
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="P06 Decorator"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>P06 - Decorator pattern: request and response wrappers</h1>
    <p>Try posting <code>&lt;script&gt;alert('hacked')&lt;/script&gt; Nice    work!</code>
        or a message containing the word <i>stupid</i>.</p>
    <form method="post" action="${pageContext.request.contextPath}/p06/wall">
        <div class="row">
            <div><label>Your name</label><input name="author" maxlength="60"></div>
            <div style="grid-column: span 2"><label>Message</label><input name="message" maxlength="400"></div>
        </div>
        <button>Post</button>
    </form>
    <p class="muted">The servlet received a <code>${wrapperClass}</code>, not the original request.</p>
</div>

<div class="card">
    <h2>Latest posts</h2>
    <c:if test="${not empty error}"><div class="msg err">${error}</div></c:if>
    <c:forEach var="p" items="${posts}">
        <p><b>${p.author}</b> <span class="muted"><fmt:formatDate value="${p.createdAt}" pattern="dd MMM yyyy, hh:mm a"/></span><br>${p.message}</p>
    </c:forEach>
    <c:if test="${empty posts}"><p class="muted">No posts yet.</p></c:if>
</div>

<div class="card">
    <h2>How it works</h2>
    <pre>Request  -> ResponseDecoratorFilter -> SanitizeFilter -> WallController -> p06-wall.jsp
                 wraps the RESPONSE        wraps the REQUEST
Response <- banner added, words masked  <-------------------------------- HTML written</pre>
    <p>Both wrappers <b>implement the same interface</b> as the object they wrap and <b>forward</b> every call,
        overriding only what they want to change - the definition of the Decorator pattern.
        Java I/O works the same way: <code>new BufferedReader(new InputStreamReader(in))</code>.</p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
