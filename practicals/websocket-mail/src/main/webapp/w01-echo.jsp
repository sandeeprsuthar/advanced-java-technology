<%-- W01 - First WebSocket client: connect, send, receive, close. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="W01 Echo"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>W01 - WebSocket echo</h1>
    <p>Status: <b id="status">not connected</b></p>
    <button id="connect">Connect</button>
    <button id="disconnect" class="secondary" disabled>Disconnect</button>
    <form id="form" style="display:flex;gap:8px;margin-top:10px">
        <input id="text" placeholder="Type a message or /time, /upper hi, /reverse java, /count, /bye" autocomplete="off" disabled>
        <button id="send" disabled>Send</button>
    </form>
    <div id="log" class="log" style="margin-top:12px"></div>
</div>
<div class="card">
    <h2>HTTP vs WebSocket</h2>
    <pre>HTTP       browser ──request──▶ server ──response──▶ browser        (connection done; server cannot speak first)
WebSocket  browser ──GET + "Upgrade: websocket"──▶ server ──101 Switching Protocols──▶
           then ONE open connection: both sides send messages at any time (full duplex, low overhead)</pre>
    <table>
        <tr><th>JavaScript (browser)</th><th>Java (server, jakarta.websocket)</th></tr>
        <tr><td><code>new WebSocket(url)</code></td><td><code>@ServerEndpoint("/ws/echo")</code> + <code>@OnOpen</code></td></tr>
        <tr><td><code>ws.send(text)</code></td><td><code>@OnMessage</code> receives it</td></tr>
        <tr><td><code>ws.onmessage</code></td><td><code>session.getBasicRemote().sendText(...)</code> or return a String</td></tr>
        <tr><td><code>ws.close()</code> / <code>ws.onclose</code></td><td><code>@OnClose</code>, <code>session.close(new CloseReason(...))</code></td></tr>
        <tr><td><code>ws.onerror</code></td><td><code>@OnError</code></td></tr>
    </table>
</div>
<script src="${pageContext.request.contextPath}/js/ws-url.js"></script>
<script>
    var ws = null, $ = function (id) { return document.getElementById(id); };
    function log(cls, text) { var d = el('div', cls, text); $('log').appendChild(d); $('log').scrollTop = 1e9; }
    function ui(open) { $('connect').disabled = open; $('disconnect').disabled = !open; $('text').disabled = !open; $('send').disabled = !open; }

    $('connect').onclick = function () {
        ws = new WebSocket(wsUrl('/ws/echo'));
        $('status').textContent = 'connecting...';
        ws.onopen = function () { $('status').textContent = 'connected'; ui(true); $('text').focus(); log('sys', '[open] ' + ws.url); };
        ws.onmessage = function (e) { log('in', '<< ' + e.data); };
        ws.onclose = function (e) { $('status').textContent = 'closed'; ui(false); log('sys', '[close] code=' + e.code + (e.reason ? ' reason=' + e.reason : '')); };
        ws.onerror = function () { log('sys', '[error] is Tomcat running?'); };
    };
    $('disconnect').onclick = function () { ws.close(1000, 'User clicked Disconnect'); };
    $('form').onsubmit = function (e) {
        e.preventDefault();
        var t = $('text').value.trim();
        if (!t) return;
        ws.send(t); log('out', '>> ' + t); $('text').value = '';
    };
</script>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
