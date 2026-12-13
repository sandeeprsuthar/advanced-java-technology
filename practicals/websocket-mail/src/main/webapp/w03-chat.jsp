<%-- W03 - Lab 11: group chat client. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" import="com.sandeeprsuthar.ajt.unit8.websocket.ChatEndpoint" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="W03 Group chat"/>
<%
    // online count per room, for the room picker
    java.util.Map<String, Integer> online = new java.util.LinkedHashMap<>();
    for (String r : ChatEndpoint.ROOMS) online.put(r, ChatEndpoint.onlineCount(r));
    request.setAttribute("online", online);
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="card" id="lobby">
    <h1>W03 - Group chat (Lab 11)</h1>
    <form id="join" class="row">
        <div><label>Your name (3-15 letters, digits, _)</label>
            <input id="name" value="<c:out value='${not empty param.user ? param.user : sessionScope.user.chatName}'/>" maxlength="15" required></div>
        <div><label>Room</label><select id="room">
            <c:forEach var="r" items="${online}">
                <option value="${r.key}" ${param.room == r.key ? 'selected' : ''}>#${r.key} (${r.value} online)</option>
            </c:forEach>
        </select></div>
        <div><button>Join chat</button></div>
    </form>
    <p class="muted">Tip: open a second browser (or a private window), join the same room with another name and chat with yourself.
        <c:if test="${empty sessionScope.user}">Log in through <a href="${pageContext.request.contextPath}/m03/login">M03</a> and your name is filled in automatically.</c:if></p>
</div>

<div class="card" id="room-box" style="display:none">
    <div style="display:flex;justify-content:space-between;align-items:center">
        <h2 style="margin:0">#<span id="room-name"></span> <span class="muted" style="font-size:14px">as <b id="me"></b></span></h2>
        <button id="leave" class="secondary small">Leave</button>
    </div>
    <div class="chat" style="margin-top:10px">
        <div>
            <div id="msgs" class="msgs"></div>
            <div id="typing" class="typing"></div>
            <form id="send" style="display:flex;gap:8px">
                <input id="text" maxlength="500" autocomplete="off" placeholder="Message... (use @name text for a private message)">
                <button>Send</button>
            </form>
        </div>
        <div><h3 style="margin-top:0">Online (<span id="count">0</span>)</h3><ul id="users"></ul></div>
    </div>
</div>

<div class="card">
    <h2>Message flow</h2>
    <pre>browser A ──{"type":"CHAT","text":"Hi"}──▶ ChatMessageDecoder ──▶ ChatEndpoint.onMessage(ChatMessage)
                                                              │ save in MySQL (chat_message)
browser A, B, C ◀──{"type":"CHAT","from":"A",...}── ChatMessageEncoder ◀──┘ broadcast to the room</pre>
    <p class="muted">Room comes from the path (<code>@PathParam("room")</code>), the name from the query string
        (<code>session.getRequestParameterMap()</code>). A taken name or a bad room is refused with close code 1008.</p>
</div>

<script src="${pageContext.request.contextPath}/js/ws-url.js"></script>
<script src="${pageContext.request.contextPath}/js/chat.js"></script>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
