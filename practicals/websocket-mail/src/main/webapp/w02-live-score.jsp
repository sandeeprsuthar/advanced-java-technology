<%-- W02 - Server push: live cricket score. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="W02 Live score"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card">
    <h1>W02 - Live score (server push)</h1>
    <p class="muted">The browser only listens. The server sends every ball as it happens. Open this page in two
        browser windows: both update at the same moment.</p>
    <div class="scoreboard">
        <div><span id="batting">DDU Tigers</span> vs <span id="bowling">Nadiad Kings</span>
            &middot; <span id="viewers">0</span> watching &middot; <span id="conn">connecting...</span></div>
        <div class="big"><span id="runs">0</span>/<span id="wickets">0</span>
            <span style="font-size:22px">(<span id="overs">0.0</span> ov)</span></div>
        <div>Target <b id="target">-</b> &middot; Need <b id="need">-</b> from <b id="balls">-</b> balls &middot; Required rate <b id="rrr">-</b></div>
        <div class="flash" id="commentary"></div>
    </div>
    <h2>Ball by ball</h2>
    <ol id="history" reversed style="max-height:220px;overflow:auto"></ol>
</div>
<div class="card">
    <h2>How it works</h2>
    <ul>
        <li><code>LiveScoreEndpoint</code> keeps every open <code>Session</code> in a thread-safe set.</li>
        <li>A <code>ScheduledExecutorService</code> "bowls" every 2 seconds and broadcasts JSON with <code>getAsyncRemote().sendText()</code>.</li>
        <li>The timer runs only while someone is watching, and <code>AppLifecycleListener</code> stops it when the app is undeployed.</li>
        <li>The browser reconnects by itself after 3 seconds if the connection drops.</li>
    </ul>
</div>
<script src="${pageContext.request.contextPath}/js/ws-url.js"></script>
<script>
    var $ = function (id) { return document.getElementById(id); };
    function connect() {
        var ws = new WebSocket(wsUrl('/ws/live-score'));
        ws.onopen = function () { $('conn').textContent = 'LIVE'; };
        ws.onmessage = function (e) {
            var s = JSON.parse(e.data);
            ['batting', 'bowling', 'runs', 'wickets', 'overs', 'target', 'need', 'viewers'].forEach(function (k) { $(k).textContent = s[k]; });
            $('balls').textContent = s.ballsLeft; $('rrr').textContent = s.requiredRate.toFixed(2);
            $('commentary').textContent = s.commentary;
            var li = el('li', '', s.overs + '  ' + s.commentary + '  (' + s.runs + '/' + s.wickets + ')');
            $('history').insertBefore(li, $('history').firstChild);
        };
        ws.onclose = function () { $('conn').textContent = 'reconnecting...'; setTimeout(connect, 3000); };
    }
    connect();
</script>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
