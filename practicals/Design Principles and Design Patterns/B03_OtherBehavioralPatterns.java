import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.BiFunction;

/**
 * B03 - Intermediate: A tour of other behavioral patterns, each with a
 * short real-world example. Behavioral patterns are about how objects
 * COMMUNICATE and SHARE responsibility.
 *
 *  1. Strategy        - choose an algorithm at run time (fare calculation)
 *  2. Observer        - notify subscribers of changes (stock price alerts)
 *  3. Template Method - fixed steps, some filled by subclasses (report export)
 *  4. Command         - a request as an object, enabling undo (text editor)
 *  5. Chain of Responsibility - pass a request along handlers (leave approval)
 *
 * @author sandeeprsuthar
 */
public class B03_OtherBehavioralPatterns {

    // ===== 1. Strategy =====
    interface FareStrategy { double fare(double km, int minutes); }
    static final FareStrategy AUTO  = (km, min) -> 30 + km * 15;
    static final FareStrategy CAB   = (km, min) -> 50 + km * 12 + min * 1.5;
    static final FareStrategy SURGE = (km, min) -> CAB.fare(km, min) * 1.8;

    // ===== 2. Observer =====
    interface StockListener { void priceChanged(String symbol, double oldP, double newP); }
    static class Stock {
        private final String symbol; private double price;
        private final List<StockListener> listeners = new ArrayList<>();
        Stock(String symbol, double price) { this.symbol = symbol; this.price = price; }
        void subscribe(StockListener l) { listeners.add(l); }
        void setPrice(double p) {
            double old = price; price = p;
            for (StockListener l : listeners) l.priceChanged(symbol, old, p);
        }
    }

    // ===== 3. Template Method =====
    static abstract class ReportExporter {
        final String export(List<String[]> rows) {                   // the template: fixed order
            StringBuilder out = new StringBuilder(header());
            for (String[] r : rows) out.append(row(r));
            return out.append(footer()).toString();
        }
        protected abstract String header();
        protected abstract String row(String[] r);
        protected String footer() { return ""; }                    // hook: optional
    }
    static class CsvExporter extends ReportExporter {
        protected String header() { return "name,marks\n"; }
        protected String row(String[] r) { return r[0] + "," + r[1] + "\n"; }
    }
    static class HtmlExporter extends ReportExporter {
        protected String header() { return "<table>\n"; }
        protected String row(String[] r) { return "  <tr><td>" + r[0] + "</td><td>" + r[1] + "</td></tr>\n"; }
        @Override protected String footer() { return "</table>\n"; }
    }

    // ===== 4. Command (with undo) =====
    interface Command { void execute(); void undo(); }
    static class Editor {
        final StringBuilder text = new StringBuilder();
        private final Deque<Command> history = new ArrayDeque<>();
        void run(Command c) { c.execute(); history.push(c); }
        void undo() { if (!history.isEmpty()) history.pop().undo(); }
    }
    static class TypeCommand implements Command {
        private final Editor ed; private final String s;
        TypeCommand(Editor ed, String s) { this.ed = ed; this.s = s; }
        public void execute() { ed.text.append(s); }
        public void undo() { ed.text.setLength(ed.text.length() - s.length()); }
    }

    // ===== 5. Chain of Responsibility =====
    static abstract class Approver {
        private Approver next;
        Approver then(Approver n) { next = n; return n; }
        void handle(String who, int days) {
            if (canApprove(days)) System.out.println("    " + who + "'s " + days + "-day leave approved by " + getClass().getSimpleName());
            else if (next != null) next.handle(who, days);
            else System.out.println("    " + who + "'s " + days + "-day leave REJECTED: nobody can approve it");
        }
        abstract boolean canApprove(int days);
    }
    static class TeamLead extends Approver { boolean canApprove(int d) { return d <= 2; } }
    static class Manager  extends Approver { boolean canApprove(int d) { return d <= 7; } }
    static class Director extends Approver { boolean canApprove(int d) { return d <= 20; } }

    public static void main(String[] args) {
        System.out.println("1) Strategy - ride fare for 8 km / 25 min:");
        BiFunction<String, FareStrategy, String> show = (n, s) -> String.format("    %-6s Rs.%.0f", n, s.fare(8, 25));
        System.out.println(show.apply("Auto", AUTO));
        System.out.println(show.apply("Cab", CAB));
        System.out.println(show.apply("Surge", SURGE));

        System.out.println("\n2) Observer - price alerts:");
        Stock infy = new Stock("INFY", 1500);
        infy.subscribe((s, o, n) -> System.out.printf("    [App push] %s %.0f -> %.0f%n", s, o, n));
        infy.subscribe((s, o, n) -> { if (n < o * 0.97) System.out.println("    [SMS] " + s + " fell more than 3%!"); });
        infy.setPrice(1520);
        infy.setPrice(1460);

        System.out.println("\n3) Template Method - same steps, different formats:");
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Rahul", "78"});
        rows.add(new String[]{"Priya", "91"});
        System.out.print(new CsvExporter().export(rows));
        System.out.print(new HtmlExporter().export(rows));

        System.out.println("\n4) Command - typing with undo:");
        Editor ed = new Editor();
        ed.run(new TypeCommand(ed, "Hello"));
        ed.run(new TypeCommand(ed, " World"));
        ed.run(new TypeCommand(ed, "!!!"));
        System.out.println("    text : " + ed.text);
        ed.undo();
        System.out.println("    undo : " + ed.text);
        ed.undo();
        System.out.println("    undo : " + ed.text);

        System.out.println("\n5) Chain of Responsibility - leave approval:");
        Approver chain = new TeamLead();
        chain.then(new Manager()).then(new Director());
        chain.handle("Amit", 1);
        chain.handle("Neha", 5);
        chain.handle("Ravi", 15);
        chain.handle("Pooja", 45);
    }
}
