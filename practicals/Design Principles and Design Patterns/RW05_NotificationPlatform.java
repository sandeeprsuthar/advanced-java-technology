import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * RW05 - Real world: A multi-vendor notification platform (like Twilio / AWS SNS).
 *
 *   Builder          Message.builder() - to, template, variables, priority
 *   Abstract Factory each vendor family (IndiaVendors, GlobalVendors) creates a
 *                    MATCHING SmsSender + EmailSender
 *   Adapter          vendor SDKs (MSG91, SendGrid, Twilio, SES) have their own APIs
 *   Decorator        RetryingSender and RateLimitedSender wrap any sender
 *   Singleton        MetricsRegistry counts sent / failed messages
 *   Facade           NotificationService.send(message) hides all of the above
 *   DIP              the service depends only on the Sender interface
 *
 * (Vendor SDK classes are simplified imitations for practice, not real APIs.)
 *
 * @author sandeeprsuthar
 */
public class RW05_NotificationPlatform {

    // ---------- Builder ----------
    static final class Message {
        final String channel, to, body; final boolean urgent;
        private Message(String channel, String to, String body, boolean urgent) { this.channel = channel; this.to = to; this.body = body; this.urgent = urgent; }
        static Builder builder() { return new Builder(); }
        static final class Builder {
            private String channel, to, template; private final Map<String, String> vars = new LinkedHashMap<>(); private boolean urgent;
            Builder sms(String phone)    { channel = "SMS"; to = phone; return this; }
            Builder email(String addr)   { channel = "EMAIL"; to = addr; return this; }
            Builder template(String t)   { template = t; return this; }
            Builder var(String k, String v) { vars.put(k, v); return this; }
            Builder urgent()             { urgent = true; return this; }
            Message build() {
                if (channel == null || template == null) throw new IllegalStateException("channel and template are required");
                String body = template;
                for (Map.Entry<String, String> e : vars.entrySet()) body = body.replace("{" + e.getKey() + "}", e.getValue());
                if (body.contains("{")) throw new IllegalStateException("missing variable in: " + body);
                return new Message(channel, to, body, urgent);
            }
        }
    }

    // ---------- Target interface ----------
    interface Sender { boolean send(Message m); String name(); }

    // ---------- Vendor SDKs (adaptees) ----------
    static class Msg91Sdk    { int sendSms(String mobile, String text, String senderId) { return mobile.matches("\\d{10}") ? 200 : 400; } }
    static class TwilioSdk   { private int calls; String messagesCreate(String to, String from, String body) { if (++calls == 1) throw new RuntimeException("503 Service Unavailable"); return "SM" + Math.abs(to.hashCode() % 9999); } }
    static class SendGridSdk { boolean mailSend(Map<String, String> payload) { return payload.get("to").contains("@"); } }
    static class SesSdk      { String sendEmail(String source, String destination, String subject, String text) { return "ses-" + Math.abs(destination.hashCode() % 9999); } }

    // ---------- Adapters ----------
    static class Msg91Adapter implements Sender {
        private final Msg91Sdk sdk = new Msg91Sdk();
        public boolean send(Message m) { return sdk.sendSms(m.to, m.body, "SHPKRT") == 200; }
        public String name() { return "MSG91"; }
    }
    static class TwilioAdapter implements Sender {
        private final TwilioSdk sdk = new TwilioSdk();
        public boolean send(Message m) { return sdk.messagesCreate("+91" + m.to, "+14155550100", m.body).startsWith("SM"); }
        public String name() { return "Twilio"; }
    }
    static class SendGridAdapter implements Sender {
        private final SendGridSdk sdk = new SendGridSdk();
        public boolean send(Message m) {
            Map<String, String> payload = new LinkedHashMap<>();
            payload.put("to", m.to); payload.put("subject", "ShopKart update"); payload.put("content", m.body);
            return sdk.mailSend(payload);
        }
        public String name() { return "SendGrid"; }
    }
    static class SesAdapter implements Sender {
        private final SesSdk sdk = new SesSdk();
        public boolean send(Message m) { return sdk.sendEmail("noreply@shopkart.in", m.to, "ShopKart update", m.body) != null; }
        public String name() { return "AWS SES"; }
    }

