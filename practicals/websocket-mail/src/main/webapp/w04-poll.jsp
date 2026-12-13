<%-- W04 - Live classroom poll. A JSP creates the HttpSession, which the WebSocket endpoint reads. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" session="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="W04 Live poll"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>W04 - Live classroom poll</h1>
    <p class="muted"><span id="viewers">0</span> people on this page &middot; <span id="total">0</span> votes &middot; <span id="conn">connecting...</span></p>
    <h2 id="question"></h2>
    <div id="options"></div>
    <p id="status" class="muted"></p>
    <h3>Live feed</h3>
    <ul id="feed"></ul>
</div>
<div class="card">
    <h2>What is new here</h2>
    <ul>
        <li><b>Configurator</b>: <code>HttpSessionConfigurator.modifyHandshake()</code> runs during the handshake and gives the endpoint the
            user's <code>HttpSession</code> (the same session as the normal pages, id <code>${pageContext.session.id.substring(0, 6)}...</code>).</li>
        <li>The endpoint stores "already voted" in that HttpSession, so each browser votes once - even after a page refresh.</li>
        <li>If you are logged in (M03), the feed shows your name, read from the HttpSession attribute <code>user</code>.</li>
        <li>Votes are saved in MySQL (<code>poll_option</code>) and every viewer gets the new totals immediately.</li>
    </ul>
</div>
<script src="${pageContext.request.contextPath}/js/ws-url.js"></script>
<script>
    var $ = function (id) { return document.getElementById(id); };
    var ws, voted = false;

    function render(r) {
        $('question').textContent = r.question; $('total').textContent = r.total;
        var box = $('options'); box.innerHTML = '';
        r.options.forEach(function (o) {
            var pct = r.total ? Math.round(o.votes * 100 / r.total) : 0;
            var row = el('div');
            var btn = el('button', 'small', 'Vote'); btn.disabled = voted;
            btn.onclick = function () { ws.send(JSON.stringify({ type: 'vote', option: String(o.id) })); };
            var label = el('div'); label.appendChild(btn); label.appendChild(document.createTextNode(' ' + o.label + ' - ' + o.votes + ' vote(s), ' + pct + '%'));
            var bar = el('div', 'bar'); var fill = el('div'); fill.style.width = pct + '%';
            bar.appendChild(fill); row.appendChild(label); row.appendChild(bar); box.appendChild(row);
        });
    }

    function connect() {
        ws = new WebSocket(wsUrl('/ws/poll'));
        ws.onopen = function () { $('conn').textContent = 'LIVE'; };
        ws.onclose = function () { $('conn').textContent = 'reconnecting...'; setTimeout(connect, 3000); };
        ws.onmessage = function (e) {
            var m = JSON.parse(e.data);
            if (m.type === 'hello') { voted = m.voted; $('status').textContent = voted ? 'You have already voted from this browser.' : ''; }
            else if (m.type === 'results') render(m);
            else if (m.type === 'viewers') $('viewers').textContent = m.count;
            else if (m.type === 'voted') { voted = true; $('status').textContent = 'Thanks! Your vote was counted.'; }
            else if (m.type === 'error') $('status').textContent = m.text;
            else if (m.type === 'feed') { var f = $('feed'); f.insertBefore(el('li', '', m.text), f.firstChild); }
        };
    }
    connect();
</script>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
