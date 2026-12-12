import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * R04 - Real world: Movie recommendations (like Netflix / Prime Video).
 *
 *  1. Find the user's favourite genres from their watch history.
 *  2. Score every unwatched movie: genre match + rating + popularity.
 *  3. Recommend the top 3; also "Trending", "Top rated by genre" and search.
 *
 * @author sandeeprsuthar
 */
public class R04_MovieRecommendation {

    static class Movie {
        final String title, genre, language; final double rating; final int views; final int year;
        Movie(String title, String genre, String language, double rating, int views, int year) {
            this.title = title; this.genre = genre; this.language = language; this.rating = rating; this.views = views; this.year = year;
        }
        public String toString() { return title + " (" + rating + ")"; }
    }

    public static void main(String[] args) {
        List<Movie> catalogue = Arrays.asList(
                new Movie("3 Idiots", "Comedy", "Hindi", 8.4, 950, 2009),
                new Movie("Dangal", "Drama", "Hindi", 8.3, 900, 2016),
                new Movie("Interstellar", "Sci-Fi", "English", 8.7, 1200, 2014),
                new Movie("Inception", "Sci-Fi", "English", 8.8, 1300, 2010),
                new Movie("Hera Pheri", "Comedy", "Hindi", 8.1, 700, 2000),
                new Movie("Chhichhore", "Comedy", "Hindi", 8.0, 650, 2019),
                new Movie("The Martian", "Sci-Fi", "English", 8.0, 800, 2015),
                new Movie("Taare Zameen Par", "Drama", "Hindi", 8.3, 600, 2007),
                new Movie("Gravity", "Sci-Fi", "English", 7.7, 500, 2013));

        Set<String> watched = Arrays.asList("3 Idiots", "Interstellar", "Hera Pheri").stream().collect(Collectors.toSet());

        // 1) Favourite genres, weighted by how many were watched
        Map<String, Long> genreCount = catalogue.stream().filter(m -> watched.contains(m.title))
                .collect(Collectors.groupingBy(m -> m.genre, Collectors.counting()));
        System.out.println("Your genres: " + genreCount);

        // 2) Scoring function: easy to change or swap (strategy)
        Function<Movie, Double> score = m ->
                genreCount.getOrDefault(m.genre, 0L) * 2.0   // genre match matters most
                + m.rating                                     // quality
                + m.views / 1000.0;                            // popularity

        System.out.println("\nRecommended for you:");
        catalogue.stream()
                .filter(m -> !watched.contains(m.title))
                .sorted(Comparator.comparing(score).reversed())
                .limit(3)
                .forEach(m -> System.out.printf("  %-18s %-7s score %.2f%n", m.title, m.genre, score.apply(m)));

        System.out.println("\nTrending (most views): " + catalogue.stream()
                .sorted(Comparator.comparingInt((Movie m) -> m.views).reversed()).limit(3)
                .map(m -> m.title).collect(Collectors.toList()));

        System.out.println("\nTop rated in each genre:");
        catalogue.stream().collect(Collectors.groupingBy(m -> m.genre, java.util.TreeMap::new,
                Collectors.maxBy(Comparator.comparingDouble(m -> m.rating))))
                .forEach((g, m) -> System.out.println("  " + g + " -> " + m.get()));

        System.out.println("\nHindi movies after 2010: " + catalogue.stream()
                .filter(m -> m.language.equals("Hindi") && m.year > 2010).map(m -> m.title).collect(Collectors.toList()));

        System.out.println("Average rating by language: " + catalogue.stream()
                .collect(Collectors.groupingBy(m -> m.language, java.util.TreeMap::new, Collectors.averagingDouble(m -> m.rating))));

        // Search with Optional
        for (String q : new String[]{"dang", "matrix"}) {
            Optional<Movie> found = catalogue.stream().filter(m -> m.title.toLowerCase().contains(q)).findFirst();
            System.out.println("Search \"" + q + "\" -> " + found.map(Movie::toString).orElse("no results"));
        }
    }
}
