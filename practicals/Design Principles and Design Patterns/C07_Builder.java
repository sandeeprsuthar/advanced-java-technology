import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * C07 - Intermediate/Advanced: Builder pattern (GoF creational).
 *
 * Problem: an object with many fields, most optional.
 *   - Telescoping constructors: new Pizza("L", "thin", true, false, true, null, 2 ...)
 *     -> unreadable, easy to swap two booleans by mistake.
 *   - Setters: the object is half-built and changeable at any time.
 * Solution: a Builder sets values step by step with named methods, checks
 * the rules in build(), and returns an IMMUTABLE object.
 *
 * Real-world examples:
 *   1. Pizza order (required + optional fields, validation)
 *   2. HTTP request (fluent API like OkHttp / java.net.http.HttpRequest)
 *   3. SQL query builder (like JPA Criteria / jOOQ)
 *
 * @author sandeeprsuthar
 */
public class C07_Builder {

    // =============== 1) Pizza ===============
    static final class Pizza {
        private final String size, crust; private final boolean extraCheese;
        private final List<String> toppings; private final int quantity;

        private Pizza(Builder b) {
            size = b.size; crust = b.crust; extraCheese = b.extraCheese;
            toppings = Collections.unmodifiableList(new ArrayList<>(b.toppings)); quantity = b.quantity;
        }

        double price() {
            double base = size.equals("S") ? 199 : size.equals("M") ? 349 : 499;
            return (base + (crust.equals("cheese-burst") ? 99 : 0) + (extraCheese ? 60 : 0) + toppings.size() * 40) * quantity;
        }

        @Override public String toString() {
            return quantity + " x " + size + " " + crust + " pizza" + (extraCheese ? " + extra cheese" : "")
                    + " " + toppings + " = Rs." + price();
        }

        static Builder builder(String size) { return new Builder(size); }

        static final class Builder {
            private final String size;                         // required
            private String crust = "classic";                  // optional with defaults
            private boolean extraCheese;
            private final List<String> toppings = new ArrayList<>();
            private int quantity = 1;

            private Builder(String size) { this.size = size; }
            Builder crust(String c)        { crust = c; return this; }
            Builder extraCheese()          { extraCheese = true; return this; }
            Builder topping(String t)      { toppings.add(t); return this; }
            Builder quantity(int q)        { quantity = q; return this; }

            Pizza build() {
                if (!size.matches("[SML]")) throw new IllegalStateException("size must be S, M or L");
                if (toppings.size() > 5) throw new IllegalStateException("max 5 toppings");
                if (crust.equals("cheese-burst") && size.equals("S")) throw new IllegalStateException("cheese-burst needs M or L");
                if (quantity < 1) throw new IllegalStateException("quantity must be at least 1");
                return new Pizza(this);
            }
        }
    }

    // =============== 2) HTTP request ===============
    static final class HttpRequest {
        final String method, url, body; final Map<String, String> headers; final int timeoutSec;
        private HttpRequest(String method, String url, Map<String, String> headers, String body, int timeoutSec) {
            this.method = method; this.url = url; this.headers = headers; this.body = body; this.timeoutSec = timeoutSec;
        }
        static Builder newBuilder(String url) { return new Builder(url); }

        static final class Builder {
            private final String url; private String method = "GET", body = "";
            private final Map<String, String> headers = new LinkedHashMap<>(); private int timeout = 30;
            Builder(String url) { this.url = url; }
            Builder header(String k, String v) { headers.put(k, v); return this; }
            Builder bearerToken(String t)      { return header("Authorization", "Bearer " + t); }
            Builder json(String body)          { this.body = body; return header("Content-Type", "application/json"); }
            Builder POST()                     { method = "POST"; return this; }
            Builder timeout(int sec)           { timeout = sec; return this; }
            HttpRequest build() {
                if (!url.startsWith("https://")) throw new IllegalStateException("only HTTPS allowed");
                if (method.equals("GET") && !body.isEmpty()) throw new IllegalStateException("GET cannot have a body");
                return new HttpRequest(method, url, Collections.unmodifiableMap(headers), body, timeout);
            }
        }
        @Override public String toString() { return method + " " + url + "\n    headers " + headers + "\n    body " + body + " (timeout " + timeoutSec + "s)"; }
    }

    // =============== 3) SQL query builder ===============
    static final class Query {
        private final StringBuilder sql = new StringBuilder();
        private final List<String> where = new ArrayList<>();
        private String orderBy = "", limit = "";
        static Query select(String... cols) { Query q = new Query(); q.sql.append("SELECT ").append(String.join(", ", cols)); return q; }
        Query from(String table)     { sql.append(" FROM ").append(table); return this; }
        Query where(String cond)     { where.add(cond); return this; }
        Query orderBy(String col)    { orderBy = " ORDER BY " + col; return this; }
        Query limit(int n)           { limit = " LIMIT " + n; return this; }
        String build() { return sql + (where.isEmpty() ? "" : " WHERE " + String.join(" AND ", where)) + orderBy + limit + ";"; }
    }

    public static void main(String[] args) {
        System.out.println("1) Pizza builder:");
        System.out.println("  " + Pizza.builder("L").crust("cheese-burst").extraCheese()
                .topping("paneer").topping("onion").topping("capsicum").quantity(2).build());
        System.out.println("  " + Pizza.builder("S").build());
        try {
            Pizza.builder("S").crust("cheese-burst").build();
        } catch (IllegalStateException e) { System.out.println("  rejected: " + e.getMessage()); }

        System.out.println("\n2) HTTP request builder:");
        HttpRequest req = HttpRequest.newBuilder("https://api.shopkart.in/orders")
                .POST().bearerToken("eyJhbGci...").json("{\"item\":\"Laptop\",\"qty\":1}").timeout(10).build();
        System.out.println("  " + req);
        try { HttpRequest.newBuilder("http://insecure.com").build(); }
        catch (IllegalStateException e) { System.out.println("  rejected: " + e.getMessage()); }

        System.out.println("\n3) SQL query builder:");
        System.out.println("  " + Query.select("roll_no", "name", "cgpa").from("student")
                .where("branch = 'CE'").where("cgpa >= 8").orderBy("cgpa DESC").limit(5).build());
        System.out.println("  " + Query.select("*").from("product").build());

        System.out.println("\nJava examples: StringBuilder, Stream.Builder, Locale.Builder, Calendar.Builder");
    }
}
