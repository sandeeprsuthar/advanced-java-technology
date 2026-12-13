<%-- J14 - marksheet view: no Java code, only EL and JSTL. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:useBean id="today" class="java.util.Date"/>
<c:set var="pageTitle" value="J14 Result portal"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="base" value="${pageContext.request.contextPath}/j14/result"/>
<div class="card">
    <h1>J14 - Semester result</h1>
    <form action="${base}" style="display:flex;gap:10px;align-items:end">
        <div><label>Enrollment number</label><input name="enrollment" value="<c:out value='${param.enrollment}'/>" placeholder="22IT001"></div>
        <button>View result</button>
    </form>
    <c:if test="${not empty error}"><div class="msg err" style="margin-top:12px"><c:out value="${error}"/></div></c:if>
</div>

<c:if test="${not empty result}">
<div class="card">
    <h2 style="text-align:center">STATEMENT OF GRADES - SEMESTER ${result.semester}</h2>
    <table>
        <tr><th>Name</th><td>${fn:toUpperCase(result.name)}</td><th>Enrollment</th><td>${result.enrollment}</td></tr>
        <tr><th>Branch</th><td>${result.branch == 'IT' ? 'Information Technology' : result.branch}</td><th>Class rank</th><td>${result.rank} of ${fn:length(ranking)}</td></tr>
    </table>
    <table>
        <tr><th>Code</th><th>Subject</th><th>Credits</th><th>Internal /40</th><th>External /60</th><th>Total /100</th><th>Grade</th></tr>
        <c:forEach var="s" items="${result.subjects}">
            <tr style="${s.passed ? '' : 'background:#fee2e2'}">
                <td>${s.code}</td><td>${s.name}</td><td>${s.credits}</td><td>${s.internal}</td>
                <td>${s.external}<c:if test="${s.external < 24}"> <span class="badge CRITICAL">below 24</span></c:if></td>
                <td>${s.total}</td>
                <td><c:choose>
                    <c:when test="${s.gradePoint >= 9}"><span class="badge RESOLVED">${s.grade}</span></c:when>
                    <c:when test="${s.gradePoint == 0}"><span class="badge CRITICAL">${s.grade}</span></c:when>
                    <c:otherwise><span class="badge">${s.grade}</span></c:otherwise>
                </c:choose></td>
            </tr>
        </c:forEach>
        <tr><th colspan="2">Total</th><th>${result.totalCredits}</th><th colspan="2"></th><th>${result.totalMarks} / ${result.maxMarks}</th><th></th></tr>
    </table>
    <table>
        <tr><th>Percentage</th><td><fmt:formatNumber value="${result.percentage}" maxFractionDigits="2" minFractionDigits="2"/>%</td>
            <th>SGPA</th><td><b><fmt:formatNumber value="${result.sgpa}" minFractionDigits="2"/></b></td>
            <th>Result</th><td><b style="color:${result.passed ? '#166534' : '#991b1b'}">${result.resultClass}</b></td></tr>
    </table>
    <p class="muted">Generated on <fmt:formatDate value="${today}" pattern="dd MMMM yyyy"/>. SGPA = &Sigma;(credits &times; grade point) / &Sigma;credits.</p>
</div>
</c:if>

<div class="card">
    <h2>Class ranking</h2>
    <table>
        <tr><th>Rank</th><th>Enrollment</th><th>Name</th><th>SGPA</th><th>%</th><th>Status</th></tr>
        <c:forEach var="r" items="${ranking}">
            <tr style="${r.enrollment == result.enrollment ? 'background:#eef2ff' : ''}">
                <td>${r.rank}<c:if test="${r.rank == 1}"> &#127942;</c:if></td>
                <td><a href="${base}?enrollment=${r.enrollment}">${r.enrollment}</a></td><td>${r.name}</td>
                <td><fmt:formatNumber value="${r.sgpa}" minFractionDigits="2"/></td>
                <td><fmt:formatNumber value="${r.percentage}" maxFractionDigits="1"/></td>
                <td>${r.passed ? 'Pass' : 'Fail'}</td>
            </tr>
        </c:forEach>
    </table>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
