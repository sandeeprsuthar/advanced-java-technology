import java.util.Arrays;
import java.util.List;

/**
 * SR01 - Basic: Adapter pattern (GoF structural).
 *
 * Intent: convert the interface of a class into another interface that
 * clients expect, so classes with incompatible interfaces can work together.
 * Like a travel plug adapter: the socket and the plug do not change.
 *
 *   Target   - what the client wants      MediaPlayer.play(fileName)
 *   Adaptee  - existing, incompatible     VlcLibrary.openVlc(path, volume),
 *                                          Mp4Decoder.decode(byte[]) ...
 *   Adapter  - implements Target, calls the Adaptee
 *
 * Two forms:
 *   Object adapter - HAS-A adaptee (composition, preferred)
 *   Class adapter  - extends the adaptee and implements the target
 *
 * @author sandeeprsuthar
 */
public class SR01_Adapter {

    // ---------- Target ----------
    interface MediaPlayer { void play(String fileName); }

    // ---------- Adaptees: third-party libraries we cannot change ----------
    static class VlcLibrary {
        void openVlc(String path, int volume) { System.out.println("    [VLC lib] playing " + path + " at volume " + volume); }
    }
    static class Mp4Decoder {
        void decode(byte[] header, String codec) { System.out.println("    [MP4 lib] decoding " + header.length + "-byte header with " + codec); }
        void render() { System.out.println("    [MP4 lib] rendering frames"); }
    }

    // ---------- Object adapters ----------
    static class VlcAdapter implements MediaPlayer {
        private final VlcLibrary vlc = new VlcLibrary();          // HAS-A
        public void play(String fileName) { vlc.openVlc("/media/" + fileName, 70); }
    }

    static class Mp4Adapter implements MediaPlayer {
        private final Mp4Decoder decoder = new Mp4Decoder();
        public void play(String fileName) {
            decoder.decode(fileName.getBytes(), "H.264");          // translate one call into several
            decoder.render();
        }
    }

    // ---------- Class adapter ----------
    static class Mp3ClassAdapter extends LegacyMp3Engine implements MediaPlayer {
        public void play(String fileName) { startMp3(fileName.toUpperCase()); }
    }
    static class LegacyMp3Engine {
        void startMp3(String name) { System.out.println("    [MP3 engine] " + name); }
    }

    // ---------- Client: knows only MediaPlayer ----------
    static class AudioPlayerApp implements MediaPlayer {
        public void play(String fileName) {
            String ext = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
            MediaPlayer player;
            switch (ext) {
                case "vlc": player = new VlcAdapter(); break;
                case "mp4": player = new Mp4Adapter(); break;
                case "mp3": player = new Mp3ClassAdapter(); break;
                default: System.out.println("    Unsupported format: " + ext); return;
            }
            player.play(fileName);
        }
    }

    public static void main(String[] args) {
        AudioPlayerApp app = new AudioPlayerApp();
        for (String file : new String[]{"song.mp3", "movie.mp4", "lecture.vlc", "notes.pdf"}) {
            System.out.println("  play(\"" + file + "\")");
            app.play(file);
        }

        System.out.println("\nAdapters inside the JDK:");
        String[] arr = {"Java", "Spring", "SQL"};
        List<String> list = Arrays.asList(arr);                 // array adapted to the List interface
        System.out.println("  Arrays.asList(array)        -> " + list.getClass().getName() + " " + list);
        java.io.Reader r = new java.io.InputStreamReader(new java.io.ByteArrayInputStream("bytes->chars".getBytes()));
        System.out.println("  InputStreamReader           -> adapts a byte InputStream to a character Reader: "
                + r.getClass().getSimpleName());
        System.out.println("  Collections.enumeration(..) -> adapts an Iterator to the old Enumeration");
    }
}
