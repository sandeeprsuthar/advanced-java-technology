<%--
    J11 - JSTL SQL tags (prefix sql, uri jakarta.tags.sql):
      setDataSource, query, update, param, transaction
    The connection details come from db.properties (loaded by AppConfigListener into
    application scope as "db"), so the password is not typed in the page.

    NOTE: SQL inside JSP is fine for prototypes and admin screens. Real applications keep SQL
    in DAO classes behind a servlet controller (MVC, see J13).
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sql" uri="jakarta.tags.sql" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<% request.setCharacterEncoding("UTF-8"); %>

<sql:setDataSource var="shopDb" driver="${applicationScope.db['db.driver']}" url="${applicationScope.db['db.url']}"
                   user="${applicationScope.db['db.user']}" password="${applicationScope.db['db.password']}"/>

<%-- ===== Write operations (POST) ===== --%>
<c:if test="${pageContext.request.method == 'POST'}">
    <c:catch var="dbError">
        <c:choose>
            <c:when test="${param.action == 'add'}">
                <sql:update dataSource="${shopDb}" var="added">
                    INSERT INTO product (name, category, price, stock) VALUES (?, ?, ?, ?)
                    <sql:param value="${param.name}"/>
                    <sql:param value="${param.category}"/>
                    <sql:param value="${param.price}"/>
                    <sql:param value="${param.stock}"/>
                </sql:update>
                <c:set var="flash" value="${added} product added" scope="session"/>
            </c:when>
            <c:when test="${param.action == 'restock'}">
                <sql:update dataSource="${shopDb}" var="updated">
                    UPDATE product SET stock = stock + ? WHERE id = ?
                    <sql:param value="${param.qty}"/>
                    <sql:param value="${param.id}"/>
                </sql:update>
                <c:set var="flash" value="Restocked (${updated} row updated)" scope="session"/>
            </c:when>
            <c:when test="${param.action == 'order'}">
                <%-- Both statements succeed or both are rolled back --%>
                <sql:transaction dataSource="${shopDb}">
                    <sql:update var="reduced">
                        UPDATE product SET stock = stock - ? WHERE id = ? AND stock >= ?
                        <sql:param value="${param.qty}"/>
                        <sql:param value="${param.id}"/>
                        <sql:param value="${param.qty}"/>
                    </sql:update>
                    <c:if test="${reduced == 0}">
                        <%-- An exception inside <sql:transaction> makes JSTL roll the whole transaction back --%>
                        <% if (true) throw new IllegalStateException("Not enough stock for this order"); %>
                    </c:if>
                    <sql:update>
                        INSERT INTO product_order (product_id, quantity, customer) VALUES (?, ?, ?)
                        <sql:param value="${param.id}"/>
                        <sql:param value="${param.qty}"/>
                        <sql:param value="${param.customer}"/>
                    </sql:update>
                </sql:transaction>
                <c:set var="flash" value="Order placed in one transaction" scope="session"/>
            </c:when>
        </c:choose>
    </c:catch>
    <c:choose>
        <c:when test="${not empty dbError}">
            <c:set var="flash" value="Rolled back / failed: ${dbError.message}" scope="session"/>
            <c:set var="flashType" value="err" scope="session"/>
        </c:when>
        <c:otherwise><c:set var="flashType" value="ok" scope="session"/></c:otherwise>
    </c:choose>
    <c:redirect url="/j11-jstl-sql.jsp"/>
</c:if>

<%-- ===== Read operations ===== --%>
<sql:query dataSource="${shopDb}" var="products">
    SELECT id, name, category, price, stock FROM product
    WHERE (? = '' OR category = ?) AND name LIKE ?
    ORDER BY category, name
    <sql:param value="${empty param.category ? '' : param.category}"/>
    <sql:param value="${empty param.category ? '' : param.category}"/>
    <sql:param value="%${param.q}%"/>
</sql:query>
<sql:query dataSource="${shopDb}" var="orders">
    SELECT o.id, p.name, o.quantity, o.customer, o.ordered_at FROM product_order o JOIN product p ON p.id = o.product_id
    ORDER BY o.id DESC LIMIT 5
</sql:query>

<c:set var="pageTitle" value="J11 JSTL SQL"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>J11 - JSTL SQL tags: mini inventory</h1>
    <form class="row">
        <div><label>Search name</label><input name="q" value="<c:out value='${param.q}'/>"></div>
        <div><label>Category</label><select name="category"><option value="">All</option>
            <c:forEach var="c" items="Books,Electronics,Apparel"><option ${param.category == c ? 'selected' : ''}>${c}</option></c:forEach></select></div>
        <div><button>sql:query</button></div>
    </form>
    <p class="muted">${products.rowCount} row(s). Columns: <c:forEach var="col" items="${products.columnNames}">${col} </c:forEach></p>
    <table>
        <tr><th>Id</th><th>Name</th><th>Category</th><th>Price</th><th>Stock</th><th>Restock</th><th>Order (transaction)</th></tr>
        <c:forEach var="row" items="${products.rows}">
            <tr>
                <td>${row.id}</td><td><c:out value="${row.name}"/></td><td>${row.category}</td>
                <td><fmt:formatNumber value="${row.price}" pattern="#,##,##0.00"/></td>
                <td>${row.stock == 0 ? '<span class="badge CRITICAL">0</span>' : row.stock}</td>
                <td><form method="post" style="display:flex;gap:4px"><input type="hidden" name="action" value="restock"><input type="hidden" name="id" value="${row.id}">
                    <input name="qty" type="number" min="1" value="5" style="width:65px"><button class="btn small">+</button></form></td>
                <td><form method="post" style="display:flex;gap:4px"><input type="hidden" name="action" value="order"><input type="hidden" name="id" value="${row.id}">
                    <input name="qty" type="number" min="1" value="1" style="width:60px"><input name="customer" value="sandeep" style="width:90px">
                    <button class="btn small">Buy</button></form></td>
            </tr>
        </c:forEach>
    </table>
</div>
<div class="card">
    <h2>sql:update - add a product</h2>
    <form method="post" class="row"><input type="hidden" name="action" value="add">
        <div><label>Name</label><input name="name" required></div>
        <div><label>Category</label><select name="category"><option>Books</option><option>Electronics</option><option>Apparel</option></select></div>
        <div><label>Price</label><input name="price" type="number" step="0.01" min="1" required></div>
        <div><label>Stock</label><input name="stock" type="number" min="0" value="10" required></div>
        <div><button>Add</button></div>
    </form>
    <h2>Latest orders</h2>
    <table>
        <tr><th>#</th><th>Product</th><th>Qty</th><th>Customer</th><th>When</th></tr>
        <c:forEach var="o" items="${orders.rows}">
            <tr><td>${o.id}</td><td><c:out value="${o.name}"/></td><td>${o.quantity}</td><td><c:out value="${o.customer}"/></td>
                <td><fmt:formatDate value="${o.ordered_at}" pattern="dd MMM, hh:mm a"/></td></tr>
        </c:forEach>
        <c:if test="${orders.rowCount == 0}"><tr><td colspan="5">No orders yet. Buy something above, or buy more than the stock to see a rollback.</td></tr></c:if>
    </table>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
