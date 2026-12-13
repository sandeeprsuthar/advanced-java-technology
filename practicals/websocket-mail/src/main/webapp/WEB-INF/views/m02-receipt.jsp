<%-- M02 - fee receipt form view. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="M02 Fee receipt"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="e" value="${requestScope.errors}"/>
<div class="card" style="max-width:760px;margin:auto">
    <h1>M02 - E-mail a fee receipt</h1>
    <p class="muted">HTML e-mail + plain-text alternative, 2 attachments (CSV and printable HTML), CC to a parent, BCC to accounts@example.com.</p>
    <c:if test="${not empty e}"><div class="msg err">Please correct ${e.size()} field(s).</div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/m02/receipt">
        <div class="row">
            <div><label>Student name</label><input name="name" value="<c:out value='${param.name}'/>"><small style="color:#b91c1c">${e.name}</small></div>
            <div><label>Enrollment no.</label><input name="enrollment" placeholder="22IT001" value="<c:out value='${param.enrollment}'/>"><small style="color:#b91c1c">${e.enrollment}</small></div>
            <div><label>Student email (To)</label><input name="email" type="email" value="<c:out value='${param.email}'/>"><small style="color:#b91c1c">${e.email}</small></div>
            <div><label>Parent email (CC, optional)</label><input name="parentEmail" type="email" value="<c:out value='${param.parentEmail}'/>"><small style="color:#b91c1c">${e.parentEmail}</small></div>
        </div>
        <label>Paid for</label>
        <select name="item">
            <option value="">-- choose --</option>
            <c:forEach var="f" items="${fees}">
                <option value="${f.key}" ${param.item == f.key ? 'selected' : ''}>${f.key} - <fmt:formatNumber value="${f.value}" type="currency" currencySymbol="Rs. "/></option>
            </c:forEach>
        </select><small style="color:#b91c1c">${e.item}</small>
        <label>Payment mode</label>
        <c:forEach var="m" items="UPI,Card,Net banking,Cash">
            <label style="display:inline;font-weight:normal;margin-right:12px"><input type="radio" name="mode" value="${m}" ${param.mode == m ? 'checked' : ''}> ${m}</label>
        </c:forEach>
        <div><small style="color:#b91c1c">${e.mode}</small></div>
        <div><button>Generate and e-mail receipt</button></div>
    </form>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
