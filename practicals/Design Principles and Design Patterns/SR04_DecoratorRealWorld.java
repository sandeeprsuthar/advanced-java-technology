import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * SR04 - Advanced (real world): Decorators for data storage and for services.
 *
 * Scenario 1 - DataSource: write data to a file, optionally COMPRESSED
 *   and/or ENCRYPTED. Each feature is a decorator, so we can combine them
 *   in any order without touching FileDataSource.
 *
 * Scenario 2 - Service decorators (cross-cutting concerns): add logging,
 *   caching and retry around any service. This is what Spring AOP and
 *   proxies do for @Transactional, @Cacheable and @Retryable.
 *
 * Scenario 3 - Java I/O is built on decorators:
 *   new BufferedReader(new StringReader(...)), new DataInputStream(new BufferedInputStream(...))
 *
 * (The "compression" and "encryption" here are tiny teaching versions, not secure.)
 *
 * @author sandeeprsuthar
 */
public class SR04_DecoratorRealWorld {

    // ================= Scenario 1 =================
    interface DataSource { void write(String data); String read(); }

    static class FileDataSource implements DataSource {
        private final String name; private String stored = "";
        FileDataSource(String name) { this.name = name; }
        public void write(String data) { stored = data; System.out.println("    [file " + name + "] stored: " + data); }
        public String read() { return stored; }
    }

    static abstract class DataSourceDecorator implements DataSource {
        protected final DataSource wrappee;
        DataSourceDecorator(DataSource wrappee) { this.wrappee = wrappee; }
    }

    // Run-length encoding: aaab -> 3a1b. Works for text without digits (teaching version).
    static class CompressionDecorator extends DataSourceDecorator {
        CompressionDecorator(DataSource d) { super(d); }
        public void write(String data) { wrappee.write(compress(data)); }
        public String read() { return decompress(wrappee.read()); }
        static String compress(String s) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < s.length(); ) {
                int j = i; while (j < s.length() && s.charAt(j) == s.charAt(i)) j++;
                sb.append(j - i).append(s.charAt(i)); i = j;
            }
            return sb.toString();
        }
        static String decompress(String s) {
            StringBuilder sb = new StringBuilder(); int n = 0;
            for (char c : s.toCharArray()) {
                if (Character.isDigit(c)) n = n * 10 + (c - '0');
                else { for (int k = 0; k < n; k++) sb.append(c); n = 0; }
            }
            return sb.toString();
        }
    }

    static class EncryptionDecorator extends DataSourceDecorator {          // XOR + Base64 (teaching only)
        private static final int KEY = 23;
        EncryptionDecorator(DataSource d) { super(d); }
        public void write(String data) { wrappee.write(Base64.getEncoder().encodeToString(xor(data.getBytes()))); }
        public String read() { return new String(xor(Base64.getDecoder().decode(wrappee.read()))); }
        private static byte[] xor(byte[] b) { byte[] out = new byte[b.length]; for (int i = 0; i < b.length; i++) out[i] = (byte) (b[i] ^ KEY); return out; }
    }

    // ================= Scenario 2 =================
    interface WeatherService { String temperature(String city); }

    static class RemoteWeatherService implements WeatherService {
        private int calls = 0;
        public String temperature(String city) {
            calls++;
            if (calls == 2) throw new RuntimeException("network timeout");   // fails once to test retry
            return city + ": " + (20 + Math.abs(city.hashCode() % 15)) + "C";
        }
    }

    static class LoggingDecorator implements WeatherService {
        private final WeatherService inner;
        LoggingDecorator(WeatherService inner) { this.inner = inner; }
        public String temperature(String city) {
            long t = System.nanoTime();
            String r = inner.temperature(city);
            System.out.printf("    [log] temperature(%s) -> %s in %d us%n", city, r, (System.nanoTime() - t) / 1000);
            return r;
        }
    }

    static class CachingDecorator implements WeatherService {
        private final WeatherService inner; private final Map<String, String> cache = new HashMap<>();
        CachingDecorator(WeatherService inner) { this.inner = inner; }
        public String temperature(String city) {
            if (cache.containsKey(city)) { System.out.println("    [cache] hit for " + city); return cache.get(city); }
            String r = inner.temperature(city);
            cache.put(city, r);
            return r;
        }
    }

    static class RetryDecorator implements WeatherService {
        private final WeatherService inner; private final int attempts;
        RetryDecorator(WeatherService inner, int attempts) { this.inner = inner; this.attempts = attempts; }
        public String temperature(String city) {
            for (int i = 1; ; i++) {
                try { return inner.temperature(city); }
                catch (RuntimeException e) {
                    System.out.println("    [retry] attempt " + i + " failed: " + e.getMessage());
                    if (i == attempts) throw e;
                }
            }
        }
    }

    public static void main(String[] args) throws IOException {
        String record = "aaaaabbbbbbbccccccccccdd";
        System.out.println("Scenario 1 - data source decorators:");
        System.out.println("  plain:");
        DataSource plain = new FileDataSource("plain.txt");
        plain.write(record);

        System.out.println("  compressed, then encrypted (order matters: compress first, encrypt last):");
        DataSource secure = new CompressionDecorator(new EncryptionDecorator(new FileDataSource("secure.dat")));
        secure.write(record);
        System.out.println("    read back -> " + secure.read() + "  (matches: " + secure.read().equals(record) + ")");

        System.out.println("\nScenario 2 - logging + caching + retry around a remote service:");
        WeatherService weather = new CachingDecorator(new LoggingDecorator(new RetryDecorator(new RemoteWeatherService(), 3)));
        for (String city : new String[]{"Ahmedabad", "Surat", "Ahmedabad"}) {
            System.out.println("  request " + city + " => " + weather.temperature(city));
        }

        System.out.println("\nScenario 3 - Java I/O decorators:");
        BufferedReader br = new BufferedReader(new StringReader("line one\nline two"));   // BufferedReader decorates a Reader
        System.out.println("  BufferedReader.readLine() -> \"" + br.readLine() + "\" (adds line reading to any Reader)");
    }
}
