/*
 * W03 - Group chat client (Lab 11).
 * Every message is JSON. Text is shown with textContent, so a message like <script> cannot run.
 * Author: sandeeprsuthar
 */
(function () {
    var $ = function (id) { return document.getElementById(id); };
    var ws = null, me = '', leaving = false, typingTimer = null, lastTyping = 0;

    $('join').onsubmit = function (e) {
        e.preventDefault();
        me = $('name').value.trim();
        var room = $('room').value;
        if (!/^[A-Za-z0-9_]{3,15}$/.test(me)) { alert('Name: 3-15 letters, digits or _'); return; }
        leaving = false;
        $('msgs').innerHTML = '';
        ws = new WebSocket(wsUrl('/ws/chat/' + encodeURIComponent(room) + '?user=' + encodeURIComponent(me)));
        ws.onopen = function () {
            $('lobby').style.display = 'none'; $('room-box').style.display = '';
            $('room-name').textContent = room; $('me').textContent = me; $('text').focus();
        };
        ws.onmessage = function (e) { show(JSON.parse(e.data)); };
        ws.onclose = function (e) {
            $('room-box').style.display = 'none'; $('lobby').style.display = '';
            if (e.code === 1008) alert('Could not join: ' + e.reason);            // refused by the server
            else if (!leaving) alert('Connection lost (code ' + e.code + '). Join again.');
        };
    };

    $('send').onsubmit = function (e) {
        e.preventDefault();
        var t = $('text').value.trim();
        if (!t || !ws || ws.readyState !== WebSocket.OPEN) return;
        ws.send(JSON.stringify({ type: 'CHAT', text: t }));
        $('text').value = '';
    };

    $('text').oninput = function () {                    // "is typing" at most once every 2 seconds
        var now = Date.now();
        if (ws && ws.readyState === WebSocket.OPEN && now - lastTyping > 2000) {
            ws.send(JSON.stringify({ type: 'TYPING' }));
            lastTyping = now;
        }
    };

    $('leave').onclick = function () { leaving = true; ws.close(1000, 'left'); };

    function show(m) {
        var box = $('msgs');
        switch (m.type) {
            case 'USERS':
                $('users').innerHTML = '';
                m.users.forEach(function (u) { $('users').appendChild(el('li', '', u + (u === me ? ' (you)' : ''))); });
                $('count').textContent = m.users.length;
                return;
            case 'TYPING':
                $('typing').textContent = m.text;
                clearTimeout(typingTimer);
                typingTimer = setTimeout(function () { $('typing').textContent = ''; }, 3000);
                return;
            case 'JOIN': case 'LEAVE': case 'ERROR':
                var n = el('div', 'notice', (m.type === 'ERROR' ? '⚠ ' : '') + m.text);
                if (m.type === 'ERROR') n.style.color = '#b91c1c';
                box.appendChild(n);
                break;
            default:                                        // CHAT, HISTORY, PRIVATE
                var cls = 'bubble' + (m.from === me ? ' mine' : '') + (m.type === 'PRIVATE' ? ' pm' : '') + (m.type === 'HISTORY' ? ' history' : '');
                var b = el('div', cls);
                var who = m.type === 'PRIVATE' ? m.from + ' → ' + m.to + ' (private)' : m.from;
                b.appendChild(el('div', 'meta', who + ' · ' + m.time));
                b.appendChild(el('div', '', m.text));
                box.appendChild(b);
                if (m.from !== me) $('typing').textContent = '';
        }
        box.scrollTop = box.scrollHeight;
    }
})();
