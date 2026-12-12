import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * OV01 - Basic: Overview of design patterns (Gang of Four catalogue).
 *
 * A design pattern is a proven, reusable solution to a problem that keeps
 * coming up in software design. It is a template, not finished code.
 * The 23 "Gang of Four" (GoF) patterns are grouped into three types:
 *
 *  CREATIONAL  - HOW objects are created     (hide 'new', control instances)
 *  STRUCTURAL  - HOW objects are composed    (fit classes together)
 *  BEHAVIORAL  - HOW objects communicate     (share responsibilities)
 *
 * This program stores the catalogue as data and prints it by category,
 * with an everyday analogy and where Java itself uses each pattern.
 * Patterns marked * have their own practical in this folder.
 *
 * @author sandeeprsuthar
 */
public class OV01_DesignPatternsOverview {

    enum Type { CREATIONAL, STRUCTURAL, BEHAVIORAL }

    static class Pattern {
        final String name; final Type type; final String intent; final String analogy; final String inJava; final boolean covered;
        Pattern(String name, Type type, String intent, String analogy, String inJava, boolean covered) {
            this.name = name; this.type = type; this.intent = intent; this.analogy = analogy; this.inJava = inJava; this.covered = covered;
        }
    }

    static final List<Pattern> CATALOGUE = Arrays.asList(
        new Pattern("Factory Method", Type.CREATIONAL, "Let subclasses decide which object to create", "A restaurant kitchen decides how to make the dish you order", "Calendar.getInstance()", true),
        new Pattern("Abstract Factory", Type.CREATIONAL, "Create families of related objects", "IKEA style: a Modern sofa + Modern table + Modern chair", "DocumentBuilderFactory", true),
        new Pattern("Builder", Type.CREATIONAL, "Build a complex object step by step", "Subway sandwich: bread, then filling, then sauce", "StringBuilder", true),
        new Pattern("Prototype", Type.CREATIONAL, "Create new objects by copying an existing one", "Photocopying a filled form and changing the name", "Object.clone()", true),
        new Pattern("Singleton", Type.CREATIONAL, "Exactly one instance with a global access point", "A country has one President at a time", "Runtime.getRuntime()", true),
        new Pattern("Adapter", Type.STRUCTURAL, "Make an incompatible interface fit", "A travel plug adapter", "Arrays.asList(), InputStreamReader", true),
        new Pattern("Bridge", Type.STRUCTURAL, "Separate abstraction from implementation", "One remote design, many TV brands", "JDBC API and drivers", false),
        new Pattern("Composite", Type.STRUCTURAL, "Treat a group and a single item the same way", "A folder contains files and folders", "java.awt.Container", false),
        new Pattern("Decorator", Type.STRUCTURAL, "Add behaviour by wrapping an object", "Adding toppings to a pizza", "BufferedReader(new FileReader(..))", true),
        new Pattern("Facade", Type.STRUCTURAL, "One simple front for a complex subsystem", "A hotel reception desk", "java.net.URL.openStream() hides sockets and HTTP", true),
        new Pattern("Flyweight", Type.STRUCTURAL, "Share objects to save memory", "Letters on a printing press reused", "Integer.valueOf(-128..127)", false),
        new Pattern("Proxy", Type.STRUCTURAL, "A stand-in that controls access", "A cheque stands in for cash", "java.lang.reflect.Proxy", false),
        new Pattern("Chain of Responsibility", Type.BEHAVIORAL, "Pass a request along handlers", "Complaint goes clerk -> manager -> director", "Servlet Filter chain", false),
        new Pattern("Command", Type.BEHAVIORAL, "Wrap a request as an object", "A waiter's order slip", "Runnable", true),
        new Pattern("Interpreter", Type.BEHAVIORAL, "Evaluate sentences of a small language", "Reading musical notes", "java.util.regex.Pattern", false),
        new Pattern("Iterator", Type.BEHAVIORAL, "Walk through elements without exposing internals", "TV remote channel up/down", "java.util.Iterator", true),
        new Pattern("Mediator", Type.BEHAVIORAL, "Objects talk through a central hub", "Air-traffic control tower", "Controller in MVC frameworks", false),
        new Pattern("Memento", Type.BEHAVIORAL, "Save and restore state", "Ctrl+Z / game save point", "Serializable snapshots", false),
        new Pattern("Observer", Type.BEHAVIORAL, "Notify subscribers when something changes", "YouTube channel subscribers", "Event listeners", true),
        new Pattern("State", Type.BEHAVIORAL, "Change behaviour when internal state changes", "Traffic light", "Thread states", false),
        new Pattern("Strategy", Type.BEHAVIORAL, "Swap algorithms at run time", "Choosing car, bus or metro to travel", "Comparator", true),
        new Pattern("Template Method", Type.BEHAVIORAL, "Fixed steps, some filled by subclasses", "Every recipe: prepare, cook, serve", "AbstractList", true),
        new Pattern("Visitor", Type.BEHAVIORAL, "Add operations without changing classes", "A tax inspector visiting different shops", "FileVisitor", false));

    public static void main(String[] args) {
        Map<Type, List<Pattern>> byType = CATALOGUE.stream()
                .collect(Collectors.groupingBy(p -> p.type, () -> new EnumMap<>(Type.class), Collectors.toList()));

        byType.forEach((type, list) -> {
            System.out.println("\n=== " + type + " PATTERNS (" + list.size() + ") ===");
            for (Pattern p : list) {
                System.out.printf("%s %-24s %s%n", p.covered ? "*" : " ", p.name, p.intent);
                System.out.printf("  %-24s analogy: %s%n", "", p.analogy);
                System.out.printf("  %-24s in Java: %s%n", "", p.inJava);
            }
        });

        System.out.println("\nTotal GoF patterns: " + CATALOGUE.size());
        System.out.println("Covered with practicals here: " + CATALOGUE.stream().filter(p -> p.covered).map(p -> p.name).collect(Collectors.joining(", ")));
        System.out.println("\nBenefits: shared vocabulary, proven solutions, flexible and maintainable code.");
        System.out.println("Caution : do not force a pattern where a simple class is enough (KISS).");
    }
}
