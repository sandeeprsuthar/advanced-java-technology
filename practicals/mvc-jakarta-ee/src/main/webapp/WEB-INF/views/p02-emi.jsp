<%--
    P02 (Model 2) - VIEW only. It reads the "loan" model that the controller placed in
    request scope and formats it. No Java code. Kept under WEB-INF so a browser cannot
    open it directly; it is reached only through the controller.
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="P02 Model 2 EMI"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>P02 - Model 2 (MVC): EMI calculator</h1>
    <form action="${pageContext.request.contextPath}/p02/emi">
        <div class="row">
            <div><label>Loan amount (Rs.)</label><input name="amount" value="${empty param.amount ? 500000 : param.amount}"></div>
            <div><label>Interest rate (% per year)</label><input name="rate" value="${empty param.rate ? 9.5 : param.rate}"></div>
            <div><label>Months</label><input name="months" value="${empty param.months ? 60 : param.months}"></div>
        </div>
        <button>Calculate</button>
    </form>
    <c:if test="${not empty error}"><div class="msg err" style="margin-top:12px">${error}</div></c:if>
</div>

<c:if test="${not empty loan}">
<fmt:setLocale value="en_IN"/>
<div class="card">
    <h2>Result</h2>
    <table>
        <tr><th>Monthly EMI</th><td><b><fmt:formatNumber value="${loan.emi}" type="currency" currencySymbol="Rs. "/></b></td></tr>
        <tr><th>Total interest</th><td><fmt:formatNumber value="${loan.totalInterest}" type="currency" currencySymbol="Rs. "/></td></tr>
        <tr><th>Total payment</th><td><fmt:formatNumber value="${loan.totalPayment}" type="currency" currencySymbol="Rs. "/></td></tr>
    </table>
    <h2>First 12 months</h2>
    <table>
        <tr><th>Month</th><th>EMI</th><th>Interest</th><th>Principal</th><th>Balance</th></tr>
        <c:forEach var="r" items="${loan.schedule}">
            <tr><td>${r.month}</td>
                <td><fmt:formatNumber value="${r.emi}" pattern="#,##,##0.00"/></td>
                <td><fmt:formatNumber value="${r.interest}" pattern="#,##,##0.00"/></td>
                <td><fmt:formatNumber value="${r.principal}" pattern="#,##,##0.00"/></td>
                <td><fmt:formatNumber value="${r.balance}" pattern="#,##,##0.00"/></td></tr>
        </c:forEach>
    </table>
</div>
</c:if>

<div class="card">
    <h2>Model 1 vs Model 2</h2>
    <table>
        <tr><th></th><th>Model 1 (p02-model1.jsp)</th><th>Model 2 / MVC (this page)</th></tr>
        <tr><td>Who handles the request?</td><td>The JSP</td><td>A servlet (controller)</td></tr>
        <tr><td>Where is the logic?</td><td>Scriptlets in the JSP</td><td>EmiCalculator (model)</td></tr>
        <tr><td>Can logic be unit-tested?</td><td>No</td><td>Yes, it is a plain Java class</td></tr>
        <tr><td>Suitable for</td><td>Tiny pages</td><td>Every real application</td></tr>
    </table>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
