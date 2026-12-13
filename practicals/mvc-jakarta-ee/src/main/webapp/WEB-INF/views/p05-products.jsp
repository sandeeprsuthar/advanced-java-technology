<%-- P05 - product list view. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="P05 Products"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="app" value="${pageContext.request.contextPath}/app"/>
<div class="card">
    <h1>Products ${empty param.category ? '' : '- '.concat(param.category)}</h1>
    <p>Category:
        <a href="${app}/products">All</a>
        <c:forEach var="cat" items="${categories}"> | <a href="${app}/products?category=${cat}">${cat}</a></c:forEach>
    </p>
    <table>
        <tr><th>Product</th><th>Category</th><th>Price</th><th>With GST</th><th>Stock</th></tr>
        <c:forEach var="p" items="${products}">
            <tr>
                <td><a href="${app}/product?id=${p.id}"><c:out value="${p.name}"/></a></td>
                <td>${p.category}</td>
                <td><fmt:formatNumber value="${p.price}" pattern="#,##,##0.00"/></td>
                <td><fmt:formatNumber value="${p.priceWithGst}" pattern="#,##,##0.00"/></td>
                <td>${p.inStock ? p.stock : '<span class="badge CRITICAL">Out of stock</span>'}</td>
            </tr>
        </c:forEach>
    </table>
    <p class="muted">Dispatch: ${dispatchInfo} &middot; <a href="${app}/home">Back</a></p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
