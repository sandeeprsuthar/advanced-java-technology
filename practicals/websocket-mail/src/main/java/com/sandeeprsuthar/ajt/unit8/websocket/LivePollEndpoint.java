package com.sandeeprsuthar.ajt.unit8.websocket;

import com.sandeeprsuthar.ajt.unit8.dao.PollDAO;
import com.sandeeprsuthar.ajt.unit8.model.AppUser;
import com.sandeeprsuthar.ajt.unit8.util.Json;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * W04 - Real world: LIVE CLASSROOM POLL (like Mentimeter / Slido).
 *
 * - Every connected browser sees the bars move the moment anyone votes.
 * - ONE vote per browser: the endpoint reads the HttpSession (copied in by HttpSessionConfigurator)
 *   and remembers there that this browser has voted.
 * - If the user logged in through M03, the live feed shows their name.
 *
 *   Browser sends:  {"type":"vote","option":"3"}
 *
 * @author sandeeprsuthar
 */
@ServerEndpoint(value = "/ws/poll", configurator = HttpSessionConfigurator.class)
public class LivePollEndpoint {

    private static final Logger LOG = Logger.getLogger(LivePollEndpoint.class.getName());
    private static final int POLL_ID = 1;
    private static final String VOTED = "votedPoll" + POLL_ID;
    private static final Set<Session> CLIENTS = ConcurrentHashMap.newKeySet();
    private final PollDAO dao = new PollDAO();

    @OnOpen
    public void onOpen(Session session) {
        CLIENTS.add(session);
        HttpSession http = httpSession(session);
        send(session, Json.object("type", "hello",
                "voted", http != null && http.getAttribute(VOTED) != null,
                "hasHttpSession", http != null));
        send(session, results());
        broadcast(Json.object("type", "viewers", "count", CLIENTS.size()));
    }

    @OnMessage
    public void onMessage(Session session, String text) {
        Map<String, String> msg;
        try {
            msg = Json.parseFlat(text);
        } catch (IllegalArgumentException e) {
            send(session, Json.object("type", "error", "text", "Bad message")); return;
        }
        if (!"vote".equals(msg.get("type"))) return;

        HttpSession http = httpSession(session);
        if (http == null) { send(session, Json.object("type", "error", "text", "Open this page through w04-poll.jsp so a session exists")); return; }

        int optionId;
        try { optionId = Integer.parseInt(msg.get("option")); }
        catch (NumberFormatException e) { send(session, Json.object("type", "error", "text", "Choose an option")); return; }

        synchronized (http) {                                      // two tabs of one browser share the HttpSession
            if (http.getAttribute(VOTED) != null) { send(session, Json.object("type", "error", "text", "You have already voted from this browser")); return; }
            try {
                String label = dao.vote(POLL_ID, optionId);
                if (label == null) { send(session, Json.object("type", "error", "text", "Unknown option")); return; }
                http.setAttribute(VOTED, optionId);
                AppUser user = (AppUser) http.getAttribute("user");
                String who = user != null ? user.getFullName() : "A student";
                send(session, Json.object("type", "voted", "option", optionId));
                broadcast(Json.object("type", "feed", "text", who + " voted for " + label));
            } catch (SQLException e) {
                LOG.warning("W04 vote failed: " + e.getMessage());
                send(session, Json.object("type", "error", "text", "Database error, try again"));
                return;
            }
        }
        broadcast(results());
    }

    @OnClose
    public void onClose(Session session) {
        CLIENTS.remove(session);
        broadcast(Json.object("type", "viewers", "count", CLIENTS.size()));
    }

    @OnError
    public void onError(Session session, Throwable t) {
        CLIENTS.remove(session);
    }

    private String results() {
        try {
            return dao.resultsJson(POLL_ID);
        } catch (SQLException e) {
            return Json.object("type", "error", "text", "Poll not available - run database/setup.sql");
        }
    }

    private static HttpSession httpSession(Session s) {
        return (HttpSession) s.getUserProperties().get(HttpSessionConfigurator.HTTP_SESSION);
    }

    private static void broadcast(String json) {
        for (Session s : CLIENTS) send(s, json);
    }

    private static void send(Session s, String json) {
        if (!s.isOpen()) return;
        synchronized (s) {
            try { s.getBasicRemote().sendText(json); } catch (IOException ignored) { }
        }
    }
}
