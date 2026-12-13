<%-- Home page: Unit 8 practicals (WebSocket and Jakarta Mail). Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Practicals"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<div class="card">
    <h1>Unit 8 - Jakarta EE WebSocket and Jakarta Mail API</h1>
    <p class="muted">Database <code>ajt_unit8</code> (run <code>database/setup.sql</code> first). Mail mode:
        <b>${applicationScope.mailMode}</b> - see <code>mail.properties</code>.</p>
    <h2>WebSocket - two-way communication channel</h2>
    <table>
        <tr><th>#</th><th>Practical</th><th>Concepts</th><th>Level</th></tr>
        <tr><td>W01</td><td><a href="${ctx}/w01-echo.jsp">Echo endpoint</a></td><td>@ServerEndpoint, @OnOpen/@OnMessage/@OnClose/@OnError, JavaScript WebSocket API, close codes</td><td>Basic</td></tr>
        <tr><td>W02</td><td><a href="${ctx}/w02-live-score.jsp">Live cricket score</a></td><td>Server push, broadcast to many clients, async send, scheduled timer, auto-reconnect</td><td>Intermediate</td></tr>
        <tr><td>W03</td><td><a href="${ctx}/w03-chat.jsp">Group chat (Lab 11)</a></td><td>Rooms with @PathParam, Encoder/Decoder, JSON, online list, typing, private messages, MySQL history</td><td>Advanced</td></tr>
        <tr><td>W04</td><td><a href="${ctx}/w04-poll.jsp">Live classroom poll</a></td><td>Configurator + HttpSession in an endpoint, one vote per browser, live results</td><td>Real world</td></tr>
    </table>
    <h2>Jakarta Mail</h2>
    <table>
        <tr><th>#</th><th>Practical</th><th>Concepts</th><th>Level</th></tr>
        <tr><td>M01</td><td><a href="${ctx}/m01/contact">Contact form</a></td><td>Session, MimeMessage, Transport, plain text, Reply-To, honeypot, header-injection check</td><td>Basic</td></tr>
        <tr><td>M02</td><td><a href="${ctx}/m02/receipt">Fee receipt e-mail</a></td><td>HTML + text alternative, attachments (MimeMultipart), CC and BCC</td><td>Intermediate</td></tr>
        <tr><td>M03</td><td><a href="${ctx}/m03/register">Sign-up with e-mail verification (Lab 12)</a></td><td>Mail integrated into the app: secure token link, 24 h expiry, background sending, login only when verified</td><td>Advanced</td></tr>
        <tr><td>M04</td><td><a href="${ctx}/m04/forgot">Forgot password with OTP</a></td><td>6-digit OTP, hashed, 10 min expiry, 3 attempts, rate limit, "password changed" alert</td><td>Real world</td></tr>
        <tr><td>-</td><td><a href="${ctx}/mail/outbox">Outbox</a></td><td>Every e-mail built by the app; reads the MIME message back (parsing), .eml download</td><td>Tool</td></tr>
    </table>
    <p class="muted">Demo login: <b>sandeep@example.com / Java@123</b></p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
