<%--
    J10 - JSTL formatting (fmt) and functions (fn) tags, used to build a fee receipt.
      fmt: setLocale, formatNumber (currency, percent, pattern), parseNumber, formatDate, parseDate
      fn : length, toUpperCase, toLowerCase, substring, contains, startsWith, indexOf, replace,
           split, join, trim, escapeXml
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:useBean id="now" class="java.util.Date"/>
<c:set var="pageTitle" value="J10 fmt and fn"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="studentName" value="  sandeep r. suthar  "/>
<c:set var="enrollment" value="22IT001"/>
<c:set var="tuition" value="${empty param.fee ? 125000 : param.fee}"/>
<c:set var="hostel" value="48500.5"/>
<c:set var="scholarship" value="0.25"/>
<div class="card">
    <h1>J10 - Fee receipt with fmt and fn</h1>
    <fmt:setLocale value="en_IN"/>
    <table>
        <tr><th>Receipt no</th><td>RCPT-${fn:substring(enrollment, 0, 2)}-<fmt:formatDate value="${now}" pattern="yyyyMMddHHmm"/></td></tr>
        <tr><th>Date</th><td><fmt:formatDate value="${now}" type="both" dateStyle="long" timeStyle="short"/></td></tr>
        <tr><th>Name</th><td>${fn:toUpperCase(fn:trim(studentName))} (${fn:length(fn:trim(studentName))} characters)</td></tr>
        <tr><th>Branch</th><td>${fn:contains(enrollment, 'IT') ? 'Information Technology' : 'Other'}</td></tr>
        <tr><th>Tuition</th><td><fmt:formatNumber value="${tuition}" type="currency"/></td></tr>
        <tr><th>Hostel</th><td><fmt:formatNumber value="${hostel}" type="currency"/></td></tr>
        <tr><th>Scholarship</th><td><fmt:formatNumber value="${scholarship}" type="percent"/> of tuition =
            - <fmt:formatNumber value="${tuition * scholarship}" type="currency"/></td></tr>
        <tr><th>Total payable</th><th><fmt:formatNumber value="${tuition + hostel - tuition * scholarship}" type="currency"/></th></tr>
        <tr><th>Same total, custom pattern</th><td>Rs. <fmt:formatNumber value="${tuition + hostel - tuition * scholarship}" pattern="#,##,##0.00"/></td></tr>
    </table>
    <form><label>Try another tuition fee</label><input name="fee" value="${tuition}" style="width:160px"> <button>Recalculate</button></form>

    <h2>The same amount in other locales</h2>
    <c:set var="amount" value="1234567.891"/>
    <table>
        <c:forEach var="loc" items="en_IN,en_US,de_DE,ja_JP">
            <fmt:setLocale value="${loc}"/>
            <tr><td>${loc}</td><td><fmt:formatNumber value="${amount}" type="currency"/></td>
                <td><fmt:formatDate value="${now}" dateStyle="full"/></td></tr>
        </c:forEach>
    </table>
    <fmt:setLocale value="en_IN"/>

    <h2>Parsing</h2>
    <fmt:parseNumber var="parsed" value="1,25,000.50" pattern="#,##,##0.00"/>
    <fmt:parseDate var="dob" value="15-08-2004" pattern="dd-MM-yyyy"/>
    <p>"1,25,000.50" &rarr; ${parsed} (a number, + 1 = ${parsed + 1})
       &middot; "15-08-2004" &rarr; <fmt:formatDate value="${dob}" pattern="EEEE, d MMMM yyyy"/></p>

    <h2>More functions</h2>
    <c:set var="skills" value="java,jsp,servlet,jstl"/>
    <c:set var="skillArr" value="${fn:split(skills, ',')}"/>
    <table>
        <tr><td><code>fn:split + fn:length</code></td><td>${fn:length(skillArr)} skills</td></tr>
        <tr><td><code>fn:join(arr, ' | ')</code></td><td>${fn:join(skillArr, ' | ')}</td></tr>
        <tr><td><code>fn:replace(skills, ',', ', ')</code></td><td>${fn:replace(skills, ',', ', ')}</td></tr>
        <tr><td><code>fn:startsWith(enrollment, '22')</code></td><td>${fn:startsWith(enrollment, '22')} (admitted in 2022)</td></tr>
        <tr><td><code>fn:indexOf(skills, 'jsp')</code></td><td>${fn:indexOf(skills, 'jsp')}</td></tr>
        <tr><td><code>fn:escapeXml('&lt;i&gt;hi&lt;/i&gt;')</code></td><td>${fn:escapeXml('<i>hi</i>')}</td></tr>
    </table>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
