/**
 * SR05 - Basic: Facade pattern (GoF structural).
 *
 * Intent: provide ONE simple interface to a complex subsystem of many classes.
 * The subsystem classes still exist and can be used directly; the facade
 * just gives the common tasks a single, easy entry point.
 *
 * Real-world: a home theatre. Watching a movie means: lights dim, screen
 * down, projector on and set to input, amplifier on with surround sound,
 * streaming device on and play. That is 10+ calls in the right order.
 * HomeTheaterFacade.watchMovie("...") does it in one call.
 *
 * Hotel reception is the everyday analogy: you ask the desk, it talks to
 * housekeeping, the kitchen and the taxi service for you.
 *
 * @author sandeeprsuthar
 */
public class SR05_Facade {

    // ---------- Subsystem classes (complex, many methods) ----------
    static class Lights      { void dim(int p) { System.out.println("    Lights dimmed to " + p + "%"); } void on() { System.out.println("    Lights on"); } }
    static class Screen      { void down() { System.out.println("    Screen lowered"); } void up() { System.out.println("    Screen raised"); } }
    static class Projector   {
        void on() { System.out.println("    Projector on"); }
        void input(String s) { System.out.println("    Projector input -> " + s); }
        void wideScreen() { System.out.println("    Projector in 16:9 mode"); }
        void off() { System.out.println("    Projector off"); }
    }
    static class Amplifier   {
        void on() { System.out.println("    Amplifier on"); }
        void surround() { System.out.println("    Amplifier 5.1 surround"); }
        void volume(int v) { System.out.println("    Volume " + v); }
        void off() { System.out.println("    Amplifier off"); }
    }
    static class StreamingBox {
        void on() { System.out.println("    Streaming box on"); }
        void login(String user) { System.out.println("    Logged in as " + user); }
        void play(String title) { System.out.println("    Playing \"" + title + "\""); }
        void stop() { System.out.println("    Playback stopped"); }
        void off() { System.out.println("    Streaming box off"); }
    }
    static class PopcornMaker { void on() { System.out.println("    Popcorn maker on"); } void pop() { System.out.println("    Popping popcorn"); } void off() { System.out.println("    Popcorn maker off"); } }

    // ---------- Facade ----------
    static class HomeTheaterFacade {
        private final Lights lights = new Lights();
        private final Screen screen = new Screen();
        private final Projector projector = new Projector();
        private final Amplifier amp = new Amplifier();
        private final StreamingBox box = new StreamingBox();
        private final PopcornMaker popcorn = new PopcornMaker();

        void watchMovie(String title) {
            System.out.println("  >> watchMovie(\"" + title + "\")");
            popcorn.on(); popcorn.pop();
            lights.dim(10); screen.down();
            projector.on(); projector.input("HDMI-1"); projector.wideScreen();
            amp.on(); amp.surround(); amp.volume(18);
            box.on(); box.login("sandeep"); box.play(title);
        }

        void watchCricket() {                            // another common task, different settings
            System.out.println("  >> watchCricket()");
            lights.dim(60); screen.down();
            projector.on(); projector.input("HDMI-2");
            amp.on(); amp.volume(25);
            box.on(); box.play("Live Cricket");
        }

        void endMovie() {
            System.out.println("  >> endMovie()");
            popcorn.off(); box.stop(); box.off();
            amp.off(); projector.off(); screen.up(); lights.on();
        }
    }

    public static void main(String[] args) {
        HomeTheaterFacade theater = new HomeTheaterFacade();
        theater.watchMovie("3 Idiots");
        theater.endMovie();
        theater.watchCricket();

        System.out.println("\nThe client made 3 calls instead of about 30, and does not depend on"
                + "\n6 subsystem classes. Java example: java.net.URL hides sockets, DNS and HTTP.");
    }
}
