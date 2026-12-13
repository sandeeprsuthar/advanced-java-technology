<%--
    P02 (Model 1) - ONE JSP reads the request, validates, calculates and displays.
    It works, but Java and HTML are mixed, the logic cannot be reused or unit-tested,
    and designers and developers keep editing the same file.
    Compare with /p02/emi (Model 2 / MVC).
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="P02 Model 1"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>P02 - Model 1: EMI calculator in a single JSP</h1>
    <form>
        <div class="row">
            <div><label>Loan amount (Rs.)</label><input name="amount" value="${empty param.amount ? 500000 : param.amount}"></div>
            <div><label>Interest rate (% per year)</label><input name="rate" value="${empty param.rate ? 9.5 : param.rate}"></div>
            <div><label>Months</label><input name="months" value="${empty param.months ? 60 : param.months}"></div>
        </div>
        <button>Calculate</button>
    </form>
<%
    // ---- Business logic inside the view: this is what MVC removes ----
    String a = request.getParameter("amount");
    if (a != null) {
        try {
            double p = Double.parseDouble(a);
            double r = Double.parseDouble(request.getParameter("rate")) / 12 / 100;
            int n = Integer.parseInt(request.getParameter("months"));
            double f = Math.pow(1 + r, n);
            double emi = p * r * f / (f - 1);
%>
            <div class="msg ok">Monthly EMI: <b>Rs. <%= String.format("%,.2f", emi) %></b>,
                total interest Rs. <%= String.format("%,.2f", emi * n - p) %></div>
<%
        } catch (Exception e) {
%>
            <div class="msg err">Invalid input</div>
<%
        }
    }
%>
    <p class="muted">Now open the <a href="${pageContext.request.contextPath}/p02/emi?amount=500000&rate=9.5&months=60">Model 2 (MVC) version</a>
        - same result, but the JSP contains no Java code.</p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
