package com.nikhil.recommendation;

import java.util.*;
import java.util.stream.*;

/**
 * Recommendation Engine — collaborative filtering + content-based filtering.
 * Demonstrates: cosine similarity, PriorityQueue, HashMap, Streams.
 * This is the algorithm that powers Netflix/Spotify recommendations!
 */
public class RecommendationEngine {

    // item_id -> Item
    private final Map<String, Item>              catalog    = new HashMap<>();
    // user_id -> { item_id -> rating (1-5) }
    private final Map<String, Map<String, Double>> userRatings = new HashMap<>();

    public RecommendationEngine() {
        loadCatalog();
        loadRatings();
    }

    // ── Catalog management ────────────────────────────────────────────────────

    public void addItem(Item item) { catalog.put(item.getId(), item); }

    public void rate(String userId, String itemId, double rating) {
        if (rating < 1 || rating > 5) throw new IllegalArgumentException("Rating must be 1-5.");
        userRatings.computeIfAbsent(userId, k -> new HashMap<>()).put(itemId, rating);
        System.out.printf("  ✓ %s rated '%s': %.1f/5%n", userId, catalog.getOrDefault(itemId, new Item(itemId,"?",Item.Type.MOVIE,List.of(),0,"?")).getTitle(), rating);
    }

    // ── Collaborative Filtering ───────────────────────────────────────────────
    // "Users who liked what you liked also liked..."

    public List<String> collaborativeRecommend(String userId, int topN) {
        Map<String, Double> myRatings = userRatings.getOrDefault(userId, Map.of());
        if (myRatings.isEmpty()) return contentBasedRecommend(userId, topN);

        // Compute similarity to all other users
        Map<String, Double> itemScores = new HashMap<>();
        for (Map.Entry<String, Map<String, Double>> other : userRatings.entrySet()) {
            if (other.getKey().equals(userId)) continue;
            double sim = cosineSimilarity(myRatings, other.getValue());
            if (sim <= 0) continue;
            // Add weighted scores for items I haven't rated
            for (Map.Entry<String, Double> e : other.getValue().entrySet()) {
                if (!myRatings.containsKey(e.getKey())) {
                    itemScores.merge(e.getKey(), sim * e.getValue(), Double::sum);
                }
            }
        }

        return itemScores.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(topN)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    // ── Content-Based Filtering ───────────────────────────────────────────────
    // "Because you liked [X], which has [genres], here are similar items..."

    public List<String> contentBasedRecommend(String userId, int topN) {
        Map<String, Double> myRatings = userRatings.getOrDefault(userId, Map.of());
        Set<String> likedGenres = new HashSet<>();
        myRatings.entrySet().stream()
                .filter(e -> e.getValue() >= 3.5)
                .flatMap(e -> {
                    Item item = catalog.get(e.getKey());
                    return item != null ? item.getGenres().stream() : Stream.empty();
                })
                .forEach(likedGenres::add);

        return catalog.values().stream()
                .filter(item -> !myRatings.containsKey(item.getId()))
                .sorted(Comparator.comparingLong((Item item) ->
                        item.getGenres().stream().filter(likedGenres::contains).count()).reversed())
                .limit(topN)
                .map(Item::getId)
                .collect(Collectors.toList());
    }

    // ── Cosine Similarity ─────────────────────────────────────────────────────
    // sim(A,B) = (A·B) / (|A| * |B|)

    private double cosineSimilarity(Map<String, Double> a, Map<String, Double> b) {
        Set<String> common = new HashSet<>(a.keySet());
        common.retainAll(b.keySet());
        if (common.isEmpty()) return 0;

        double dot  = common.stream().mapToDouble(k -> a.get(k) * b.get(k)).sum();
        double magA = Math.sqrt(a.values().stream().mapToDouble(v -> v * v).sum());
        double magB = Math.sqrt(b.values().stream().mapToDouble(v -> v * v).sum());
        return (magA == 0 || magB == 0) ? 0 : dot / (magA * magB);
    }

    // ── Top Rated ─────────────────────────────────────────────────────────────

    public List<Map.Entry<Item, Double>> topRated(int n) {
        Map<String, List<Double>> allRatings = new HashMap<>();
        userRatings.values().forEach(r -> r.forEach((id, rating) ->
                allRatings.computeIfAbsent(id, k -> new ArrayList<>()).add(rating)));

        return allRatings.entrySet().stream()
                .filter(e -> e.getValue().size() >= 1)
                .map(e -> Map.entry(catalog.get(e.getKey()),
                        e.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0)))
                .filter(e -> e.getKey() != null)
                .sorted(Map.Entry.<Item, Double>comparingByValue().reversed())
                .limit(n)
                .collect(Collectors.toList());
    }

