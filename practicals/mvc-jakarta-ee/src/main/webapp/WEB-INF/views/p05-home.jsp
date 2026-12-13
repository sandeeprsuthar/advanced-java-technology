<%-- P05 - home view. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="P05 Front Controller"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="app" value="${pageContext.request.contextPath}/app"/>
<div class="card">
    <h1>P05 - Front Controller + Command</h1>
    <div class="msg info">${message}</div>
    <p>Every link below goes to the SAME servlet (<code>/app/*</code>), which chooses an action:</p>
    <ul>
        <li><a href="${app}/products">/app/products</a> - all products</li>
        <li><a href="${app}/products?category=Books">/app/products?category=Books</a> - filtered</li>
        <li><a href="${app}/product?id=1">/app/product?id=1</a> - product details</li>
        <li><a href="${app}/product?id=999">/app/product?id=999</a> - not found (404)</li>
        <li><a href="${app}/offers">/app/offers</a> - no action registered (404)</li>
    </ul>
    <pre>Browser -> FrontController (/app/*)
             -> actions.get(pathInfo)   [Command]
             -> action.execute()        returns "products"
             -> view resolver           "/WEB-INF/views/p05-" + view + ".jsp"
             -> forward</pre>
    <p class="muted">Dispatch: ${dispatchInfo}</p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
