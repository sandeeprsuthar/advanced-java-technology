<%-- Outbox: one e-mail, parsed back with Jakarta Mail. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="E-mail #${mail.id}"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<div class="card">
    <p><a href="${ctx}/mail/outbox">&larr; Outbox</a> &middot; <a href="${ctx}/mail/outbox/eml?id=${mail.id}">Download .eml</a></p>
    <h1><c:out value="${parsed.subject}"/></h1>
    <table>
        <tr><th>From</th><td><c:out value="${parsed.from}"/></td></tr>
        <tr><th>To</th><td><c:out value="${mail.to_addr}"/></td></tr>
        <c:if test="${not empty mail.cc}"><tr><th>CC</th><td><c:out value="${mail.cc}"/></td></tr></c:if>
        <c:if test="${not empty mail.bcc}"><tr><th>BCC</th><td><c:out value="${mail.bcc}"/> <small class="muted">(not visible to the other recipients)</small></td></tr></c:if>
        <c:if test="${not empty parsed.replyTo}"><tr><th>Reply-To</th><td><c:out value="${parsed.replyTo}"/></td></tr></c:if>
        <tr><th>Content-Type</th><td><code><c:out value="${fn:substringBefore(parsed.contentType, ';')}"/></code></td></tr>
        <tr><th>Attachments</th><td><c:forEach var="a" items="${parsed.attachments}"><div><c:out value="${a}"/></div></c:forEach><c:if test="${empty parsed.attachments}">none</c:if></td></tr>
    </table>
    <c:if test="${not empty parsed.html}">
        <h2>HTML version</h2>
        <%-- sandbox: the e-mail's HTML cannot run scripts; links open in a new tab --%>
        <iframe sandbox="allow-popups allow-popups-to-escape-sandbox" style="width:100%;height:380px;border:1px solid #e5e7eb;border-radius:8px"
                srcdoc="&lt;base target=&quot;_blank&quot;&gt;${fn:escapeXml(parsed.html)}"></iframe>
    </c:if>
    <h2>Plain-text version</h2>
    <pre style="white-space:pre-wrap"><c:out value="${parsed.text}"/></pre>
    <details><summary>Raw MIME source</summary><pre style="white-space:pre-wrap;font-size:12px"><c:out value="${mail.raw_eml}"/></pre></details>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
