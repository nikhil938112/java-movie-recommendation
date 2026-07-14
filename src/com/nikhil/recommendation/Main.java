package com.nikhil.recommendation;

import java.util.*;

/**
 * CLI entry point — Movie/Book Recommendation System.
 */
public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final RecommendationEngine engine = new RecommendationEngine();
    private static String currentUser = "nikhil";

    public static void main(String[] args) {
        System.out.println("""
                ╔════════════════════════════════════════════════╗
                ║  MOVIE/BOOK RECOMMENDATION SYSTEM  🎬  v1.0  ║
                ║  Collaborative Filtering + Content-Based       ║
                ╚════════════════════════════════════════════════╝""");

        boolean running = true;
        while (running) {
            printMenu();
            running = switch (sc.nextLine().trim()) {
                case "1" -> { listCatalog();              yield true; }
                case "2" -> { getRecommendations();       yield true; }
                case "3" -> { rateItem();                 yield true; }
                case "4" -> { showTopRated();             yield true; }
                case "5" -> { switchUser();               yield true; }
                case "0" -> { System.out.println("  Happy watching/reading! 📽"); yield false; }
                default  -> true;
            };
        }
    }

    private static void printMenu() {
        System.out.printf("%n  Logged in as: %s%n", currentUser);
        System.out.println("  1. Browse Catalog");
        System.out.println("  2. Get Recommendations (collaborative + content)");
        System.out.println("  3. Rate a Movie/Book");
        System.out.println("  4. Top Rated");
        System.out.println("  5. Switch User");
        System.out.println("  0. Exit");
        System.out.print("  Choice: ");
    }

    private static void listCatalog() {
        System.out.println("\n  === MOVIES ===");
        engine.getCatalog().values().stream()
                .filter(i -> i.getType() == Item.Type.MOVIE)
                .sorted(Comparator.comparing(Item::getTitle))
                .forEach(System.out::println);
        System.out.println("\n  === BOOKS ===");
        engine.getCatalog().values().stream()
                .filter(i -> i.getType() == Item.Type.BOOK)
                .sorted(Comparator.comparing(Item::getTitle))
                .forEach(System.out::println);
    }

    private static void getRecommendations() {
        System.out.println("\n  === COLLABORATIVE RECOMMENDATIONS (based on similar users) ===");
        List<String> collab = engine.collaborativeRecommend(currentUser, 5);
        if (collab.isEmpty()) System.out.println("  Not enough data for collaborative filtering.");
        else collab.forEach(id -> { Item item = engine.getItem(id); if (item != null) System.out.println(item); });

        System.out.println("\n  === CONTENT-BASED RECOMMENDATIONS (based on genres you liked) ===");
        List<String> content = engine.contentBasedRecommend(currentUser, 5);
        if (content.isEmpty()) System.out.println("  Not enough data. Rate some items first!");
        else content.forEach(id -> { Item item = engine.getItem(id); if (item != null) System.out.println(item); });
    }

    private static void rateItem() {
        System.out.print("  Item ID (e.g. MOV001, BOK001): ");
        String id = sc.nextLine().trim().toUpperCase();
        Item item = engine.getItem(id);
        if (item == null) { System.out.println("  ✗ Item not found."); return; }
        System.out.printf("  Rating '%s' (1.0-5.0): ", item.getTitle());
        try {
            double rating = Double.parseDouble(sc.nextLine().trim());
            engine.rate(currentUser, id, rating);
        } catch (Exception e) { System.out.println("  ✗ " + e.getMessage()); }
    }

    private static void showTopRated() {
        System.out.println("\n  === TOP RATED (all users) ===");
        engine.topRated(10).forEach(e ->
                System.out.printf("  %-35s  %.1f ★%n", e.getKey().getTitle(), e.getValue()));
    }

    private static void switchUser() {
        System.out.print("  Users: nikhil, user_alice, user_bob, user_carol\n  Enter username: ");
        currentUser = sc.nextLine().trim();
        System.out.println("  Switched to: " + currentUser);
    }
}