    // ---------- Abstract factory: vendor families ----------
    interface VendorFactory { Sender smsSender(); Sender emailSender(); }
    static class IndiaVendors implements VendorFactory {
        public Sender smsSender()   { return new Msg91Adapter(); }
        public Sender emailSender() { return new SendGridAdapter(); }
    }
    static class GlobalVendors implements VendorFactory {
        public Sender smsSender()   { return new TwilioAdapter(); }
        public Sender emailSender() { return new SesAdapter(); }
    }

    // ---------- Decorators ----------
    static class RetryingSender implements Sender {
        private final Sender inner; private final int attempts;
        RetryingSender(Sender inner, int attempts) { this.inner = inner; this.attempts = attempts; }
        public boolean send(Message m) {
            for (int i = 1; i <= attempts; i++) {
                try { return inner.send(m); }
                catch (RuntimeException e) { System.out.println("      retry " + i + "/" + attempts + " after: " + e.getMessage()); }
            }
            return false;
        }
        public String name() { return inner.name() + "+retry"; }
    }
    static class RateLimitedSender implements Sender {
        private final Sender inner; private final int perMinute; private int used;
        RateLimitedSender(Sender inner, int perMinute) { this.inner = inner; this.perMinute = perMinute; }
        public boolean send(Message m) {
            if (!m.urgent && used >= perMinute) { System.out.println("      rate limit reached, queued for next minute"); return false; }
            used++;
            return inner.send(m);
        }
        public String name() { return inner.name() + "+ratelimit"; }
    }

    // ---------- Singleton ----------
    enum MetricsRegistry {
        INSTANCE;
        private final Map<String, Integer> counts = new LinkedHashMap<>();
        void inc(String key) { counts.merge(key, 1, Integer::sum); }
        Map<String, Integer> snapshot() { return counts; }
    }

    // ---------- Facade ----------
    static class NotificationService {
        private final Sender sms, email;
        NotificationService(VendorFactory vendors) {
            sms = new RateLimitedSender(new RetryingSender(vendors.smsSender(), 3), 2);
            email = new RetryingSender(vendors.emailSender(), 2);
        }
        void send(Message m) {
            Sender s = m.channel.equals("SMS") ? sms : email;
            boolean ok = s.send(m);
            MetricsRegistry.INSTANCE.inc(m.channel + (ok ? ".sent" : ".failed"));
            System.out.printf("    %-5s via %-28s to %-16s %s  \"%s\"%n", m.channel, s.name(), m.to, ok ? "SENT  " : "FAILED", m.body);
        }
    }

    public static void main(String[] args) {
        List<Message> batch = new ArrayList<>();
        batch.add(Message.builder().sms("9876543210").template("Your OTP is {otp}. Valid for {min} minutes.").var("otp", "482913").var("min", "5").urgent().build());
        batch.add(Message.builder().email("amit@mail.com").template("Hi {name}, order {id} has shipped.").var("name", "Amit").var("id", "#1021").build());
        batch.add(Message.builder().sms("98765").template("Sale starts {day}!").var("day", "Friday").build());
        batch.add(Message.builder().sms("9123456780").template("Sale starts {day}!").var("day", "Friday").build());
        batch.add(Message.builder().email("not-an-email").template("Welcome {name}").var("name", "X").build());

        System.out.println("India vendor family (MSG91 + SendGrid):");
        NotificationService india = new NotificationService(new IndiaVendors());
        batch.forEach(india::send);

        System.out.println("\nGlobal vendor family (Twilio + AWS SES) - Twilio fails once, retry saves it:");
        NotificationService global = new NotificationService(new GlobalVendors());
        global.send(batch.get(0));
        global.send(batch.get(1));

        System.out.println("\nBuilder validation:");
        try { Message.builder().sms("9999999999").template("Hi {name}").build(); }
        catch (IllegalStateException e) { System.out.println("    rejected: " + e.getMessage()); }

        System.out.println("\nMetrics (singleton): " + MetricsRegistry.INSTANCE.snapshot());
    }
}
