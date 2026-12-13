package com.sandeeprsuthar.ajt.unit8.websocket;

import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;

/**
 * W01 - The first WebSocket endpoint: echo with a few commands.
 *
 *   ws://localhost:8080/unit8-websocket-mail/ws/echo
 *
 * Life cycle of an annotated endpoint (one NEW object per connection):
 *   @OnOpen    - handshake finished, connection is open
 *   @OnMessage - a text frame arrived; the returned String is sent back to the same client
 *   @OnError   - something failed (bad frame, exception in a handler...)
 *   @OnClose   - either side closed the connection
 *
 * Commands: /time  /upper text  /reverse text  /count  /bye
 *
 * @author sandeeprsuthar
 */
@ServerEndpoint("/ws/echo")
public class EchoEndpoint {

    private static final Logger LOG = Logger.getLogger(EchoEndpoint.class.getName());
    private int count;                                  // safe: one endpoint object per connection

    @OnOpen
    public void onOpen(Session session) throws IOException {
        session.setMaxIdleTimeout(5 * 60 * 1000);        // close after 5 idle minutes
        session.getBasicRemote().sendText("Connected. Your session id is " + session.getId()
                + ". Try /time, /upper hello, /reverse java, /count or /bye");
        LOG.info("W01 open " + session.getId());
    }

    @OnMessage
    public String onMessage(String text, Session session) throws IOException {
        count++;
        String t = text.trim();
        if (t.length() > 1000) return "Message too long (max 1000 characters)";
        if (t.equals("/time")) return "Server time: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        if (t.startsWith("/upper ")) return t.substring(7).toUpperCase();
        if (t.startsWith("/reverse ")) return new StringBuilder(t.substring(9)).reverse().toString();
        if (t.equals("/count")) return "You have sent " + count + " message(s) on this connection";
        if (t.equals("/bye")) {
            session.close(new CloseReason(CloseReason.CloseCodes.NORMAL_CLOSURE, "Goodbye from the server"));
            return null;                                  // nothing more to send
        }
        return "Echo #" + count + ": " + t;
    }

    @OnClose
    public void onClose(Session session, CloseReason reason) {
        LOG.info("W01 close " + session.getId() + " code=" + reason.getCloseCode().getCode() + " reason=" + reason.getReasonPhrase());
    }

    @OnError
    public void onError(Session session, Throwable error) {
        LOG.warning("W01 error " + (session == null ? "" : session.getId()) + ": " + error);
    }
}