    public Map<String, Item>              getCatalog()    { return Collections.unmodifiableMap(catalog); }
    public Map<String, Map<String, Double>> getUserRatings(){ return Collections.unmodifiableMap(userRatings); }
    public Item                           getItem(String id){ return catalog.get(id); }

    // ── Sample data ───────────────────────────────────────────────────────────

    private void loadCatalog() {
        addItem(new Item("MOV001","The Shawshank Redemption", Item.Type.MOVIE, List.of("Drama","Crime"),        1994, "Frank Darabont"));
        addItem(new Item("MOV002","The Dark Knight",          Item.Type.MOVIE, List.of("Action","Thriller"),    2008, "Christopher Nolan"));
        addItem(new Item("MOV003","Inception",                Item.Type.MOVIE, List.of("Sci-Fi","Thriller"),    2010, "Christopher Nolan"));
        addItem(new Item("MOV004","Interstellar",             Item.Type.MOVIE, List.of("Sci-Fi","Drama"),       2014, "Christopher Nolan"));
        addItem(new Item("MOV005","Parasite",                 Item.Type.MOVIE, List.of("Drama","Thriller"),     2019, "Bong Joon-ho"));
        addItem(new Item("MOV006","The Matrix",               Item.Type.MOVIE, List.of("Sci-Fi","Action"),      1999, "Wachowskis"));
        addItem(new Item("BOK001","Clean Code",               Item.Type.BOOK,  List.of("Tech","Programming"),   2008, "Robert C. Martin"));
        addItem(new Item("BOK002","The Pragmatic Programmer", Item.Type.BOOK,  List.of("Tech","Programming"),   1999, "Hunt & Thomas"));
        addItem(new Item("BOK003","Atomic Habits",            Item.Type.BOOK,  List.of("Self-Help","Productivity"),2018,"James Clear"));
        addItem(new Item("BOK004","Dune",                     Item.Type.BOOK,  List.of("Sci-Fi","Fantasy"),     1965, "Frank Herbert"));
        addItem(new Item("BOK005","1984",                     Item.Type.BOOK,  List.of("Dystopian","Sci-Fi"),   1949, "George Orwell"));
    }

    private void loadRatings() {
        // User A — likes Sci-Fi and Nolan
        rate("user_alice", "MOV003", 5.0); rate("user_alice", "MOV004", 5.0); rate("user_alice", "MOV006", 4.0);
        rate("user_alice", "BOK004", 4.5); rate("user_alice", "BOK005", 4.0);

        // User B — likes Tech books and dramas
        rate("user_bob", "BOK001", 5.0); rate("user_bob", "BOK002", 4.5);
        rate("user_bob", "MOV001", 4.0); rate("user_bob", "MOV005", 4.5);

        // User C — similar to Alice (Sci-Fi fan)
        rate("user_carol", "MOV003", 4.5); rate("user_carol", "MOV006", 5.0);
        rate("user_carol", "BOK004", 5.0); rate("user_carol", "MOV002", 4.0);

        // Nikhil — our demo user
        rate("nikhil", "MOV002", 5.0); rate("nikhil", "BOK001", 4.5); rate("nikhil", "MOV001", 4.0);
    }
}
