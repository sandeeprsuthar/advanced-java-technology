package com.sandeeprsuthar.ajt.unit8.websocket;

import com.sandeeprsuthar.ajt.unit8.model.ChatMessage;
import com.sandeeprsuthar.ajt.unit8.util.Json;
import jakarta.websocket.EncodeException;
import jakarta.websocket.Encoder;
import jakarta.websocket.EndpointConfig;

/**
 * W03 - Encoder: Java object -> text frame.
 * Registered with @ServerEndpoint(encoders = ChatMessageEncoder.class), so the endpoint can call
 * session.getBasicRemote().sendObject(chatMessage) instead of building JSON by hand every time.
 *
 * @author sandeeprsuthar
 */
public class ChatMessageEncoder implements Encoder.Text<ChatMessage> {

    @Override
    public String encode(ChatMessage m) throws EncodeException {
        return Json.object(
                "type", m.getType().name(),
                "from", m.getFrom(),
                "to", m.getTo(),
                "text", m.getText(),
                "time", m.getTime(),
                "users", m.getUsers());
    }

    @Override public void init(EndpointConfig config) { }
    @Override public void destroy() { }
}
