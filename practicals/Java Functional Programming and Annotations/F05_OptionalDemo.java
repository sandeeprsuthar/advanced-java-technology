import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * F05 - Intermediate: Optional, the functional way to handle "no value".
 *
 * Instead of returning null (and risking NullPointerException), a method
 * returns Optional<T>, which either holds a value or is empty. The caller
 * then uses map / filter / orElse instead of if (x != null) checks.
 *
 * @author sandeeprsuthar
 */
public class F05_OptionalDemo {

    static class Address {
        final String city;
        Address(String city) { this.city = city; }
    }

    static class User {
        final String name; final Address address; final String email;
        User(String name, Address address, String email) { this.name = name; this.address = address; this.email = email; }
        Optional<Address> getAddress() { return Optional.ofNullable(address); }
        Optional<String> getEmail()    { return Optional.ofNullable(email); }
    }

    static final Map<Integer, User> DB = new HashMap<>();
    static {
        DB.put(1, new User("Amit", new Address("Ahmedabad"), "amit@mail.com"));
        DB.put(2, new User("Neha", null, null));
    }

    static Optional<User> findUser(int id) { return Optional.ofNullable(DB.get(id)); }

    public static void main(String[] args) {
        // Creating
        Optional<String> some = Optional.of("Java");
        Optional<String> none = Optional.empty();
        Optional<String> maybe = Optional.ofNullable(null);
        System.out.println("of(\"Java\")       : " + some);
        System.out.println("empty()          : " + none);
        System.out.println("ofNullable(null) : " + maybe);

        // Reading safely
        System.out.println("\nisPresent         : " + some.isPresent() + " / " + none.isPresent());
        System.out.println("orElse            : " + none.orElse("default"));
        System.out.println("orElseGet         : " + none.orElseGet(() -> "computed default"));
        some.ifPresent(v -> System.out.println("ifPresent         : value is " + v));
        try {
            none.orElseThrow(() -> new IllegalStateException("No value"));
        } catch (IllegalStateException e) {
            System.out.println("orElseThrow       : " + e.getMessage());
        }

        // Transforming
        System.out.println("\nmap(length)       : " + some.map(String::length));
        System.out.println("filter(len > 10)  : " + some.filter(s -> s.length() > 10));

        // Real use: chain through objects that may be missing (no null checks)
        for (int id : new int[]{1, 2, 3}) {
            String city = findUser(id)
                    .flatMap(User::getAddress)      // flatMap because getAddress returns Optional
                    .map(a -> a.city)
                    .orElse("Unknown city");
            String email = findUser(id).flatMap(User::getEmail).orElse("no email");
            String name = findUser(id).map(u -> u.name).orElse("No user");
            System.out.printf("User %d -> %-7s | %-12s | %s%n", id, name, city, email);
        }

        // Optional from streams
        List<String> langs = Arrays.asList("Java", "Kotlin", "Scala");
        Optional<String> firstK = langs.stream().filter(s -> s.startsWith("K")).findFirst();
        Optional<String> firstZ = langs.stream().filter(s -> s.startsWith("Z")).findFirst();
        System.out.println("\nfirst starting with K: " + firstK.orElse("none"));
        System.out.println("first starting with Z: " + firstZ.orElse("none"));

        System.out.println("\nTip: use Optional as a RETURN type; do not use it for fields or parameters.");
    }
}
