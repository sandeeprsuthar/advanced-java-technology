<%-- M01 - contact form view. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="M01 Contact us"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="e" value="${requestScope.errors}"/>
<div class="card" style="max-width:720px;margin:auto">
    <h1>M01 - Contact the college office</h1>
    <p class="muted">Sends a plain-text e-mail to the office (Reply-To = you) and an HTML acknowledgement to you.</p>
    <c:if test="${not empty e}"><div class="msg err">Please correct ${e.size()} field(s).</div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/m01/contact">
        <div class="row">
            <div><label>Your name</label><input name="name" value="<c:out value='${param.name}'/>"><small style="color:#b91c1c">${e.name}</small></div>
            <div><label>Your email</label><input name="email" type="email" value="<c:out value='${param.email}'/>"><small style="color:#b91c1c">${e.email}</small></div>
        </div>
        <label>Department</label>
        <select name="department">
            <option value="">-- choose --</option>
            <c:forEach var="d" items="Admissions,Exams,Placement,Accounts">
                <option ${param.department == d ? 'selected' : ''}>${d}</option>
            </c:forEach>
        </select><small style="color:#b91c1c">${e.department}</small>
        <label>Subject</label><input name="subject" maxlength="100" value="<c:out value='${param.subject}'/>"><small style="color:#b91c1c">${e.subject}</small>
        <label>Message</label><textarea name="message" rows="5" maxlength="2000"><c:out value="${param.message}"/></textarea><small style="color:#b91c1c">${e.message}</small>
        <%-- honeypot: hidden from people, but spam bots fill every field --%>
        <div style="position:absolute;left:-9999px" aria-hidden="true"><label>Website</label><input name="website" tabindex="-1" autocomplete="off"></div>
        <div><button>Send message</button></div>
    </form>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
