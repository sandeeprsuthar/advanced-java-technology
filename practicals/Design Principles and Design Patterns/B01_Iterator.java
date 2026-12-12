import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * B01 - Basic: Iterator pattern (GoF behavioral).
 *
 * Intent: access the elements of a collection one by one WITHOUT exposing
 * how the collection stores them (array, linked list, tree, database ...).
 *
 * Real-world: a TV remote. "Channel up" goes to the next channel; you do
 * not know or care how the TV stores its channel list. Different remote
 * buttons can walk the same list differently (all channels, only
 * favourites, only one language).
 *
 * Implements java.util.Iterator and Iterable, so the custom collection
 * works in a for-each loop.
 *
 * @author sandeeprsuthar
 */
public class B01_Iterator {

    static class Channel {
        final int number; final String name, language; final boolean favourite;
        Channel(int number, String name, String language, boolean favourite) {
            this.number = number; this.name = name; this.language = language; this.favourite = favourite;
        }
        public String toString() { return number + "-" + name; }
    }

    // The collection: stores channels in a plain array (hidden from clients)
    static class ChannelList implements Iterable<Channel> {
        private final Channel[] channels = new Channel[20];
        private int count = 0;

        void add(Channel c) { channels[count++] = c; }

        // Default iterator: every channel
        @Override public Iterator<Channel> iterator() { return new FilteredIterator(null, null); }

        // Other iterators over the SAME data
        Iterator<Channel> favourites()              { return new FilteredIterator(true, null); }
        Iterator<Channel> byLanguage(String lang)   { return new FilteredIterator(null, lang); }
        Iterator<Channel> reverse() {
            return new Iterator<Channel>() {
                private int i = count - 1;
                public boolean hasNext() { return i >= 0; }
                public Channel next() { if (i < 0) throw new NoSuchElementException(); return channels[i--]; }
            };
        }

        // One iterator class with optional filters
        private class FilteredIterator implements Iterator<Channel> {
            private final Boolean favOnly; private final String lang;
            private int index = 0;
            FilteredIterator(Boolean favOnly, String lang) { this.favOnly = favOnly; this.lang = lang; skip(); }

            private boolean matches(Channel c) {
                return (favOnly == null || c.favourite) && (lang == null || c.language.equals(lang));
            }
            private void skip() { while (index < count && !matches(channels[index])) index++; }

            public boolean hasNext() { return index < count; }
            public Channel next() {
                if (!hasNext()) throw new NoSuchElementException();
                Channel c = channels[index++];
                skip();
                return c;
            }
        }
    }

    static void surf(String label, Iterator<Channel> it) {
        StringBuilder sb = new StringBuilder("  " + label + ": ");
        while (it.hasNext()) sb.append(it.next()).append("  ");
        System.out.println(sb);
    }

    public static void main(String[] args) {
        ChannelList tv = new ChannelList();
        tv.add(new Channel(101, "DD National", "Hindi", false));
        tv.add(new Channel(105, "Sony", "Hindi", true));
        tv.add(new Channel(210, "Star Sports", "English", true));
        tv.add(new Channel(245, "Colors Gujarati", "Gujarati", true));
        tv.add(new Channel(301, "Discovery", "English", false));
        tv.add(new Channel(402, "TV9 Gujarati", "Gujarati", false));

        System.out.print("  for-each (all): ");
        for (Channel c : tv) System.out.print(c + "  ");
        System.out.println();
        surf("Favourites    ", tv.favourites());
        surf("Gujarati      ", tv.byLanguage("Gujarati"));
        surf("Channel down  ", tv.reverse());

        System.out.println("\nTwo independent remotes on the same list:");
        Iterator<Channel> remote1 = tv.iterator(), remote2 = tv.iterator();
        remote1.next(); remote1.next();
        System.out.println("  remote1 now at " + remote1.next() + ", remote2 now at " + remote2.next());
    }
}
