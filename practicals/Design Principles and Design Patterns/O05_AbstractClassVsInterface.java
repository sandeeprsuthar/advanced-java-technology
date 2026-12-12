import java.util.Arrays;
import java.util.List;

/**
 * O05 - Intermediate: Abstract class vs interface - when to use which.
 *
 *                       Abstract class                 Interface
 *  Keyword              extends (only ONE)             implements (MANY)
 *  Fields               any (instance state)           only public static final constants
 *  Constructors         yes                            no
 *  Methods              abstract + concrete,           abstract, default and static (Java 8),
 *                       any access modifier            public by default
 *  Relationship         IS-A (a kind of)               CAN-DO (an ability)
 *  Use when             related classes share          unrelated classes share a capability,
 *                       state and code                 or you need multiple inheritance of type
 *
 * Real-world: a smart-home app. Devices share id, room and power state
 * (abstract class SmartDevice). Abilities like Dimmable, Schedulable and
 * VoiceControllable cut across unrelated devices (interfaces).
 *
 * @author sandeeprsuthar
 */
public class O05_AbstractClassVsInterface {

    // ---------- Abstract class: shared STATE + code ----------
    static abstract class SmartDevice {
        protected final String id, room;
        protected boolean on;
        SmartDevice(String id, String room) { this.id = id; this.room = room; }

        void turnOn()  { on = true;  System.out.println("  " + label() + " ON"); }
        void turnOff() { on = false; System.out.println("  " + label() + " OFF"); }
        String label() { return room + " " + getClass().getSimpleName() + "(" + id + ")"; }
        abstract double wattsWhenOn();
    }

    // ---------- Interfaces: ABILITIES ----------
    interface Dimmable           { void setBrightness(int percent); }
    interface Schedulable        { default void schedule(String time) { System.out.println(" -> scheduled to turn off at " + time); } }
    interface VoiceControllable  { String wakeWord(); }

    static class Light extends SmartDevice implements Dimmable, Schedulable, VoiceControllable {
        private int brightness = 100;
        Light(String id, String room) { super(id, room); }
        public void setBrightness(int p) { brightness = p; System.out.println("  " + label() + " brightness " + p + "%"); }
        double wattsWhenOn() { return 12 * brightness / 100.0; }
        public String wakeWord() { return "lights"; }
    }

    static class AirConditioner extends SmartDevice implements Schedulable, VoiceControllable {
        AirConditioner(String id, String room) { super(id, room); }
        double wattsWhenOn() { return 1500; }
        public String wakeWord() { return "AC"; }
    }

    static class Fan extends SmartDevice implements Dimmable {
        Fan(String id, String room) { super(id, room); }
        public void setBrightness(int p) { System.out.println("  " + label() + " speed " + p + "%"); }  // speed as "dimming"
        double wattsWhenOn() { return 60; }
    }

    // An unrelated class can also have the ability - impossible with only an abstract class
    static class MusicSpeaker implements VoiceControllable {
        public String wakeWord() { return "music"; }
    }

    public static void main(String[] args) {
        List<SmartDevice> home = Arrays.asList(new Light("L1", "Bedroom"), new AirConditioner("A1", "Hall"), new Fan("F1", "Kitchen"));

        System.out.println("Good night routine:");
        for (SmartDevice d : home) {
            d.turnOn();
            if (d instanceof Dimmable) ((Dimmable) d).setBrightness(30);
            if (d instanceof Schedulable) { System.out.print("  " + d.label()); ((Schedulable) d).schedule("06:00"); }
        }

        double watts = home.stream().filter(d -> d.on).mapToDouble(SmartDevice::wattsWhenOn).sum();
        System.out.printf("Power now: %.1f W%n", watts);

        System.out.println("\nVoice assistant knows (devices AND non-devices):");
        List<VoiceControllable> voice = Arrays.asList((VoiceControllable) home.get(0), (VoiceControllable) home.get(1), new MusicSpeaker());
        voice.forEach(v -> System.out.println("  \"Hey Home, turn on the " + v.wakeWord() + "\""));

        System.out.println("\nRule of thumb: start with an interface; add an abstract class when"
                + "\nimplementations share real state or code (often both: interface + abstract base).");
    }
}
