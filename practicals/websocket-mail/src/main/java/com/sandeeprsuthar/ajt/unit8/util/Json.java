package com.sandeeprsuthar.ajt.unit8.util;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tiny JSON helper so the project needs no extra library.
 *  - write: quote(...) and object(...) build JSON text
 *  - read : parseFlat(...) reads a FLAT object such as {"type":"chat","text":"hi","n":5}
 * (A real project would use Jakarta JSON-B / Jackson; this keeps the focus on WebSocket.)
 *
 * @author sandeeprsuthar
 */
public final class Json {

    private Json() { }

    public static String quote(String s) {
        if (s == null) return "null";
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20 || c == '<' || c == '>' || c == '&') sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.append('"').toString();
    }

    /** object("type","chat","n",5) -> {"type":"chat","n":5}. Strings are quoted; numbers, booleans and
     *  values wrapped with raw(...) are written as they are; collections become string arrays. */
    public static String object(Object... kv) {
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i + 1 < kv.length; i += 2) {
            if (i > 0) sb.append(',');
            sb.append(quote(String.valueOf(kv[i]))).append(':').append(value(kv[i + 1]));
        }
        return sb.append('}').toString();
    }

    public static Raw raw(String json) { return new Raw(json); }

    public static final class Raw {
        private final String json;
        private Raw(String json) { this.json = json; }
        @Override public String toString() { return json; }
    }

    private static String value(Object v) {
        if (v == null) return "null";
        if (v instanceof Number || v instanceof Boolean || v instanceof Raw) return v.toString();
        if (v instanceof Collection) {
            StringBuilder sb = new StringBuilder("[");
            for (Object o : (Collection<?>) v) { if (sb.length() > 1) sb.append(','); sb.append(value(o)); }
            return sb.append(']').toString();
        }
        return quote(v.toString());
    }

    /** Parses a flat JSON object into a map of strings. Throws IllegalArgumentException on bad input. */
    public static Map<String, String> parseFlat(String json) {
        Map<String, String> map = new LinkedHashMap<>();
        Reader r = new Reader(json == null ? "" : json.trim());
        r.expect('{');
        r.skipWs();
        if (r.peek() == '}') { r.pos++; return map; }
        while (true) {
            r.skipWs();
            String key = r.string();
            r.skipWs(); r.expect(':'); r.skipWs();
            map.put(key, r.peek() == '"' ? r.string() : r.literal());
            r.skipWs();
            char c = r.next();
            if (c == '}') break;
            if (c != ',') throw new IllegalArgumentException("Expected , or } at " + r.pos);
        }
        return map;
    }

    private static final class Reader {
        final String s; int pos;
        Reader(String s) { this.s = s; }
        char peek() { if (pos >= s.length()) throw new IllegalArgumentException("Unexpected end of JSON"); return s.charAt(pos); }
        char next() { char c = peek(); pos++; return c; }
        void skipWs() { while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) pos++; }
        void expect(char c) { if (next() != c) throw new IllegalArgumentException("Expected " + c + " at " + (pos - 1)); }
        String string() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (true) {
                char c = next();
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    char e = next();
                    switch (e) {
                        case 'n': sb.append('\n'); break;
                        case 't': sb.append('\t'); break;
                        case 'r': sb.append('\r'); break;
                        case 'b': sb.append('\b'); break;
                        case 'f': sb.append('\f'); break;
                        case 'u': sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16)); pos += 4; break;
                        default: sb.append(e);
                    }
                } else sb.append(c);
            }
        }
        String literal() {
            int start = pos;
            while (pos < s.length() && ",}".indexOf(s.charAt(pos)) < 0 && !Character.isWhitespace(s.charAt(pos))) pos++;
            String v = s.substring(start, pos);
            if (v.isEmpty() || v.startsWith("{") || v.startsWith("[")) throw new IllegalArgumentException("Only flat objects are supported");
            return "null".equals(v) ? null : v;
        }
    }
}
