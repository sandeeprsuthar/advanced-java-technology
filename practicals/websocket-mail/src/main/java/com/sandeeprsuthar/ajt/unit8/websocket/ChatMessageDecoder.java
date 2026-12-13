package com.sandeeprsuthar.ajt.unit8.websocket;

import com.sandeeprsuthar.ajt.unit8.model.ChatMessage;
import com.sandeeprsuthar.ajt.unit8.util.Json;
import jakarta.websocket.DecodeException;
import jakarta.websocket.Decoder;
import jakarta.websocket.EndpointConfig;

import java.util.Map;

/**
 * W03 - Decoder: text frame -> Java object.
 * The container calls willDecode() first; if it returns true, decode() builds the object and
 * the @OnMessage method receives a ready ChatMessage.
 *
 * Browser sends:  {"type":"CHAT","text":"Hello"}   or   {"type":"TYPING"}
 *
 * @author sandeeprsuthar
 */
public class ChatMessageDecoder implements Decoder.Text<ChatMessage> {

    /**
     * true = "this decoder handles the message". We accept everything and let decode() report bad input:
     * if NO decoder accepted a message, the container could not call onMessage(ChatMessage) at all and
     * would close the connection.
     */
    @Override
    public boolean willDecode(String s) {
        return s != null;
    }

    @Override
    public ChatMessage decode(String s) throws DecodeException {
        if (!s.trim().startsWith("{")) throw new DecodeException(s, "Message is not JSON");
        try {
            Map<String, String> m = Json.parseFlat(s);
            ChatMessage msg = new ChatMessage();
            String type = m.getOrDefault("type", "CHAT");
            if (!"CHAT".equals(type) && !"TYPING".equals(type)) throw new DecodeException(s, "Clients may only send CHAT or TYPING");
            msg.setType(ChatMessage.Type.valueOf(type));
            msg.setText(m.get("text"));
            return msg;
        } catch (IllegalArgumentException e) {
            throw new DecodeException(s, "Bad JSON: " + e.getMessage());
        }
    }

    @Override public void init(EndpointConfig config) { }
    @Override public void destroy() { }
}
