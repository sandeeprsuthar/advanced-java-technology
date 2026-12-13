/*
 * Builds a WebSocket URL for this application: ws://host/context/path  (wss:// on HTTPS sites).
 * The context path is read from <body data-ctx="...">.
 * Author: sandeeprsuthar
 */
function wsUrl(path) {
    var ctx = document.body.getAttribute('data-ctx') || '';
    return (location.protocol === 'https:' ? 'wss://' : 'ws://') + location.host + ctx + path;
}

/* Creates an element with text content (textContent never runs HTML, so it is safe from XSS). */
function el(tag, cls, text) {
    var e = document.createElement(tag);
    if (cls) e.className = cls;
    if (text !== undefined) e.textContent = text;
    return e;
}
