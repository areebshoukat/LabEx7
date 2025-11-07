package com.example.labex7;

public class Book {
    public int id;
    public String title;
    public String author;
    public String genre;
    public int year;

    // Empty constructor (needed for database operations)
    public Book() {}

    // Full constructor
    public Book(int id, String title, String author, String genre, int year) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.year = year;
    }

    @Override
    public String toString() {
        // What shows in the ListView
        return title + " — " + author;
    }
}
