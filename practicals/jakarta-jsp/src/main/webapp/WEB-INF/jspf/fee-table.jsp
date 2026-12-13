<%-- J05 - fee breakdown, included with <jsp:include>; reads the same session-scoped bean. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:useBean id="enroll" class="com.sandeeprsuthar.ajt.unit7.bean.EnrollmentBean" scope="session"/>
<h2>Fee (calculated by the bean)</h2>
<table>
    <tr><td>Course fee</td><td>Rs. <fmt:formatNumber value="${enroll.baseFee}" pattern="#,##,##0"/></td></tr>
    <tr><td>Add-ons</td><td>Rs. <fmt:formatNumber value="${enroll.addonFee}" pattern="#,##,##0"/></td></tr>
    <tr><td>Discounts</td><td>- Rs. <fmt:formatNumber value="${enroll.discount}" pattern="#,##,##0"/></td></tr>
    <tr><th>Total payable</th><th>Rs. <fmt:formatNumber value="${enroll.total}" pattern="#,##,##0"/></th></tr>
</table>
