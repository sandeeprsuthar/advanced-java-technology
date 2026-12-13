<%-- P05 - product detail view. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="P05 Product"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1><c:out value="${product.name}"/></h1>
    <p><span class="badge">${product.category}</span></p>
    <p><c:out value="${product.description}"/></p>
    <p>Price: <b>Rs. <fmt:formatNumber value="${product.price}" pattern="#,##,##0.00"/></b>
       (Rs. <fmt:formatNumber value="${product.priceWithGst}" pattern="#,##,##0.00"/> incl. 18% GST)</p>
    <c:choose>
        <c:when test="${product.inStock}"><div class="msg ok">In stock: ${product.stock} available</div></c:when>
        <c:otherwise><div class="msg err">Currently out of stock</div></c:otherwise>
    </c:choose>
    <p class="muted">Dispatch: ${dispatchInfo} &middot; <a href="${pageContext.request.contextPath}/app/products">All products</a></p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
