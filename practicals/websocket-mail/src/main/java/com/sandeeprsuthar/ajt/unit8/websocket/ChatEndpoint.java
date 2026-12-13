package com.sandeeprsuthar.ajt.unit8.websocket;

import com.sandeeprsuthar.ajt.unit8.dao.ChatDAO;
import com.sandeeprsuthar.ajt.unit8.model.ChatMessage;
import com.sandeeprsuthar.ajt.unit8.model.ChatMessage.Type;
import jakarta.websocket.CloseReason;
import jakarta.websocket.CloseReason.CloseCodes;
import jakarta.websocket.DecodeException;
import jakarta.websocket.EncodeException;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * W03 - Lab experiment 11: GROUP CHAT using WebSocket (a two-way communication channel).
 *
 *   ws://localhost:8080/unit8-websocket-mail/ws/chat/{room}?user=sandeep
 *
 * Features: rooms (path parameter), unique usernames per room, join/leave notices, online list,
 * "is typing...", private messages (@name text), last 20 messages loaded from MySQL,
 * message length limit and a simple flood limit. Messages are encoded/decoded with
 * ChatMessageEncoder and ChatMessageDecoder.
 *
 * @author sandeeprsuthar
 */
@ServerEndpoint(value = "/ws/chat/{room}", encoders = ChatMessageEncoder.class, decoders = ChatMessageDecoder.class)
public class ChatEndpoint {

    private static final Logger LOG = Logger.getLogger(ChatEndpoint.class.getName());
    public static final List<String> ROOMS = List.of("general", "java", "placement");
    private static final int MAX_LEN = 500, FLOOD_MESSAGES = 5;
    private static final long FLOOD_WINDOW_MS = 5000;

    /** room -> open sessions in that room */
    private static final Map<String, Set<Session>> ROOM_SESSIONS = new ConcurrentHashMap<>();
    private final ChatDAO dao = new ChatDAO();

    private String room, user;
    private final Deque<Long> recent = new ArrayDeque<>();     // times of this user's recent messages

    @OnOpen
    public void onOpen(Session session, @PathParam("room") String room) throws IOException {
        String user = first(session.getRequestParameterMap().get("user"));
        if (!ROOMS.contains(room)) { reject(session, "Unknown room. Use one of " + ROOMS); return; }
        if (user == null || !user.matches("[A-Za-z0-9_]{3,15}")) { reject(session, "Username must be 3-15 letters, digits or _"); return; }

        Set<Session> members = ROOM_SESSIONS.computeIfAbsent(room, r -> ConcurrentHashMap.newKeySet());
        synchronized (members) {                                     // check-then-add must be atomic
            if (usersIn(room).stream().anyMatch(u -> u.equalsIgnoreCase(user))) { reject(session, "The name '" + user + "' is already in this room"); return; }
            this.room = room;
            this.user = user;
            session.getUserProperties().put("user", user);
            members.add(session);
        }
        session.setMaxIdleTimeout(30 * 60 * 1000);

        try {                                                        // history first, only to the new member
            for (ChatMessage m : dao.lastMessages(room, 20)) send(session, m);
        } catch (SQLException e) {
            send(session, ChatMessage.system(Type.ERROR, "Chat history is not available (database error)"));
        }
        broadcast(ChatMessage.system(Type.JOIN, user + " joined #" + room));
        broadcastUsers();
        LOG.info("W03 " + user + " joined #" + room);
    }

