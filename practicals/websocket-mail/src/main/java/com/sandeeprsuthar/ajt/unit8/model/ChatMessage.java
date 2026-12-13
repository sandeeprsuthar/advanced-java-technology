package com.sandeeprsuthar.ajt.unit8.model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * W03 - One message travelling over the chat WebSocket. The ChatMessageEncoder turns it into JSON
 * for the browser, and the ChatMessageDecoder turns the browser's JSON back into this object.
 *
 * type: CHAT, PRIVATE, HISTORY, JOIN, LEAVE, USERS, TYPING, ERROR (and from the client: CHAT, TYPING)
 *
 * @author sandeeprsuthar
 */
public class ChatMessage {

    public enum Type { CHAT, PRIVATE, HISTORY, JOIN, LEAVE, USERS, TYPING, ERROR }

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    private Type type;
    private String from;
    private String to;            // only for PRIVATE
    private String text;
    private String time;
    private List<String> users;   // only for USERS

    public ChatMessage() { }

    public ChatMessage(Type type, String from, String text) {
        this.type = type; this.from = from; this.text = text; this.time = LocalTime.now().format(HH_MM);
    }

    public static ChatMessage system(Type type, String text) { return new ChatMessage(type, "system", text); }

    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
    public String getFrom() { return from; }
    public void setFrom(String from) { this.from = from; }
    public String getTo() { return to; }
    public void setTo(String to) { this.to = to; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public List<String> getUsers() { return users; }
    public void setUsers(List<String> users) { this.users = users; }
}
