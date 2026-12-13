<%-- J13 - edit form; errors come from the model's validate(). Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Edit profile"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<div class="card" style="max-width:720px;margin:auto">
    <h1>Edit my information</h1>
    <c:if test="${not empty errors}"><div class="msg err">${errors.size()} field(s) need attention.</div></c:if>
    <form method="post" action="${ctx}/j13/profile/edit">
        <label>Username (cannot change)</label><input value="${profile.username}" disabled>
        <div class="row">
            <div><label>Full name</label><input name="fullName" value="<c:out value='${profile.fullName}'/>">
                <span style="color:#b91c1c;font-size:13px">${errors.fullName}</span></div>
            <div><label>Email</label><input name="email" value="<c:out value='${profile.email}'/>">
                <span style="color:#b91c1c;font-size:13px">${errors.email}</span></div>
            <div><label>Mobile</label><input name="phone" value="<c:out value='${profile.phone}'/>">
                <span style="color:#b91c1c;font-size:13px">${errors.phone}</span></div>
            <div><label>City</label><input name="city" value="<c:out value='${profile.city}'/>">
                <span style="color:#b91c1c;font-size:13px">${errors.city}</span></div>
        </div>
        <label>About me (max 300)</label><textarea name="bio" rows="3" maxlength="300"><c:out value="${profile.bio}"/></textarea>
        <span style="color:#b91c1c;font-size:13px">${errors.bio}</span>
        <div><button>Save</button> <a class="btn secondary" href="${ctx}/j13/profile">Cancel</a></div>
    </form>
</div>
<div class="card" style="max-width:720px;margin:auto">
    <h2>Change password</h2>
    <form method="post" action="${ctx}/j13/profile/password" class="row">
        <div><label>Current</label><input type="password" name="oldPassword"></div>
        <div><label>New (6+)</label><input type="password" name="newPassword"></div>
        <div><label>Confirm</label><input type="password" name="confirm"></div>
        <div><button>Change</button></div>
    </form>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
