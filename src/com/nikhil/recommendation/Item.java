package com.nikhil.recommendation;

import java.util.*;

/**
 * Movie/Book entity.
 */
public class Item {

    public enum Type { MOVIE, BOOK }

    private final String      id;
    private final String      title;
    private final Type        type;
    private final List<String>genres;
    private final int         year;
    private final String      creator; // director or author

    public Item(String id, String title, Type type, List<String> genres, int year, String creator) {
        this.id      = id;
        this.title   = title;
        this.type    = type;
        this.genres  = genres;
        this.year    = year;
        this.creator = creator;
    }

    public String      getId()      { return id; }
    public String      getTitle()   { return title; }
    public Type        getType()    { return type; }
    public List<String>getGenres()  { return genres; }
    public int         getYear()    { return year; }
    public String      getCreator() { return creator; }

    @Override
    public String toString() {
        return String.format("  [%-8s] %-35s (%d) | %s | %s",
                id, title, year, creator, String.join(", ", genres));
    }
}
