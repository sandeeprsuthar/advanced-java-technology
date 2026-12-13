package com.sandeeprsuthar.ajt.unit8.websocket;

import jakarta.servlet.http.HttpSession;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpointConfig;

/**
 * W04 - A Configurator runs during the HTTP -> WebSocket handshake.
 * Here it copies the user's HttpSession into the WebSocket session's user properties, so the
 * endpoint can see who is logged in and what they did on normal web pages.
 *
 * Note: the HttpSession only exists if a page created it BEFORE the socket was opened
 * (w04-poll.jsp does, because JSPs create a session by default).
 *
 * @author sandeeprsuthar
 */
public class HttpSessionConfigurator extends ServerEndpointConfig.Configurator {

    public static final String HTTP_SESSION = "httpSession";

    @Override
    public void modifyHandshake(ServerEndpointConfig config, HandshakeRequest request, HandshakeResponse response) {
        HttpSession httpSession = (HttpSession) request.getHttpSession();
        if (httpSession != null) config.getUserProperties().put(HTTP_SESSION, httpSession);
        else config.getUserProperties().remove(HTTP_SESSION);
    }
}
