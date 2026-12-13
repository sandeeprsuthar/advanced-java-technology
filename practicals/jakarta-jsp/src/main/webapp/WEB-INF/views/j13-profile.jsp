<%-- J13 - profile view (data from MySQL through the controller). Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="ajt" uri="https://sandeeprsuthar.dev/ajt/tags" %>
<c:set var="pageTitle" value="My profile"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card" style="max-width:720px;margin:auto">
    <div style="display:flex;gap:18px;align-items:center">
        <div style="width:72px;height:72px;border-radius:50%;background:#1e3a8a;color:#fff;display:flex;align-items:center;justify-content:center;font-size:28px">${profile.initials}</div>
        <div><h1 style="margin:0"><c:out value="${profile.fullName}"/></h1><span class="muted">@${profile.username}</span></div>
    </div>
    <p>Profile ${profile.completeness}% complete</p>
    <div style="background:#e5e7eb;border-radius:6px;height:10px"><div style="width:${profile.completeness}%;background:#16a34a;height:10px;border-radius:6px"></div></div>
    <table style="margin-top:16px">
        <tr><th>Email</th><td><c:out value="${profile.email}"/></td></tr>
        <tr><th>Phone</th><td><c:choose><c:when test="${empty profile.phone}"><span class="muted">not added</span></c:when><c:otherwise><ajt:mask value="${profile.phone}"/></c:otherwise></c:choose></td></tr>
        <tr><th>City</th><td><c:out value="${profile.city}" default="not added"/></td></tr>
        <tr><th>About me</th><td><c:out value="${profile.bio}" default="not added"/></td></tr>
        <tr><th>Last updated</th><td><fmt:formatDate value="${profile.updatedAt}" pattern="dd MMM yyyy, hh:mm a"/></td></tr>
    </table>
    <a class="btn" href="${pageContext.request.contextPath}/j13/profile/edit">Edit profile</a>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