    @OnMessage
    public void onMessage(Session session, ChatMessage incoming) {
        if (user == null) return;
        if (incoming.getType() == Type.TYPING) {                      // tell everybody except me
            ChatMessage t = new ChatMessage(Type.TYPING, user, user + " is typing...");
            for (Session s : members()) if (!s.equals(session)) send(s, t);
            return;
        }
        String text = incoming.getText() == null ? "" : incoming.getText().trim();
        if (text.isEmpty()) return;
        if (text.length() > MAX_LEN) { send(session, ChatMessage.system(Type.ERROR, "Message too long (max " + MAX_LEN + ")")); return; }
        if (flooding()) { send(session, ChatMessage.system(Type.ERROR, "Slow down! Max " + FLOOD_MESSAGES + " messages in 5 seconds")); return; }

        if (text.startsWith("@")) {                                  // private message: @name text
            int sp = text.indexOf(' ');
            String to = sp > 1 ? text.substring(1, sp) : "";
            Session target = members().stream().filter(s -> to.equalsIgnoreCase((String) s.getUserProperties().get("user"))).findFirst().orElse(null);
            if (target == null || sp < 0) { send(session, ChatMessage.system(Type.ERROR, "User '" + to + "' is not in this room")); return; }
            ChatMessage pm = new ChatMessage(Type.PRIVATE, user, text.substring(sp + 1).trim());
            pm.setTo((String) target.getUserProperties().get("user"));
            send(target, pm);
            if (!target.equals(session)) send(session, pm);
            return;                                                    // private messages are not stored
        }

        ChatMessage out = new ChatMessage(Type.CHAT, user, text);
        try {
            dao.save(room, user, text);
        } catch (SQLException e) {
            LOG.warning("W03 could not save message: " + e.getMessage());
        }
        broadcast(out);
    }

    @OnClose
    public void onClose(Session session, CloseReason reason) {
        if (user == null) return;                                    // was rejected in onOpen
        Set<Session> members = ROOM_SESSIONS.get(room);
        if (members != null) members.remove(session);
        broadcast(ChatMessage.system(Type.LEAVE, user + " left #" + room));
        broadcastUsers();
    }

    @OnError
    public void onError(Session session, Throwable error) {
        if (error instanceof DecodeException) {                       // bad JSON from this client: tell only them
            send(session, ChatMessage.system(Type.ERROR, "Could not read your message"));
        } else {
            LOG.warning("W03 error for " + user + ": " + error);
        }
    }

    // ---------------------------------------------------------------- helpers

    private boolean flooding() {
        long now = System.currentTimeMillis();
        while (!recent.isEmpty() && now - recent.peekFirst() > FLOOD_WINDOW_MS) recent.pollFirst();
        if (recent.size() >= FLOOD_MESSAGES) return true;
        recent.addLast(now);
        return false;
    }

    private Set<Session> members() {
        return ROOM_SESSIONS.getOrDefault(room, Collections.emptySet());
    }

    private void broadcast(ChatMessage m) {
        for (Session s : members()) send(s, m);
    }

    private void broadcastUsers() {
        ChatMessage m = ChatMessage.system(Type.USERS, null);
        m.setUsers(usersIn(room));
        broadcast(m);
    }

    static List<String> usersIn(String room) {
        List<String> list = new ArrayList<>();
        for (Session s : ROOM_SESSIONS.getOrDefault(room, Collections.emptySet())) list.add((String) s.getUserProperties().get("user"));
        Collections.sort(list, String.CASE_INSENSITIVE_ORDER);
        return list;
    }

    /** Online count per room, used by the chat lobby page. */
    public static int onlineCount(String room) {
        return ROOM_SESSIONS.getOrDefault(room, Collections.emptySet()).size();
    }

    /** The basic remote must not be used by two threads at once, so sends to one session are synchronized. */
    private static void send(Session s, ChatMessage m) {
        if (!s.isOpen()) return;
        synchronized (s) {
            try {
                s.getBasicRemote().sendObject(m);
            } catch (IOException | EncodeException e) {
                LOG.fine("send failed: " + e);
            }
        }
    }

    private static void reject(Session session, String why) throws IOException {
        // 1008 = policy violation; the browser receives the reason in the close event
        session.close(new CloseReason(CloseCodes.VIOLATED_POLICY, why));
    }

    private static String first(List<String> values) {
        return values == null || values.isEmpty() ? null : values.get(0).trim();
    }
}
